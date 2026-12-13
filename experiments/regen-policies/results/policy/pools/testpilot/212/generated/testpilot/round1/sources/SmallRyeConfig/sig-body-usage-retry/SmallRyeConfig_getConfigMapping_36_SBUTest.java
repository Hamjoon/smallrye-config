package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_36_SBUTest {

    // simple config‑mapping interface used in the test
    public interface MyConfig {
        String value();
    }

    // another interface to trigger a “type not found” situation
    public interface OtherConfig {
        String dummy();
    }

    // a trivial implementation of MyConfig
    public static class MyConfigImpl implements MyConfig {
        private final String value;

        MyConfigImpl(String value) {
            this.value = value;
        }

        @Override
        public String value() {
            return value;
        }
    }

    @Test
    public void testGetConfigMapping() throws Exception {
        // Build a SmallRyeConfig instance – we do not need any real sources for this test.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // --------------------------------------------------------------------
        // Prepare the internal “mappings” structure that SmallRyeConfig uses.
        // The field is package‑private (or private) so we set it via reflection.
        // --------------------------------------------------------------------
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();

        Map<String, Object> myConfigByPrefix = new HashMap<>();
        MyConfigImpl myConfigInstance = new MyConfigImpl("hello");
        myConfigByPrefix.put("my.prefix", myConfigInstance);

        mappings.put(MyConfig.class, myConfigByPrefix);

        // inject the map into the config instance
        Field mappingsField = SmallRyeConfig.class.getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        mappingsField.set(config, mappings);

        // -------------------------------------------------
        // 1. Successful lookup with a valid type & prefix
        // -------------------------------------------------
        MyConfig result = config.getConfigMapping(MyConfig.class, "my.prefix");
        assertNotNull("Mapping should be returned", result);
        assertEquals("hello", result.value());

        // -------------------------------------------------
        // 2. Prefix not present for an existing type
        // -------------------------------------------------
        try {
            config.getConfigMapping(MyConfig.class, "unknown.prefix");
            fail("Expected a ConfigException because the prefix does not exist");
        } catch (Exception e) {
            // SmallRyeConfig uses error code SRCFG00028 for a missing prefix.
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00028"));
        }

        // -------------------------------------------------
        // 3. Type not present at all
        // -------------------------------------------------
        try {
            config.getConfigMapping(OtherConfig.class, "any");
            fail("Expected a ConfigException because the type is not registered");
        } catch (Exception e) {
            // SmallRyeConfig uses error code SRCFG00027 for a missing type.
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00027"));
        }

        // -------------------------------------------------
        // 4. Null prefix – should delegate to the no‑prefix overload.
        //    In our setup there is no default mapping, so we expect the same
        //    “type not found” exception.
        // -------------------------------------------------
        try {
            config.getConfigMapping(MyConfig.class, null);
            fail("Expected a ConfigException because null prefix delegates to the no‑prefix method");
        } catch (Exception e) {
            // Delegation ends up in the same “type not found” path.
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00027"));
        }
    }
}

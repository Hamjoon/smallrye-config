package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_32_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetConfigMapping() {
        // --------------------------------------------------------------------
        // Prepare a simple ConfigSource that supplies the required properties
        // --------------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "test");
        values.put("my.count", "5");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String key) {
                return values.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }

            // Newer versions of the ConfigSource interface require this method
            @Override
            public Set<String> getPropertyNames() {
                return values.keySet();
            }
        };

        // ---------------------------------------------------------------
        // Build a SmallRyeConfig that knows about the mapping and the source
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class)   // corrected method name
                .build();

        // ---------------------------------------------------------------
        // 1) Successful lookup with the correct prefix
        // ---------------------------------------------------------------
        MyConfig mapping = config.getConfigMapping(MyConfig.class, "my");
        assertEquals("test", mapping.name());
        assertEquals(5, mapping.count());

        // ---------------------------------------------------------------
        // 2) Lookup with an unknown prefix must fail with a clear exception
        // ---------------------------------------------------------------
        try {
            config.getConfigMapping(MyConfig.class, "unknown");
            fail("Expected an exception because the prefix does not exist");
        } catch (Exception e) {
            // The message should contain both the mapping type name and the missing prefix
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString(MyConfig.class.getName()),
                    Matchers.containsString("unknown")
            ));
        }
    }
}

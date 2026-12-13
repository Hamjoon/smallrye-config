package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_buildMappings_1_STest {

    // Simple config mapping used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int age();
    }

    @Test
    public void testBuildMappings() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfigBuilder with a simple Map‑based ConfigSource
        // -----------------------------------------------------------------
        Map<String, String> props = Map.of(
                "my.name", "John",
                "my.age", "30"
        );

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class);

        // -----------------------------------------------------------------
        // 2. Invoke the package‑private buildMappings method via reflection
        // -----------------------------------------------------------------
        Method buildMappings = SmallRyeConfig.class
                .getDeclaredMethod("buildMappings", SmallRyeConfigBuilder.class);
        buildMappings.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> mappings = (Map<Class<?>, Map<String, Object>>)
                buildMappings.invoke(null, builder);

        // -----------------------------------------------------------------
        // 3. Verify that the mapping for MyConfig is present and correctly populated
        // -----------------------------------------------------------------
        assertNotNull("Mappings map must not be null", mappings);
        assertTrue("Mappings must contain MyConfig key", mappings.containsKey(MyConfig.class));

        Map<String, Object> myConfigValues = mappings.get(MyConfig.class);
        assertNotNull("Values for MyConfig must not be null", myConfigValues);
        assertEquals("John", myConfigValues.get("name"));
        assertEquals(30, myConfigValues.get("age"));
    }
}

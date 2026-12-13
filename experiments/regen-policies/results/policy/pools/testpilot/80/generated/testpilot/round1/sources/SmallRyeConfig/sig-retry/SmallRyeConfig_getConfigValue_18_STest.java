package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_18_STest {

    @Test
    public void testGetConfigValue() {
        // Create a simple ConfigSource with a single property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value1");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestSource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }

            // New method in recent ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source only.
        // In recent SmallRye Config versions the builder method is `withSources`.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)   // adds the custom ConfigSource
                .build();

        // 1. Property that exists
        ConfigValue cv = config.getConfigValue("my.prop");
        assertNotNull("ConfigValue should not be null for existing property", cv);
        assertEquals("my.prop", cv.getName());
        assertEquals("value1", cv.getValue());
        assertEquals(source.getName(), cv.getSourceName());
        assertEquals(source.getOrdinal(), cv.getSourceOrdinal());

        // 2. Property that does NOT exist
        ConfigValue missing = config.getConfigValue("missing.prop");
        assertNotNull("ConfigValue should never be null even for missing property", missing);
        assertEquals("missing.prop", missing.getName());
        assertNull("Value should be null for missing property", missing.getValue());
        assertNull("Source name should be null for missing property", missing.getSourceName());
        assertEquals(0, missing.getSourceOrdinal());
    }
}

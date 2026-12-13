package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_17_STest {

    @Test
    public void testGetConfigValue() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "myValue");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Retrieve the ConfigValue for the known property
        ConfigValue cv = config.getConfigValue("my.prop");
        assertNotNull("ConfigValue should not be null for an existing property", cv);
        assertEquals("my.prop", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("myValue", cv.getRawValue());
        assertEquals("testSource", cv.getSourceName());
        assertEquals(100, cv.getSourceOrdinal());

        // Retrieve the ConfigValue for an unknown property – should be null
        ConfigValue missing = config.getConfigValue("unknown.prop");
        assertNull("ConfigValue should be null for a missing property", missing);
    }
}

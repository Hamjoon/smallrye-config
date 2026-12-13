package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_35_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int port();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple map‑based config source with the expected properties
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "testName");
        values.put("my.port", "8080");

        // Create a ConfigSource that wraps the map
        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return values;
            }

            @Override
            public String getValue(String propertyName) {
                return values.get(propertyName);
            }

            @Override
            public String getName() {
                return "testMapSource";
            }

            @Override
            public int getOrdinal() {
                // Default ordinal for map sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return values.keySet();
            }
        };

        // Build a SmallRyeConfig that only contains our map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Retrieve the config mapping for the interface
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping is not null and that the values are correctly resolved
        assertNotNull("Config mapping should not be null", mapping);
        assertEquals("testName", mapping.name());
        assertEquals(8080, mapping.port());
    }
}

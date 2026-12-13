package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_36_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int port();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple map‑based ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("my.name", "test-service");
        props.put("my.port", "8080");

        ConfigSource mapSource = new ConfigSource() {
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
                return "map-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over defaults
                return 500;
            }

            // New method in the current ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)   // updated API
                .build();

        // Retrieve the config mapping (prefix is taken from the @ConfigMapping annotation)
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping reflects the values from the ConfigSource
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("test-service", mapping.name());
        assertEquals(8080, mapping.port());
    }
}

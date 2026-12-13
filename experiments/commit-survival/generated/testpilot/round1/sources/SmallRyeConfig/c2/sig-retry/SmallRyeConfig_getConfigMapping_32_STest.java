package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping; // Fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        int port();
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple ConfigSource with the required properties
        Map<String, String> props = new HashMap<>();
        props.put("my.name", "test");
        props.put("my.port", "8080");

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .addSources(source)
                .build();

        // Retrieve the config mapping (prefix is taken from the @ConfigMapping annotation)
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping returns the expected values
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("test", mapping.name());
        assertEquals(8080, mapping.port());
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_SUTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
        int age();
    }

    @Test
    public void testGetConfigMapping() {
        // Create a simple ConfigSource that supplies the required properties
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Map.of(
                    "my.name", "John",
                    "my.age", "30"
            );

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(source)
                .build();

        // Retrieve the config mapping (the prefix is already defined on the interface)
        MyConfig mapping = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping correctly reflects the supplied properties
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("John", mapping.name());
        assertEquals(30, mapping.age());
    }
}

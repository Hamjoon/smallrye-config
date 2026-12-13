package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_20_SBTest {

    @Test
    public void testWithSources() {
        // Create a ConfigSource that supplies a single known property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("test.key", "testValue");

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it has higher priority than default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Create a ConfigSourceProvider that returns the above ConfigSource
        ConfigSourceProvider provider = classLoader -> Collections.singletonList(testSource);

        // Build the configuration using the provider
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(provider);
        SmallRyeConfig config = builder.build();

        // Verify that the property supplied by the provider is visible in the built config
        assertNotNull("Config should not be null", config);
        String value = config.getValue("test.key", String.class);
        assertEquals("The value from the provided ConfigSource should be returned", "testValue", value);
    }
}

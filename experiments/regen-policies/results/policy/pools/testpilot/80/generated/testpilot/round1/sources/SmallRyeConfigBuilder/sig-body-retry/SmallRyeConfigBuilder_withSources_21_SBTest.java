package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_21_SBTest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("test.key", "testValue");
            }

            @Override
            public String getValue(String key) {
                return "test.key".equals(key) ? "testValue" : null;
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
                return Collections.singleton("test.key");
            }
        };

        // Build a SmallRyeConfig using the withSources method
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returnedBuilder = builder.withSources(testSource);

        // Verify the fluent API returns the same builder instance
        assertSame("withSources should return the same builder instance", builder, returnedBuilder);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that the property from the supplied ConfigSource is available
        String value = config.getValue("test.key", String.class);
        assertEquals("The value from the custom ConfigSource should be resolved", "testValue", value);
    }
}

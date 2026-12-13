package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;

import java.util.Collections;
import java.util.Properties;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withSources_20_SBTest {

    @Test
    public void testWithSources() {
        // Prepare a simple Properties object that will be exposed via a ConfigSourceProvider
        Properties props = new Properties();
        props.setProperty("test.prop", "hello");

        // Create a ConfigSource from the Properties instance
        ConfigSource configSource = new PropertiesConfigSource(props, "test-props", 100);

        // Wrap the ConfigSource in a ConfigSourceProvider (lambda implementation)
        ConfigSourceProvider provider = () -> Collections.singletonList(configSource);

        // Build a SmallRyeConfig adding the provider via withSources(...)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(provider)
                .build();

        // Verify that the property supplied by the provider is visible in the resulting config
        assertEquals("hello", config.getValue("test.prop", String.class));
    }
}

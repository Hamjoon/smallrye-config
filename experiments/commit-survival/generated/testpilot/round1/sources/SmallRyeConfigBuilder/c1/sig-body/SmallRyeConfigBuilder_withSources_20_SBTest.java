package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withSources_20_SBTest {

    @Test
    public void testWithSources() {
        // Prepare a simple Properties object that will be exposed via a ConfigSourceProvider
        Properties props = new Properties();
        props.setProperty("test.prop", "hello");

        // Use the built‑in PropertiesConfigSourceProvider to wrap the Properties
        ConfigSourceProvider provider = new PropertiesConfigSourceProvider(props);

        // Build a SmallRyeConfig adding the provider via withSources(...)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(provider)
                .build();

        // Verify that the property supplied by the provider is visible in the resulting config
        assertEquals("hello", config.getValue("test.prop", String.class));
    }
}

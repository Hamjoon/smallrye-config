package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withConverter_40_SBTest {

    @Test
    public void testWithConverter() {
        // Prepare a simple property source
        Properties props = new Properties();
        props.setProperty("my.int", "10");

        // Build the configuration and register a custom Integer converter
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props));

        // Converter that doubles the integer value
        Converter<Integer> doubleConverter = value -> Integer.valueOf(value) * 2;

        // Register the converter with a high priority so it overrides the default one
        builder.withConverter(Integer.class, 500, doubleConverter);

        // Build the config and retrieve the value
        SmallRyeConfig config = builder.build();
        int result = config.getValue("my.int", Integer.class);

        // The custom converter should have been applied, yielding 20 instead of 10
        assertEquals(20, result);
    }
}

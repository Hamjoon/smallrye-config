package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_42_STest {

    // a simple custom type for which we will register a converter
    static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetConverterOrNull() {
        // a custom converter for MyType
        Converter<MyType> myTypeConverter = value -> new MyType(value);

        // build a SmallRyeConfig instance that includes the custom converter
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()               // include the default config sources
                .addDiscoveredSources()            // discover any additional sources
                .addDiscoveredConverters()         // discover built‑in converters
                .addConverter(MyType.class, myTypeConverter) // register our custom converter
                .build();

        // 1. Built‑in converters should be present (e.g., Integer, Duration)
        assertNotNull("Integer converter should be available",
                config.getConverterOrNull(Integer.class));
        assertNotNull("Duration converter should be available",
                config.getConverterOrNull(java.time.Duration.class));

        // 2. The custom converter we added must be returned
        Converter<MyType> retrieved = config.getConverterOrNull(MyType.class);
        assertNotNull("Custom MyType converter should be returned", retrieved);
        // the returned instance should be the same one we registered
        assertSame("Returned converter should be the same instance that was registered",
                myTypeConverter, retrieved);

        // 3. A type without a registered converter should yield null
        assertNull("No converter should be found for an unknown type",
                config.getConverterOrNull(java.net.URI.class));
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_45_SBTest {

    // Simple POJO used for a custom converter test
    static class MyClass {
        final String value;

        MyClass(String value) {
            this.value = value;
        }
    }

    // A type for which no converter is registered
    static class NoConverterClass {
    }

    @Test
    public void testGetConverter() {
        // Build a SmallRyeConfig instance with the default converters and a custom one
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withConverter(MyClass.class, new Converter<MyClass>() {
                    @Override
                    public MyClass convert(String value) {
                        return new MyClass(value);
                    }
                }, 100); // priority does not matter for the test

        SmallRyeConfig config = builder.build();

        // 1. Verify that a built‑in converter (Integer) is present and works
        assertTrue("Integer converter should be present", config.getConverter(Integer.class).isPresent());
        Integer intValue = config.getConverter(Integer.class).get().convert("42");
        assertEquals("Converter should correctly parse integer strings", Integer.valueOf(42), intValue);

        // 2. Verify that the custom converter for MyClass is present and works
        assertTrue("Custom MyClass converter should be present", config.getConverter(MyClass.class).isPresent());
        MyClass myInstance = config.getConverter(MyClass.class).get().convert("custom-value");
        assertNotNull("Converted MyClass instance must not be null", myInstance);
        assertEquals("Converted MyClass should contain the original string", "custom-value", myInstance.value);

        // 3. Verify that a type without a registered converter returns an empty Optional
        assertFalse("NoConverterClass should have no converter", config.getConverter(NoConverterClass.class).isPresent());
    }
}

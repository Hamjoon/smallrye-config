package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverterOrNull_44_STest {

    // a simple type that has no built‑in or implicit converter
    static class MyClass {
        final String value;
        // No String‑argument constructor – this prevents the implicit constructor converter
        MyClass() {
            this.value = "default";
        }
    }

    @Test
    public void testGetConverterOrNull() {
        // Build a config instance with the default sources and discovered converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1️⃣  Verify that a known type (Integer) yields a non‑null converter.
        Converter<Integer> intConverter = config.getConverterOrNull(Integer.class);
        assertNotNull("Converter for Integer should be present", intConverter);
        assertEquals("Converter should correctly parse a numeric string",
                Integer.valueOf(42), intConverter.convert("42"));

        // 2️⃣  Verify that an unknown type (MyClass) yields null.
        Converter<MyClass> myClassConverter = config.getConverterOrNull(MyClass.class);
        assertNull("Converter for MyClass should be absent", myClassConverter);
    }
}

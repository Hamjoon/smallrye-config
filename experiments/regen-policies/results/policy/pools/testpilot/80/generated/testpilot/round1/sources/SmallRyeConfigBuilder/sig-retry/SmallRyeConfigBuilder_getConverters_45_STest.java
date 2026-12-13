package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getConverters_45_STest {

    // Simple POJO used for a custom converter test
    static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetConverters() {
        // Create a builder and obtain the default converters map
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<Type, ConverterWithPriority> defaultConverters = builder.getConverters();

        // The map must be non‑null and contain at least one known default converter (e.g., Integer)
        assertNotNull("Default converters map should not be null", defaultConverters);
        assertTrue("Default converters should contain Integer.class",
                defaultConverters.containsKey(Integer.class));

        // Register a custom converter with an explicit priority
        final int customPriority = 123;
        Converter<MyType> myTypeConverter = s -> new MyType(s);
        // The withConverter method expects the priority before the converter
        builder.withConverter(MyType.class, customPriority, myTypeConverter);

        // Retrieve the map again – the builder returns a live view, so the new entry should be present
        Map<Type, ConverterWithPriority> convertersAfterAdd = builder.getConverters();

        // Verify that the custom type is present
        assertTrue("Converters map should contain MyType after registration",
                convertersAfterAdd.containsKey(MyType.class));

        // Inspect the stored ConverterWithPriority for MyType
        ConverterWithPriority cw = convertersAfterAdd.get(MyType.class);
        assertNotNull("ConverterWithPriority for MyType must not be null", cw);
        // ConverterWithPriority exposes the priority as a public field
        assertEquals("Priority of the custom converter must match the one supplied",
                customPriority, cw.priority);

        // Ensure the stored converter actually converts the string as expected
        @SuppressWarnings("unchecked")
        Converter<MyType> storedConverter = (Converter<MyType>) cw.converter;
        MyType result = storedConverter.convert("test-value");
        assertNotNull("Result of conversion must not be null", result);
        assertEquals("Converted value must match the input string", "test-value", result.value);
    }
}

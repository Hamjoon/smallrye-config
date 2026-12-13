package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addConverter_42_STest {

    @Test
    public void testAddConverter() {
        // Prepare a map that will receive the converter registration
        Map<Type, ConverterWithPriority> converters = new HashMap<>();

        // A simple converter that upper‑cases strings
        Converter<String> upperCaseConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value.toUpperCase();
            }
        };

        // Register the converter for java.lang.String
        SmallRyeConfigBuilder.addConverter(String.class, upperCaseConverter, converters);

        // Verify that the map now contains exactly one entry for String.class
        assertThat(converters, aMapWithSize(1));
        assertTrue("Converter map should contain key String.class", converters.containsKey(String.class));

        // Retrieve the stored ConverterWithPriority (it implements Converter)
        Converter<?> storedConverter = converters.get(String.class);
        assertNotNull("Stored converter must not be null", storedConverter);

        // The stored converter should behave like the original one
        Object result = storedConverter.convert("hello");
        assertEquals("HELLO", result);

        // Additionally, verify that the stored instance is the same as the one we supplied
        // (ConverterWithPriority delegates to the original converter)
        // We use reflection because the delegate field is private.
        try {
            java.lang.reflect.Field delegateField = ConverterWithPriority.class.getDeclaredField("converter");
            delegateField.setAccessible(true);
            Object delegate = delegateField.get(storedConverter);
            assertSame("The delegate inside ConverterWithPriority should be the original converter",
                    upperCaseConverter, delegate);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect ConverterWithPriority internals: " + e);
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter; // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newOptionalConverter_7_SBTest {

    @Test
    public void testNewOptionalConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Create the Optional converter
        Converter<Optional<Integer>> optionalIntConverter = Converters.newOptionalConverter(intConverter);

        // Normal conversion – should wrap the result in Optional.of
        Optional<Integer> result = optionalIntConverter.convert("123");
        assertTrue("Result should be present", result.isPresent());
        assertEquals(Integer.valueOf(123), result.get());

        // Null input – delegate would throw NPE, but OptionalConverter should return empty
        Optional<Integer> nullResult = optionalIntConverter.convert(null);
        assertFalse("Result should be empty for null input", nullResult.isPresent());

        // Delegate that deliberately returns null
        Converter<String> nullReturningConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return null;
            }
        };
        Converter<Optional<String>> optionalStringConverter = Converters.newOptionalConverter(nullReturningConverter);

        // Even though delegate returns null, the Optional converter must return Optional.empty()
        Optional<String> emptyResult = optionalStringConverter.convert("any");
        assertFalse("Result should be empty when delegate returns null", emptyResult.isPresent());
    }
}

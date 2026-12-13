package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_newOptionalConverter_7_SBDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- normal delegate that converts a String to Integer -----
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                // return null for the literal "null" to test the empty‑Optional case
                return "null".equals(value) ? null : Integer.valueOf(value);
            }
        };

        // Create the Optional‑wrapping converter
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(intConverter);
        assertNotNull("The optional converter must not be null", optionalConverter);

        // 1. When the delegate returns a non‑null value we get Optional.of(value)
        Optional<Integer> present = optionalConverter.convert("42");
        assertTrue("Result should be present", present.isPresent());
        assertEquals(Integer.valueOf(42), present.get());

        // 2. When the delegate returns null we get Optional.empty()
        Optional<Integer> empty = optionalConverter.convert("null");
        assertNotNull("Result must never be null", empty);
        assertFalse("Result should be empty", empty.isPresent());

        // ----- verify that passing a null delegate throws NPE -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException expected) {
            // expected – test passes
        }
    }
}

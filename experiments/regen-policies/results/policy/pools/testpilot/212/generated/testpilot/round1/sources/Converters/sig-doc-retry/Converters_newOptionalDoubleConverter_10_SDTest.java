package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalDouble;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // 1. Verify that a null delegate causes a NullPointerException.
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // The exact message is implementation‑specific; we only verify that an NPE is thrown.
            // If you want to check the message, uncomment the line below and adjust the expected text.
            // assertThat(e.getMessage(), containsString("converter"));
        }

        // 2. Create a mock delegate converter for Double values.
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);

        // When the delegate receives "42.0" it returns the Double value 42.0.
        Mockito.when(delegate.convert("42.0")).thenReturn(42.0);
        // When the delegate receives "null" it returns null.
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // 3. Obtain the OptionalDouble converter that wraps the delegate.
        Converter<OptionalDouble> optionalDoubleConverter = Converters.newOptionalDoubleConverter(delegate);

        // 4. Convert a non‑null value – should yield a present OptionalDouble.
        OptionalDouble present = optionalDoubleConverter.convert("42.0");
        assertTrue("OptionalDouble should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalDouble value should match delegate conversion", 42.0, present.getAsDouble(), 0.000001);

        // 5. Convert a value that the delegate maps to null – should yield an empty OptionalDouble.
        OptionalDouble empty = optionalDoubleConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());
    }
}

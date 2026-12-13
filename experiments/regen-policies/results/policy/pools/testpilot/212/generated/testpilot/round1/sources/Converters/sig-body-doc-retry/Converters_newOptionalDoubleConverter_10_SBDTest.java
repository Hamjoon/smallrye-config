package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SBDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- 1. Prepare a mock delegate converter -----
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        // delegate returns a Double value
        Mockito.when(delegate.convert("123")).thenReturn(123.0);
        // delegate returns null (simulating a missing value)
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // ----- 2. Create the OptionalDouble converter -----
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // ----- 3. Verify conversion to a present OptionalDouble -----
        OptionalDouble present = optionalConverter.convert("123");
        assertTrue("OptionalDouble should be present", present.isPresent());
        assertEquals("OptionalDouble value mismatch", 123.0, present.getAsDouble(), 0.0);

        // ----- 4. Verify conversion to an empty OptionalDouble when delegate returns null -----
        OptionalDouble empty = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());

        // ----- 5. Verify that a null delegate causes a NullPointerException -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException expected) {
            // Expected exception – optionally verify the message if desired
            // assertTrue(expected.getMessage().contains("delegateConverter"));
        }
    }
}

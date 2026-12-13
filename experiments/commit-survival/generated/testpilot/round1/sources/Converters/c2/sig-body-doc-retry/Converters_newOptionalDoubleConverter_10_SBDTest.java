package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalDouble;
import org.mockito.Mockito;

public class Converters_newOptionalDoubleConverter_10_SBDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- normal behaviour -----
        // mock a delegate converter
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);
        // delegate returns a Double for a valid string
        Mockito.when(delegate.convert("42")).thenReturn(42.0);
        // delegate returns null for a string that should map to empty
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // obtain the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // conversion that yields a present OptionalDouble
        OptionalDouble present = optionalConverter.convert("42");
        assertTrue("OptionalDouble should be present", present.isPresent());
        assertEquals("OptionalDouble value mismatch", 42.0, present.getAsDouble(), 0.0);

        // conversion that yields an empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty", empty.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // The message should come from ConfigMessages.msgConverterIsNull()
            assertNotNull("Exception message should not be null", e.getMessage());
            // optional: verify it contains a hint about a null converter
            assertTrue("Message should mention null converter",
                    e.getMessage().toLowerCase().contains("null"));
        }
    }
}

package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SBTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange – a mock delegate that converts a String to Double
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23);
        Mockito.when(delegate.convert("")).thenReturn(null);
        RuntimeException boom = new RuntimeException("boom");
        Mockito.when(delegate.convert("bad")).thenThrow(boom);

        // Act – create the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert – normal conversion yields a present OptionalDouble
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present for a valid double value", present.isPresent());
        assertEquals("Converted value should match the delegate's double", 1.23, present.getAsDouble(), 0.000001);

        // Assert – delegate returning null results in an empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("");
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("1.23");
        Mockito.verify(delegate).convert("");

        // Assert – exceptions from the delegate are propagated unchanged
        try {
            optionalConverter.convert("bad");
            fail("Expected RuntimeException to be propagated from the delegate");
        } catch (RuntimeException e) {
            assertSame("The propagated exception should be the same instance thrown by the delegate", boom, e);
        }
    }
}

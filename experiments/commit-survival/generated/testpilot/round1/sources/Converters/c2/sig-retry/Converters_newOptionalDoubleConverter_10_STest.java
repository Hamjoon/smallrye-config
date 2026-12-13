package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newOptionalDoubleConverter_10_STest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange – create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);

        // Define behaviour for the delegate
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23);
        Mockito.when(delegate.convert("null")).thenReturn(null);
        RuntimeException boom = new RuntimeException("boom");
        Mockito.when(delegate.convert("bad")).thenThrow(boom);

        // Act – create the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert – successful conversion yields a present OptionalDouble
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present", present.isPresent());
        assertEquals("Converted value should match", 1.23, present.getAsDouble(), 0.000001);

        // Assert – null from delegate yields an empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());

        // Assert – exception from delegate propagates unchanged
        try {
            optionalConverter.convert("bad");
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertSame("Exception should be the same instance thrown by delegate", boom, e);
        }

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("1.23");
        Mockito.verify(delegate).convert("null");
        Mockito.verify(delegate).convert("bad");
    }
}

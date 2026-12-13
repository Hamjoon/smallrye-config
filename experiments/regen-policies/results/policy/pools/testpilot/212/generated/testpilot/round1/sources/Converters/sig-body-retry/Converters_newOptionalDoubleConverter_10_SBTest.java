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
public class Converters_newOptionalDoubleConverter_10_SBTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ------------------------------------------------------------
        // Arrange – create a mock delegate Converter<Double>
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);

        // Normal conversion – returns a Double
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23);
        // Null/empty conversion – returns null (should become OptionalDouble.empty)
        Mockito.when(delegate.convert(null)).thenReturn(null);
        // Exception case – delegate throws an exception that must be propagated
        IllegalArgumentException badException = new IllegalArgumentException("bad value");
        Mockito.when(delegate.convert("bad")).thenThrow(badException);

        // ------------------------------------------------------------
        // Act – obtain the OptionalDouble converter
        // ------------------------------------------------------------
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // ------------------------------------------------------------
        // Assert – normal value is wrapped correctly
        // ------------------------------------------------------------
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present for a valid Double", present.isPresent());
        assertEquals("Wrapped double value is incorrect", 1.23, present.getAsDouble(), 0.000001);

        // ------------------------------------------------------------
        // Assert – null input yields an empty OptionalDouble
        // ------------------------------------------------------------
        OptionalDouble empty = optionalConverter.convert(null);
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());

        // ------------------------------------------------------------
        // Assert – exception from delegate is propagated unchanged
        // ------------------------------------------------------------
        try {
            optionalConverter.convert("bad");
            fail("Expected IllegalArgumentException to be propagated from delegate");
        } catch (IllegalArgumentException e) {
            assertSame("Propagated exception should be the same instance", badException, e);
        }

        // ------------------------------------------------------------
        // Verify – delegate was invoked with the expected arguments
        // ------------------------------------------------------------
        Mockito.verify(delegate).convert("1.23");
        Mockito.verify(delegate).convert(null);
        Mockito.verify(delegate).convert("bad");
    }
}

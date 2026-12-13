package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalDouble;

import static org.junit.Assert.*;

public class Converters_newOptionalDoubleConverter_10_STest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange: create a mock delegate converter for Double values
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);

        // Stub successful conversion
        Mockito.when(delegate.convert("12.34")).thenReturn(12.34);
        // Stub conversion that yields null (should become OptionalDouble.empty())
        Mockito.when(delegate.convert("null")).thenReturn(null);
        // Stub conversion that throws a ConfigMessages exception
        RuntimeException conversionException = new IllegalArgumentException("bad number");
        Mockito.when(delegate.convert("bad")).thenThrow(conversionException);

        // Act: obtain the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert: normal value is wrapped in OptionalDouble
        OptionalDouble result = optionalConverter.convert("12.34");
        assertTrue("OptionalDouble should be present for a valid Double", result.isPresent());
        assertEquals("Wrapped value should match the delegate conversion", 12.34, result.getAsDouble(), 0.00001);

        // Assert: null from delegate becomes OptionalDouble.empty()
        OptionalDouble emptyResult = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", emptyResult.isPresent());

        // Assert: exception from delegate propagates unchanged
        try {
            optionalConverter.convert("bad");
            fail("Exception from delegate should propagate to the caller");
        } catch (RuntimeException e) {
            assertSame("The thrown exception should be the same as the delegate's", conversionException, e);
        }

        // Verify that the delegate was called with the expected arguments
        Mockito.verify(delegate).convert("12.34");
        Mockito.verify(delegate).convert("null");
        Mockito.verify(delegate).convert("bad");
    }
}

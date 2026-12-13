package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_STest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter for Integer values
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);

        // Normal conversion – delegate returns a non‑null Integer
        Mockito.when(delegate.convert("42")).thenReturn(42);
        // Null input – delegate returns null
        Mockito.when(delegate.convert(null)).thenReturn(null);
        // Exceptional conversion – delegate throws an IllegalArgumentException
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot parse"));

        // Act: obtain the OptionalInt converter
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: successful conversion yields a present OptionalInt with the correct value
        OptionalInt result = optionalIntConverter.convert("42");
        assertTrue("OptionalInt should be present for valid input", result.isPresent());
        assertEquals("OptionalInt value should match delegate conversion", 42, result.getAsInt());

        // Assert: null input yields an empty OptionalInt
        OptionalInt emptyResult = optionalIntConverter.convert(null);
        assertFalse("OptionalInt should be empty for null input", emptyResult.isPresent());

        // Assert: exception from delegate propagates unchanged
        try {
            optionalIntConverter.convert("bad");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("cannot parse"));
        }

        // Verify that the delegate was called exactly as expected
        Mockito.verify(delegate).convert("42");
        Mockito.verify(delegate).convert(null);
        Mockito.verify(delegate).convert("bad");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

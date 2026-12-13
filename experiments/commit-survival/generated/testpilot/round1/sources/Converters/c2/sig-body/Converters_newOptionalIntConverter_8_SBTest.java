package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBTest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter for Integer values
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);
        Mockito.when(delegate.convert(null)).thenReturn(null);

        // Act: obtain the OptionalInt converter
        Converter<OptionalInt> optionalConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: normal conversion yields a present OptionalInt
        OptionalInt present = optionalConverter.convert("123");
        assertTrue("OptionalInt should be present for value \"123\"", present.isPresent());
        assertEquals("OptionalInt value should be 123", 123, present.getAsInt());

        // Assert: null input yields an empty OptionalInt
        OptionalInt empty = optionalConverter.convert(null);
        assertFalse("OptionalInt should be empty for null input", empty.isPresent());

        // Verify that the delegate was invoked with the same arguments
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert(null);

        // Assert: exception from delegate propagates unchanged
        RuntimeException boom = new RuntimeException("boom");
        Mockito.when(delegate.convert("bad")).thenThrow(boom);
        try {
            optionalConverter.convert("bad");
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            assertSame("Exception should be the same instance thrown by delegate", boom, e);
        }
    }
}

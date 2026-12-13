package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalLongConverter(Converter)}.
 */
public class Converters_newOptionalLongConverter_9_STest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate converter for Long values
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("empty")).thenReturn(null);

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);

        // Assert: when the delegate returns a non‑null Long, the result is present
        OptionalLong present = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalLong value should match delegate Long value", 123L, present.getAsLong());

        // Assert: when the delegate returns null, the result is empty
        OptionalLong empty = optionalConverter.convert("empty");
        assertFalse("OptionalLong should be empty for null delegate result", empty.isPresent());

        // Verify that the delegate was invoked with the exact strings we supplied
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("empty");
    }
}

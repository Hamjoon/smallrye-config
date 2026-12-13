package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalLongConverter(Converter)}.
 */
public class Converters_newOptionalLongConverter_9_SBTest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate Converter<Long>
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("empty")).thenReturn(null);
        RuntimeException boom = new RuntimeException("boom");
        Mockito.when(delegate.convert("bad")).thenThrow(boom);

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // Assert: normal conversion yields a present OptionalLong
        OptionalLong present = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present for value \"123\"", present.isPresent());
        assertEquals("OptionalLong value should be 123L", 123L, present.getAsLong());

        // Assert: delegate returning null yields an empty OptionalLong
        OptionalLong empty = optionalLongConverter.convert("empty");
        assertFalse("OptionalLong should be empty when delegate returns null", empty.isPresent());

        // Assert: exception from delegate propagates unchanged
        try {
            optionalLongConverter.convert("bad");
            fail("Expected RuntimeException to be propagated from delegate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception should be the same instance thrown by delegate", boom, e);
        }
    }
}

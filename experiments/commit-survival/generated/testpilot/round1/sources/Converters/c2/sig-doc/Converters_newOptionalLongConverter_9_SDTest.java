package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalLong;
import org.mockito.Mockito;
import io.smallrye.config.Converter;

public class Converters_newOptionalLongConverter_9_SDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- happy path: delegate returns a non‑null Long -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Converter<OptionalLong> optConverter = Converters.newOptionalLongConverter(delegate);

        OptionalLong result = optConverter.convert("123");
        assertTrue("OptionalLong should be present", result.isPresent());
        assertEquals("OptionalLong value should match delegate", 123L, result.getAsLong());

        // ----- delegate returns null -> OptionalLong.empty() -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalLong emptyResult = optConverter.convert("null");
        assertFalse("OptionalLong should be empty when delegate returns null", emptyResult.isPresent());

        // ----- null delegate should cause NPE with proper message -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertEquals(ConfigMessages.msg.delegateConverterIsNull(), e.getMessage());
        }
    }
}

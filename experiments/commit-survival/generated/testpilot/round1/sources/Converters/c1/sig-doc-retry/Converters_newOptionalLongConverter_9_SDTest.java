package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalLong;

import static org.junit.Assert.*;

public class Converters_newOptionalLongConverter_9_SDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- normal behaviour with a non‑null delegate -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);
        assertNotNull("The returned converter must not be null", optionalConverter);

        // value present
        OptionalLong present = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalLong value must match delegate conversion", 123L, present.getAsLong());

        // value absent
        OptionalLong absent = optionalConverter.convert("null");
        assertFalse("OptionalLong should be empty for null delegate result", absent.isPresent());

        // verify delegate was called with the expected arguments
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("null");

        // ----- behaviour when the delegate itself is null -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertEquals("Exception message must match ConfigMessages.msgConverterIsNull()",
                    ConfigMessages.msg().msgConverterIsNull(), e.getMessage());
        }
    }
}

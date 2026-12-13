package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Converter; // Fixed import: Converter is now in the main package
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalLongConverter(Converter)}.
 */
public class Converters_newOptionalLongConverter_9_SDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- normal delegate behaviour -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // value present
        OptionalLong present = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present", present.isPresent());
        assertEquals("OptionalLong value mismatch", 123L, present.getAsLong());

        // value absent (delegate returned null)
        OptionalLong absent = optionalLongConverter.convert("null");
        assertFalse("OptionalLong should be empty when delegate returns null", absent.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // The message should come from ConfigMessages.msgConverterIsNull()
            assertEquals(ConfigMessages.msgConverterIsNull(), e.getMessage());
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.OptionalInt;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // ----- happy path: delegate returns a non‑null Integer -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);
        OptionalInt opt = optionalIntConverter.convert("42");
        assertTrue("OptionalInt should be present when delegate returns a value", opt.isPresent());
        assertEquals("OptionalInt value should match delegate's Integer", 42, opt.getAsInt());

        // ----- delegate returns null -> OptionalInt.empty() -----
        Mockito.when(delegate.convert("none")).thenReturn(null);
        OptionalInt emptyOpt = optionalIntConverter.convert("none");
        assertFalse("OptionalInt should be empty when delegate returns null", emptyOpt.isPresent());

        // ----- null delegate should cause NPE with a meaningful message -----
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The message is produced by ConfigMessages.msg.delegateConverterIsNull()
            // Verify that the message mentions the delegate converter.
            assertThat(e.getMessage(), Matchers.containsString("delegate"));
        }
    }
}

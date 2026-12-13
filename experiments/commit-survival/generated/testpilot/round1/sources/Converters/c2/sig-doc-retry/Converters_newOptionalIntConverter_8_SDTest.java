package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newOptionalIntConverter_8_SDTest {

    @Test
    public void testNewOptionalIntConverter() {
        // ----- normal delegate behaviour -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("none")).thenReturn(null);

        // Create the OptionalInt converter
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // 1. Delegate returns a non‑null Integer → OptionalInt with that value
        OptionalInt present = optionalIntConverter.convert("42");
        assertTrue("OptionalInt should be present", present.isPresent());
        assertEquals("OptionalInt value should match delegate", 42, present.getAsInt());

        // 2. Delegate returns null → OptionalInt.empty()
        OptionalInt empty = optionalIntConverter.convert("none");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalIntConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // Verify the message comes from ConfigMessages
            assertThat(e.getMessage(), Matchers.is(ConfigMessages.msgConverterIsNull()));
        }
    }
}

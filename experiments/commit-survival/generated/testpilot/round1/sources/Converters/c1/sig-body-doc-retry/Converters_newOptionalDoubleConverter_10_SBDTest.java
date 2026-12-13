package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.OptionalDouble;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SBDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- 1. Normal conversion (delegate returns a non‑null Double) -----
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123.45")).thenReturn(123.45);

        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);
        assertNotNull("The returned converter must not be null", optionalConverter);

        OptionalDouble opt = optionalConverter.convert("123.45");
        assertTrue("OptionalDouble should be present when delegate returns a value", opt.isPresent());
        assertEquals("The value inside OptionalDouble must match the delegate's value",
                123.45, opt.getAsDouble(), 0.000001);

        // ----- 2. Null conversion (delegate returns null) -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalDouble emptyOpt = optionalConverter.convert("null");
        assertFalse("OptionalDouble must be empty when delegate returns null", emptyOpt.isPresent());

        // ----- 3. Null delegate should cause NPE with a clear message -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The message is produced by ConfigMessages.msgConverterIsNull()
            // We only assert that it mentions the parameter name.
            assertThat(e.getMessage(), Matchers.containsString("delegateConverter"));
        }
    }
}

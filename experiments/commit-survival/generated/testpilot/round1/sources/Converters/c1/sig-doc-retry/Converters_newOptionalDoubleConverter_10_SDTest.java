package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.OptionalDouble;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // -------------------------------------------------
        // 1) Delegate returns a non‑null Double → OptionalDouble with that value
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn(2.5);

        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);
        OptionalDouble opt = optionalConverter.convert("value");

        assertTrue("OptionalDouble should be present when delegate returns a value", opt.isPresent());
        assertEquals("OptionalDouble value must match delegate's Double", 2.5, opt.getAsDouble(), 0.000001);

        // -------------------------------------------------
        // 2) Delegate returns null → OptionalDouble.empty()
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Double> nullReturningDelegate = (Converter<Double>) Mockito.mock(Converter.class);
        Mockito.when(nullReturningDelegate.convert("null")).thenReturn(null);

        Converter<OptionalDouble> optionalConverter2 = Converters.newOptionalDoubleConverter(nullReturningDelegate);
        OptionalDouble opt2 = optionalConverter2.convert("null");

        assertFalse("OptionalDouble must be empty when delegate returns null", opt2.isPresent());

        // -------------------------------------------------
        // 3) Passing a null delegate must throw NPE with the expected message
        // -------------------------------------------------
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            // The message is defined in ConfigMessages; we only assert that it mentions "converter"
            assertThat(e.getMessage(), Matchers.containsString("converter"));
        }
    }
}

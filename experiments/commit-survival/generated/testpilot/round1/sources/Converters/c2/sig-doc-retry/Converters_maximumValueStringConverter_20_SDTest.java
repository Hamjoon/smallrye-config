package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // -----------------------------------------------------------------
        // 1. Normal behaviour – value below the maximum (inclusive = true)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        // delegate must be able to convert the maximum value at construction time
        Mockito.when(delegate.convert("10")).thenReturn(10);
        // create the wrapper (inclusive = true)
        Converter<Integer> wrapperInclusive = Converters.maximumValueStringConverter(delegate, "10", true);
        // stub conversion of a valid value
        Mockito.when(delegate.convert("5")).thenReturn(5);
        // conversion should succeed and return the delegate result
        assertEquals(Integer.valueOf(5), wrapperInclusive.convert("5"));

        // -----------------------------------------------------------------
        // 2. Inclusive = false – value equal to the maximum must be rejected
        // -----------------------------------------------------------------
        Converter<Integer> wrapperExclusive = Converters.maximumValueStringConverter(delegate, "10", false);
        // delegate conversion for the same value (10) is already stubbed
        try {
            wrapperExclusive.convert("10");
            fail("Expected IllegalArgumentException because value equals the exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected – the message comes from ConfigMessages
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.maximumValue("10", false)));
        }

        // -----------------------------------------------------------------
        // 3. Value greater than the maximum must be rejected (both modes)
        // -----------------------------------------------------------------
        Mockito.when(delegate.convert("15")).thenReturn(15);
        // inclusive mode
        try {
            wrapperInclusive.convert("15");
            fail("Expected IllegalArgumentException because value exceeds the inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.maximumValue("10", true)));
        }
        // exclusive mode
        try {
            wrapperExclusive.convert("15");
            fail("Expected IllegalArgumentException because value exceeds the exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.maximumValue("10", false)));
        }

        // -----------------------------------------------------------------
        // 4. Illegal maximum value – delegate fails to convert the supplied maximum
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("not-a-number"))
               .thenAnswer((Answer<Integer>) invocation -> {
                   throw new IllegalArgumentException("cannot parse");
               });

        try {
            Converters.maximumValueStringConverter(badDelegate, "not-a-number", true);
            fail("Expected IllegalArgumentException because the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The wrapper should propagate the conversion failure
            assertThat(e.getMessage(), containsString("cannot parse"));
        }
    }
}

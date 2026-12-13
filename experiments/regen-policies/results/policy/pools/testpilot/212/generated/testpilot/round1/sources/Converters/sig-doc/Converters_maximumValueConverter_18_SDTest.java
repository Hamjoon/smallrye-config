package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate behaviour for a few representative inputs
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // inclusive maximum = 10
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);
        // exclusive maximum = 10
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // ----- act & assert --------------------------------------------------
        // inclusive: values <= 10 are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // inclusive: value > 10 must fail
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should mention the configured maximum value (10) and that it is inclusive
            String msg = e.getMessage();
            assertThat(msg, Matchers.allOf(
                    Matchers.containsString("10"),
                    Matchers.containsString("inclusive")
            ));
        }

        // exclusive: values < 10 are accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // exclusive: value == 10 must fail
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should mention the configured maximum value (10) and that it is exclusive
            String msg = e.getMessage();
            assertThat(msg, Matchers.allOf(
                    Matchers.containsString("10"),
                    Matchers.not(Matchers.containsString("inclusive"))
            ));
        }

        // exclusive: value > 10 must also fail (same exception as above)
        try {
            exclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding exclusive maximum");
        } catch (IllegalArgumentException e) {
            // reuse the same checks – the message must still contain the maximum value
            String msg = e.getMessage();
            assertThat(msg, Matchers.containsString("10"));
        }

        // Verify that the delegate was invoked exactly once per conversion attempt
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("11");
        Mockito.verify(delegate).convert("9");
    }
}

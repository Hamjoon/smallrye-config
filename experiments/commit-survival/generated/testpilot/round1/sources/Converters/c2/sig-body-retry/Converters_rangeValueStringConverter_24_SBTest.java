package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- arrange -------------------------------------------------------
        // Create a mock Converter<Integer> that parses the string to an Integer.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString())).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) {
                String arg = invocation.getArgument(0);
                return Integer.valueOf(arg);
            }
        });

        // Build a range converter: [10, 20)  (10 inclusive, 20 exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10", true,
                "20", false);

        // ----- act & assert ---------------------------------------------------
        // 1. Value inside the range should be converted correctly.
        Integer inside = rangeConverter.convert("15");
        assertEquals(Integer.valueOf(15), inside);
        // Verify that the delegate was used for the conversion.
        Mockito.verify(delegate).convert("15");

        // 2. Value equal to the lower bound (inclusive) should be accepted.
        Integer lower = rangeConverter.convert("10");
        assertEquals(Integer.valueOf(10), lower);
        Mockito.verify(delegate).convert("10");

        // 3. Value equal to the upper bound (exclusive) must cause an exception.
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value outside the exclusive upper bound");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending value and the configured bounds.
            String msg = e.getMessage();
            assertThat(msg, containsString("20"));
            assertThat(msg, containsString("10"));
            assertThat(msg, containsString("20"));
        }

        // 4. Value below the lower bound must also cause an exception.
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below the lower bound");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertThat(msg, containsString("5"));
            assertThat(msg, containsString("10"));
        }

        // Verify that the delegate was invoked for each conversion attempt.
        Mockito.verify(delegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}

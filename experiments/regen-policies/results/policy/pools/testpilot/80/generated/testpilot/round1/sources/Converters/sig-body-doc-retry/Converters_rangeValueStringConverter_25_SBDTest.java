package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Comparator;

public class Converters_rangeValueStringConverter_25_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Mock a delegate converter that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Create the range‑validating converter (inclusive 10..20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10", true,
                "20", true);

        // Verify that the delegate was used to convert the boundary strings
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // Values inside the range should be converted successfully
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20")); // upper bound inclusive

        // Values outside the range should cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Also test exclusive bounds by creating a new converter (10 exclusive, 20 exclusive)
        Converter<Integer> exclusiveConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10", false,
                "20", false);

        // Lower and upper bounds themselves are now illegal
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for exclusive lower bound");
        } catch (IllegalArgumentException ignored) {}

        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for exclusive upper bound");
        } catch (IllegalArgumentException ignored) {}

        // A value strictly inside the exclusive range should succeed
        assertThat(exclusiveConverter.convert("15"), is(15));
    }
}

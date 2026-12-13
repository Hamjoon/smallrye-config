package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that converts a String to Integer
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // -----------------------------------------------------------------
        // Act – create the range converter (10 ≤ x < 20)
        // -----------------------------------------------------------------
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10",   // minimum value as String
                true,   // inclusive minimum
                "20",   // maximum value as String
                false   // exclusive maximum
        );

        // -----------------------------------------------------------------
        // Verify that the delegate was used to convert the boundary strings
        // -----------------------------------------------------------------
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // -----------------------------------------------------------------
        // Assert – values inside the range are converted correctly
        // -----------------------------------------------------------------
        assertThat(rangeConverter.convert("15"), is(15));
        assertThat(rangeConverter.convert("10"), is(10)); // inclusive lower bound

        // -----------------------------------------------------------------
        // Assert – values outside the range cause an exception
        // -----------------------------------------------------------------
        try {
            rangeConverter.convert("20"); // exclusive upper bound
            fail("Expected an exception for value outside the exclusive upper bound");
        } catch (RuntimeException e) {
            // The exact exception type/message is implementation‑specific;
            // we only assert that an exception is thrown.
            assertThat(e.getMessage(), notNullValue());
        }

        try {
            rangeConverter.convert("9"); // below inclusive lower bound
            fail("Expected an exception for value below the inclusive lower bound");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), notNullValue());
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;   // fixed import
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- Arrange -------------------------------------------------------
        // A simple Integer converter that we can spy on
        Converter<Integer> realDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.spy(realDelegate);

        Comparator<Integer> comparator = Integer::compareTo;
        String minimum = "5";

        // ----- Act -----------------------------------------------------------
        // inclusive = true
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, minimum, true);

        // exclusive = false
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, minimum, false);

        // ----- Verify creation side‑effects ---------------------------------
        // The delegate must have been asked to convert the minimum value once for each call
        Mockito.verify(delegate, Mockito.times(2)).convert(minimum);

        // ----- Inclusive behaviour -------------------------------------------
        // value equal to minimum is accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value greater than minimum is accepted
        assertEquals(Integer.valueOf(6), inclusiveConverter.convert("6"));
        // value lower than minimum is rejected
        try {
            inclusiveConverter.convert("4");
            fail("Expected IllegalArgumentException for value below minimum (inclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- Exclusive behaviour -------------------------------------------
        // value equal to minimum is rejected when exclusive = false
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value equal to minimum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value greater than minimum is accepted
        assertEquals(Integer.valueOf(6), exclusiveConverter.convert("6"));
        // value lower than minimum is rejected
        try {
            exclusiveConverter.convert("4");
            fail("Expected IllegalArgumentException for value below minimum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- Additional sanity checks --------------------------------------
        // Ensure the delegate was used for the non‑minimum values as well
        Mockito.verify(delegate, Mockito.times(1)).convert("6");
        Mockito.verify(delegate, Mockito.times(1)).convert("4");
    }
}

package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_SBDTest {

    /**
     * Verifies that the converter returned by {@code minimumValueStringConverter}
     * <ul>
     *   <li>converts the supplied minimum string during construction and throws {@code IllegalArgumentException}
     *       if that conversion fails,</li>
     *   <li>accepts values that satisfy the minimum constraint (inclusive or exclusive as requested),</li>
     *   <li>rejects values that violate the constraint with an {@code IllegalArgumentException}.</li>
     * </ul>
     */
    @Test
    public void testMinimumValueStringConverter() {
        // ----- 1. Construction fails when the minimum value cannot be converted -----
        Comparator<Integer> intComparator = Integer::compareTo;
        Converter<Integer> intConverter = Integer::valueOf; // simple delegate

        try {
            Converters.minimumValueStringConverter(intComparator, intConverter, "not-a-number", true);
            fail("Expected IllegalArgumentException because the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected – the message is produced by ConfigMessages, we only need to know that it is thrown
        }

        // ----- 2. Inclusive minimum – value equal to the minimum is accepted -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                intComparator,
                intConverter,
                "10",          // minimum value as string
                true           // inclusive
        );

        // value equal to the minimum
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than the minimum
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        // value lower than the minimum must cause an exception
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- 3. Exclusive minimum – value equal to the minimum is rejected -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                intComparator,
                intConverter,
                "20",          // minimum value as string
                false          // exclusive
        );

        // value greater than the minimum
        assertEquals(Integer.valueOf(25), exclusiveConverter.convert("25"));
        // value equal to the minimum must cause an exception
        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value lower than the minimum must also cause an exception
        try {
            exclusiveConverter.convert("19");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}

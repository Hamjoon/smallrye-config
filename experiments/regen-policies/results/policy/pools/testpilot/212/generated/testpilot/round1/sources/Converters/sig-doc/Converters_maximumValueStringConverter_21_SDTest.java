package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class Converters_maximumValueStringConverter_21_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> intDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> naturalOrder = Comparator.naturalOrder();

        // ---------- Inclusive case (inclusive = true) ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", true);

        // values below the maximum should be accepted
        assertEquals(Integer.valueOf(9), inclusiveConverter.convert("9"));
        // value equal to the maximum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value above the maximum should cause a ConfigException
        try {
            inclusiveConverter.convert("11");
            fail("Expected ConfigException for value exceeding inclusive maximum");
        } catch (ConfigException e) {
            // verify that the message comes from ConfigMessages.maxValueViolation
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ---------- Exclusive case (inclusive = false) ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", false);

        // values below the maximum should be accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // value equal to the maximum should now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value equal to exclusive maximum");
        } catch (ConfigException e) {
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ---------- Illegal maximum value (conversion failure) ----------
        try {
            Converters.maximumValueStringConverter(
                    naturalOrder, intDelegate, "not-a-number", true);
            fail("Expected IllegalArgumentException when the maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}

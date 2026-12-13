package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;   // <-- added import
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueConverter_15_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Setup common objects -----
        Comparator<Integer> naturalOrder = Integer::compareTo;
        // simple delegate that parses an integer from a string
        Converter<Integer> delegate = Integer::valueOf;

        // ----- Inclusive = true (value equal to minimum is allowed) -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                naturalOrder,
                delegate,
                10,               // minimum value
                true);            // inclusive

        // value equal to minimum -> should succeed
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than minimum -> should succeed
        assertEquals(Integer.valueOf(20), inclusiveConverter.convert("20"));
        // value lower than minimum -> should fail
        try {
            inclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum (inclusive)");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages; we only verify that an exception is thrown
            assertNotNull(e.getMessage());
        }

        // ----- Inclusive = false (value equal to minimum is NOT allowed) -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                naturalOrder,
                delegate,
                10,               // minimum value
                false);           // exclusive

        // value greater than minimum -> should succeed
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
        // value equal to minimum -> should fail
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to minimum (exclusive)");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }
        // value lower than minimum -> should also fail
        try {
            exclusiveConverter.convert("0");
            fail("Expected IllegalArgumentException for value below minimum (exclusive)");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_20_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- delegate that simply parses an Integer -----
        Converter<Integer> delegate = Integer::valueOf;

        // ----- inclusive case: maximum = 10, inclusive = true -----
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", true);

        // values below the maximum should be converted normally
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is allowed when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // a value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value
            assertTrue(e.getMessage().contains("10"));
        }

        // ----- exclusive case: maximum = 20, inclusive = false -----
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "20", false);

        // values below the maximum are fine
        assertEquals(Integer.valueOf(19), exclusiveConverter.convert("19"));
        // the maximum itself is NOT allowed when inclusive = false
        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("20"));
        }

        // a value above the maximum also fails
        try {
            exclusiveConverter.convert("21");
            fail("Expected IllegalArgumentException for value exceeding exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("20"));
        }
    }
}

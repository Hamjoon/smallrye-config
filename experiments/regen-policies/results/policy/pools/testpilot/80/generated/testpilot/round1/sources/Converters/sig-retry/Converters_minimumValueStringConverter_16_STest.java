package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_16_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", true);

        // value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // value lower than the minimum should cause a ConfigException
        try {
            inclusiveConverter.convert("9");
            fail("Expected ConfigException for value below inclusive minimum");
        } catch (ConfigException e) {
            // expected – optionally verify the message contains the minimum value
            assertTrue(e.getMessage().contains("10"));
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", false);

        // value equal to the minimum should now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException e) {
            // expected
            assertTrue(e.getMessage().contains("10"));
        }

        // value greater than the minimum should still be accepted
        assertEquals(Integer.valueOf(20), exclusiveConverter.convert("20"));
    }
}

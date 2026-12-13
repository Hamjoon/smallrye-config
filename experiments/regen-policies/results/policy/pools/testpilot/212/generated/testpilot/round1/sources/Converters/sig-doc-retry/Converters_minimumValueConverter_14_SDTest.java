package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.common.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueConverter_14_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive minimum (>= 10) ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 10, true);

        // Values above the minimum are accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        // The exact minimum is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Values below the minimum must cause a ConfigException with the correct message
        try {
            inclusiveConverter.convert("9");
            fail("Expected ConfigException for value below inclusive minimum");
        } catch (ConfigException e) {
            String expectedMessage = ConfigMessages.msg.minimumValueNotMet("9", 10, true);
            assertEquals(expectedMessage, e.getMessage());
        }

        // ---------- Exclusive minimum (> 10) ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 10, false);

        // Values above the minimum are accepted
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
        // The exact minimum is NOT accepted when inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException e) {
            String expectedMessage = ConfigMessages.msg.minimumValueNotMet("10", 10, false);
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}

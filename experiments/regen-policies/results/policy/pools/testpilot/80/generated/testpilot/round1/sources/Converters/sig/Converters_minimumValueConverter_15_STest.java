package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueConverter_15_STest {

    @Test
    public void testMinimumValueConverter() {
        // Arrange: a natural order comparator for Integer and a simple delegate that parses an Integer
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;
        Integer minimum = 10;
        boolean inclusive = true;

        // Act: create the minimum‑value enforcing converter
        Converter<Integer> converter = Converters.minimumValueConverter(comparator, delegate, minimum, inclusive);

        // Assert: a value above the minimum converts successfully
        Integer above = converter.convert("15");
        assertEquals(Integer.valueOf(15), above);

        // Assert: a value equal to the minimum converts successfully when inclusive
        Integer equal = converter.convert("10");
        assertEquals(Integer.valueOf(10), equal);

        // Assert: a value below the minimum causes the expected exception
        try {
            converter.convert("5");
            fail("Expected an exception because the value is below the minimum");
        } catch (Exception e) {
            // The message should be the one produced by ConfigMessages
            String expectedMessage = ConfigMessages.msg.minimumValueNotMet(minimum, 5).getMessage();
            assertEquals(expectedMessage, e.getMessage());
        }

        // Now test the exclusive case (inclusive = false)
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(comparator, delegate, minimum, false);

        // Value equal to the minimum must now fail
        try {
            exclusiveConverter.convert("10");
            fail("Expected an exception because the value equals the minimum in exclusive mode");
        } catch (Exception e) {
            String expectedMessage = ConfigMessages.msg.minimumValueNotMet(minimum, 10).getMessage();
            assertEquals(expectedMessage, e.getMessage());
        }

        // Value above the minimum still succeeds
        Integer aboveExclusive = exclusiveConverter.convert("11");
        assertEquals(Integer.valueOf(11), aboveExclusive);
    }
}

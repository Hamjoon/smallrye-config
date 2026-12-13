package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_patternValidatingConverter_26_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a simple delegate that converts a numeric string to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Pattern numericPattern = Pattern.compile("\\d+");

        // Act – create the validating converter
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, numericPattern);

        // Assert – a value that matches the pattern is converted correctly
        Integer result = validatingConverter.convert("12345");
        assertEquals(Integer.valueOf(12345), result);

        // Assert – a value that does NOT match the pattern causes an IllegalArgumentException
        try {
            validatingConverter.convert("12a45");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The exception message should contain the offending value and the pattern
            String msg = e.getMessage();
            assertThat(msg, allOf(
                    containsString("12a45"),
                    containsString(numericPattern.pattern())
            ));
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.regex.Pattern;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, Pattern)}.
 */
public class Converters_patternValidatingConverter_26_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a delegate converter that simply returns a fixed value
        @SuppressWarnings("unchecked")
        io.smallrye.config.spi.Converter<String> delegate = (io.smallrye.config.spi.Converter<String>) Mockito.mock(io.smallrye.config.spi.Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("converted");

        // The pattern only accepts one or more digits
        Pattern digitPattern = Pattern.compile("\\d+");

        // Act – create the validating converter
        io.smallrye.config.spi.Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, digitPattern);

        // -----------------------------------------------------------------
        // 1. When the input matches the pattern the delegate is invoked and
        //    its result is returned.
        // -----------------------------------------------------------------
        String okResult = validatingConverter.convert("123");
        assertEquals("converted", okResult);
        Mockito.verify(delegate).convert("123");

        // -----------------------------------------------------------------
        // 2. When the input does NOT match the pattern an IllegalArgumentException
        //    is thrown (the message is produced by ConfigMessages.msgPatternInvalid).
        // -----------------------------------------------------------------
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending value and the pattern description
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("abc"),
                    Matchers.containsString(digitPattern.pattern())
            ));
        }
    }
}

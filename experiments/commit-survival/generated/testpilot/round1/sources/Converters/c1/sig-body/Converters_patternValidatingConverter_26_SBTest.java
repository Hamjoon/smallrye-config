package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_patternValidatingConverter_26_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- happy path ----------------------------------------------------
        // delegate that simply returns the input string
        @SuppressWarnings("unchecked")
        Converter<String> happyDelegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(happyDelegate.convert("12345")).thenReturn("12345");

        Pattern digitPattern = Pattern.compile("\\d+");
        Converter<String> happyConverter = Converters.patternValidatingConverter(happyDelegate, digitPattern);

        // conversion should succeed and delegate should be invoked
        String result = happyConverter.convert("12345");
        assertThat(result, is("12345"));
        Mockito.verify(happyDelegate, Mockito.times(1)).convert("12345");

        // ----- failure path --------------------------------------------------
        // delegate that would be called if pattern matched (should not be called)
        @SuppressWarnings("unchecked")
        Converter<String> badDelegate = (Converter<String>) Mockito.mock(Converter.class);

        Converter<String> badConverter = Converters.patternValidatingConverter(badDelegate, digitPattern);

        try {
            badConverter.convert("abcde");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the offending value and pattern
            String expectedMsgPart = ConfigMessages.msg.patternInvalid("abcde", digitPattern).getMessage();
            assertThat(e.getMessage(), containsString("abcde"));
            assertThat(e.getMessage(), containsString(digitPattern.pattern()));
            // Ensure the delegate was never invoked
            Mockito.verify(badDelegate, Mockito.never()).convert(Mockito.anyString());
        }
    }
}

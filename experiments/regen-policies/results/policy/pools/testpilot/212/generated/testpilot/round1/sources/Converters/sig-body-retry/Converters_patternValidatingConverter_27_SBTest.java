package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a mock delegate that converts a numeric string to an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // The pattern only allows one or more digits
        String digitPattern = "^[0-9]+$";
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, digitPattern);

        // Act & Assert – valid input should be delegated and the result returned
        int value = validatingConverter.convert("123");
        assertEquals(123, value);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Act & Assert – invalid input should cause an IllegalArgumentException
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException for input not matching the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain both the offending value and the pattern
            assertThat(e.getMessage(), Matchers.containsString("abc"));
            assertThat(e.getMessage(), Matchers.containsString(digitPattern));
        }

        // Verify that the delegate was *not* invoked for the invalid value
        Mockito.verify(delegate, Mockito.times(1)).convert(Mockito.anyString());
    }
}

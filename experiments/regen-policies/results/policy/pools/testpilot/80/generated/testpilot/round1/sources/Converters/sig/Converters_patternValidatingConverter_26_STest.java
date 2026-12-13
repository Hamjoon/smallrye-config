package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, java.util.regex.Pattern)}.
 */
public class Converters_patternValidatingConverter_26_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Pattern digits = Pattern.compile("\\d+");
        Integer expected = 42;
        Mockito.when(delegate.convert("123")).thenReturn(expected);

        // Act – create the validating converter
        Converter<Integer> validating = Converters.patternValidatingConverter(delegate, digits);

        // Assert – matching value is delegated correctly
        Integer actual = validating.convert("123");
        assertThat(actual, is(expected));
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Assert – non‑matching value causes an IllegalArgumentException
        try {
            validating.convert("abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages.invalidPattern(...)
            String expectedMsg = ConfigMessages.get().invalidPattern("abc", digits);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // Verify that the delegate was never called for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert("abc");
    }
}

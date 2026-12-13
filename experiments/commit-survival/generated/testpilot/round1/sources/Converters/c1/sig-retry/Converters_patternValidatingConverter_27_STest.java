package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a mock delegate that simply returns the integer value of the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act – create a validating converter that only accepts digits
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, "\\d+");

        // Assert – a matching value is delegated correctly
        Integer value = validatingConverter.convert("123");
        assertEquals(Integer.valueOf(123), value);
        Mockito.verify(delegate).convert("123");

        // Assert – a non‑matching value causes an IllegalArgumentException with a helpful message
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException because the input does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the pattern that was supplied
            assertThat(e.getMessage(), Matchers.containsString("\\d+"));
        }
    }
}

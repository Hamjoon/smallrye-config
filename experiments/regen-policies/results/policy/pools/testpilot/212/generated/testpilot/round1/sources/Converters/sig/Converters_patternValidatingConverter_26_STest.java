package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, Pattern)}.
 */
public class Converters_patternValidatingConverter_26_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a simple numeric pattern and a mock delegate converter
        Pattern numericPattern = Pattern.compile("\\d+");
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act – create the validating converter
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, numericPattern);

        // Assert – a matching value is delegated correctly
        Integer value = validatingConverter.convert("123");
        assertEquals(Integer.valueOf(123), value);
        Mockito.verify(delegate).convert("123");

        // Assert – a non‑matching value causes an IllegalArgumentException
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending value and the pattern description
            String expectedMsg = ConfigMessages.msgInvalidPattern("abc", numericPattern).getMessage();
            assertThat(e.getMessage(), Matchers.equalTo(expectedMsg));
        }
    }
}

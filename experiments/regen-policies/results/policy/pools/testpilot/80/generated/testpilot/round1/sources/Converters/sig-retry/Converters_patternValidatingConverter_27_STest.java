package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Converter;               // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        String pattern = "\\d+"; // only digits allowed
        String validInput = "12345";
        String invalidInput = "12a45";
        String delegateResult = "converted";

        Mockito.when(delegate.convert(validInput)).thenReturn(delegateResult);

        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, pattern);

        // Act & Assert – valid value passes through to the delegate
        String result = validatingConverter.convert(validInput);
        assertThat("The delegating converter should be called for a matching value", result, is(delegateResult));
        Mockito.verify(delegate, Mockito.times(1)).convert(validInput);

        // Act & Assert – invalid value causes an IllegalArgumentException with the expected message
        try {
            validatingConverter.convert(invalidInput);
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            String expectedMessage = ConfigMessages.msg.patternInvalid(pattern, invalidInput);
            assertThat("Exception message should be the one from ConfigMessages", e.getMessage(), is(expectedMessage));
        }

        // Ensure the delegate was never invoked for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert(invalidInput);
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_patternValidatingConverter_27_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        // delegate should be called only for valid inputs
        when(delegate.convert("123")).thenReturn("123");

        // The pattern only allows digits
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, "^\\d+$");

        // Act & Assert – valid input
        String result = validatingConverter.convert("123");
        assertEquals("123", result);
        // delegate must have been invoked exactly once for the valid case
        verify(delegate, times(1)).convert("123");

        // Act & Assert – invalid input
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException for input not matching the pattern");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages
            // Note: the generated message method expects the pattern first, then the value
            String expectedMsg = ConfigMessages.msgInvalidPattern("^\\d+$", "abc");
            assertThat(e.getMessage(), Matchers.containsString(expectedMsg));
        }

        // delegate must not be invoked for the invalid case
        verify(delegate, never()).convert("abc");
        // No further interactions
        verifyNoMoreInteractions(delegate);
    }
}

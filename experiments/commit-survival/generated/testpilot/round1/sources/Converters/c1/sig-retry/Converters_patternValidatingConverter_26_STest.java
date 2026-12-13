package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, Pattern)}.
 */
public class Converters_patternValidatingConverter_26_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("converted-123");

        Pattern threeDigits = Pattern.compile("\\d{3}");
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, threeDigits);

        // Act & Assert – valid value passes through and delegates conversion
        String result = validatingConverter.convert("123");
        assertThat(result, is("converted-123"));
        Mockito.verify(delegate).convert("123");

        // Act & Assert – invalid value causes a ConfigException and does NOT delegate
        try {
            validatingConverter.convert("12a");
            fail("Expected ConfigException due to pattern mismatch");
        } catch (ConfigException e) {
            // Verify the exception message comes from ConfigMessages
            String expectedMessage = ConfigMessages.msg.invalidPattern("12a", threeDigits).getMessage();
            assertThat(e.getMessage(), containsString(expectedMessage));
        }

        // Ensure delegate was never called for the invalid input
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

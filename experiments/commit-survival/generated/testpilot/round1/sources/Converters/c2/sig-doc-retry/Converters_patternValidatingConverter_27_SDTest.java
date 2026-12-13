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
public class Converters_patternValidatingConverter_27_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a simple numeric pattern and a mock delegate converter
        String pattern = "^[0-9]{3}$";
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act – obtain the wrapping converter
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, pattern);

        // ---- Successful conversion when the value matches the pattern
        Integer result = validatingConverter.convert("123");
        assertEquals(Integer.valueOf(123), result);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // ---- Failure when the value does NOT match the pattern
        try {
            validatingConverter.convert("12a");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should be produced by ConfigMessages.msg.invalidPatternValue(...)
            String expectedMsg = ConfigMessages.msg.invalidPatternValue("12a", pattern);
            assertThat(e.getMessage(), is(expectedMsg));
        }

        // Verify that the delegate was never invoked for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert("12a");
    }
}

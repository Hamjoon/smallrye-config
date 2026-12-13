package io.smallrye.config;

import io.smallrye.config.spi.Converter;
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
public class Converters_patternValidatingConverter_26_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a simple digit‑only pattern and a mock delegate converter
        Pattern digitPattern = Pattern.compile("\\d+");
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act – obtain the wrapper converter
        Converter<Integer> wrapper = Converters.patternValidatingConverter(delegate, digitPattern);

        // Assert – matching value passes through to the delegate
        int value = wrapper.convert("123");
        assertEquals(123, value);
        Mockito.verify(delegate).convert("123");

        // Assert – non‑matching value causes a ConfigException
        try {
            wrapper.convert("abc");
            fail("Expected a ConfigException because the value does not match the pattern");
        } catch (Exception e) {
            // The wrapper should throw a ConfigException (or a subclass thereof)
            assertTrue("Exception should be a ConfigException",
                    e instanceof io.smallrye.config.ConfigException);
            // The message should contain a hint that the pattern was not satisfied
            assertThat(e.getMessage(), Matchers.containsString("does not match"));
        }
    }
}

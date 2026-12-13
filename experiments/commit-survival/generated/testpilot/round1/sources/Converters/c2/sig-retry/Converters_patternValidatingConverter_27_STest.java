package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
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
        // Arrange – a delegate converter that simply returns the supplied value upper‑cased
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("ONE23");

        // The pattern we want to enforce: one or more digits
        Converter<String> validator = Converters.patternValidatingConverter(delegate, "\\d+");

        // Act & Assert – matching value should be delegated and returned unchanged
        String result = validator.convert("123");
        assertThat(result, is("ONE23"));
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Act & Assert – non‑matching value must cause a ConfigException (wrapped in IllegalArgumentException)
        try {
            validator.convert("abc");
            fail("Expected an exception because the value does not match the pattern");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific; we only require that it is a runtime exception
            // and that its message mentions the invalid pattern.
            assertThat(e, instanceOf(RuntimeException.class));
            assertThat(e.getMessage(), containsString("abc"));
            assertThat(e.getMessage(), containsString("\\d+"));
        }

        // Act & Assert – null input should be passed through without invoking the delegate
        assertNull(validator.convert(null));
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

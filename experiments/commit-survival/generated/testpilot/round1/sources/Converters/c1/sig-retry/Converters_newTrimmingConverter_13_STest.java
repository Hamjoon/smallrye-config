package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_STest {

    @Test
    public void testNewTrimmingConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        // delegate will return a known value when it receives the trimmed string
        Mockito.when(delegate.convert("value")).thenReturn("converted");
        Mockito.when(delegate.convert("")).thenReturn("empty");

        Converter<String> trimming = Converters.newTrimmingConverter(delegate);

        // ----- act & assert ---------------------------------------------------
        // 1. Normal trimming
        String result = trimming.convert("  value  ");
        assertEquals("converted", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("value");

        // 2. Null input should be passed through (no trimming, no delegate call)
        assertNull(trimming.convert(null));
        // delegate should not be invoked for the null case
        Mockito.verifyNoMoreInteractions(delegate);

        // 3. Input that becomes empty after trimming
        String emptyResult = trimming.convert("   ");
        assertEquals("empty", emptyResult);
        Mockito.verify(delegate, Mockito.times(1)).convert("");
    }
}

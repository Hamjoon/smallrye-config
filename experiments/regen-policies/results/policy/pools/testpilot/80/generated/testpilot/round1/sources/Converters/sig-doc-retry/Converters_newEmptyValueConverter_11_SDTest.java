package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // -------------------------------------------------
        // 1. Set up a mock delegate converter
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("foo")).thenReturn("converted");

        String emptyValue = "EMPTY";

        // -------------------------------------------------
        // 2. Create the wrapper converter
        // -------------------------------------------------
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyValue);

        // -------------------------------------------------
        // 3. Non‑empty input should be delegated
        // -------------------------------------------------
        String result = wrapper.convert("foo");
        assertEquals("converted", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");

        // -------------------------------------------------
        // 4. Null input should return the empty value without delegating
        // -------------------------------------------------
        Mockito.reset(delegate);
        assertEquals(emptyValue, wrapper.convert(null));
        Mockito.verifyZeroInteractions(delegate);

        // -------------------------------------------------
        // 5. Empty‑string input should also return the empty value without delegating
        // -------------------------------------------------
        assertEquals(emptyValue, wrapper.convert(""));
        Mockito.verifyZeroInteractions(delegate);

        // -------------------------------------------------
        // 6. Passing a null delegate must throw NPE
        // -------------------------------------------------
        try {
            Converters.newEmptyValueConverter(null, emptyValue);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}

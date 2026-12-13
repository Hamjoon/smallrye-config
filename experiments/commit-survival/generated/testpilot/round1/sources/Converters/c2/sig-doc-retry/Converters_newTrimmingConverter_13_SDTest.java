package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SDTest {

    @Test
    public void testNewTrimmingConverter() {
        // ----- arrange: a mock delegate converter -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // The delegate will return a fixed value when it receives the trimmed input.
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // ----- act: create the trimming converter and invoke it -----
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  value  ");

        // ----- assert: the result is the delegate's result and the delegate received trimmed input -----
        assertEquals("converted", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("value");

        // ----- additional check: null delegate should cause NPE -----
        try {
            Converters.newTrimmingConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // ----- additional check: null input should be passed as null to the delegate -----
        // Reset mock interactions
        Mockito.reset(delegate);
        Mockito.when(delegate.convert(null)).thenReturn(null);
        String nullResult = trimmingConverter.convert(null);
        assertNull(nullResult);
        Mockito.verify(delegate, Mockito.times(1)).convert(null);
    }
}

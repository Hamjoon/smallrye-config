package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SBDTest {

    @Test
    public void testNewTrimmingConverter() {
        // ----- 1. Verify that the delegate receives a trimmed value -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString())).thenReturn("delegateResult");

        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);

        String raw = "   hello world   ";
        String result = trimmingConverter.convert(raw);

        // Capture the argument passed to the delegate
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(delegate).convert(captor.capture());

        assertEquals("The delegate should receive a trimmed string", "hello world", captor.getValue());
        assertEquals("The trimming converter should return the delegate's result", "delegateResult", result);

        // ----- 2. Verify that a null input is passed through unchanged -----
        Mockito.reset(delegate);
        Mockito.when(delegate.convert(Mockito.isNull())).thenReturn("nullResult");

        result = trimmingConverter.convert(null);

        Mockito.verify(delegate).convert(Mockito.isNull());
        assertEquals("nullResult", result);

        // ----- 3. Verify that a null delegate causes NPE -----
        try {
            Converters.newTrimmingConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception – message is optional
        }
    }
}

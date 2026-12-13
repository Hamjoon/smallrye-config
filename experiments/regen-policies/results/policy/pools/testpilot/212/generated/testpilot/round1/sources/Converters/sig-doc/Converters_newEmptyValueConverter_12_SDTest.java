package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_12_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // 1. Verify that a null delegate causes a NullPointerException
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException expected) {
            // optional: check message contains the parameter name
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("delegateConverter"));
        }

        // 2. Create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // 3. Wrap the delegate with the empty‑value handling converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate);

        // 4. Empty inputs (null or empty string) must yield null without delegating
        assertNull("Converter should return null for null input", wrapper.convert(null));
        assertNull("Converter should return null for empty string input", wrapper.convert(""));

        // 5. Non‑empty input must be delegated to the original converter
        assertEquals("converted", wrapper.convert("value"));
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

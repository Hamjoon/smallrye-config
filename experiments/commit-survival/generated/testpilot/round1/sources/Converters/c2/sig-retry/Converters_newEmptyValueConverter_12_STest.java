package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_12_STest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange – a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("hello")).thenReturn("HELLO");

        // Act – create the wrapper converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate);

        // Assert – non‑empty value is delegated correctly
        String nonEmptyResult = wrapper.convert("hello");
        assertEquals("HELLO", nonEmptyResult);
        Mockito.verify(delegate, Mockito.times(1)).convert("hello");

        // Assert – empty string yields null and does NOT delegate
        assertNull(wrapper.convert(""));
        Mockito.verify(delegate, Mockito.never()).convert("");

        // Assert – null input also yields null and does NOT delegate
        assertNull(wrapper.convert(null));
        Mockito.verify(delegate, Mockito.never()).convert(null);
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_STest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange – a delegate converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        Integer emptyValue = -1;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, emptyValue);

        // Act & Assert – null input returns the empty value and does NOT invoke the delegate
        assertEquals("Null input should yield the empty value", emptyValue, converter.convert(null));
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.anyString());

        // Act & Assert – empty string input returns the empty value and does NOT invoke the delegate
        assertEquals("Empty string input should yield the empty value", emptyValue, converter.convert(""));
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.anyString());

        // Act & Assert – non‑empty input is delegated
        Integer result = converter.convert("42");
        assertEquals("Non‑empty input should be delegated", Integer.valueOf(42), result);
        Mockito.verify(delegate, Mockito.times(1)).convert("42");

        // Additional sanity check – toString contains useful information
        String description = converter.toString();
        assertThat(description, allOf(
                containsString("delegate=" + delegate),
                containsString("emptyValue=" + emptyValue)
        ));
    }
}

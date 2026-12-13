package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");
        String emptyValue = "EMPTY";

        // ----- act -----------------------------------------------------------
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);

        // ----- assert empty handling -----------------------------------------
        assertThat(converter.convert(null), is(emptyValue));
        assertThat(converter.convert(""), is(emptyValue));

        // ----- assert delegate handling --------------------------------------
        assertThat(converter.convert("value"), is("converted"));
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

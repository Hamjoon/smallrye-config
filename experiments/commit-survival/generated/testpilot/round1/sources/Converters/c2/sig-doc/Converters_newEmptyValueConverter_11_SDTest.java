package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_11_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- arrange -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        String delegateResult = "converted";
        Mockito.when(delegate.convert("value")).thenReturn(delegateResult);

        String emptyValue = "EMPTY";

        // ----- act -----
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);

        // ----- assert normal delegation -----
        String result = converter.convert("value");
        assertEquals("Delegate should be used for non‑empty input", delegateResult, result);
        Mockito.verify(delegate, Mockito.times(1)).convert("value");

        // ----- assert empty string handling -----
        String emptyResult = converter.convert("");
        assertEquals("Empty string should yield the configured empty value", emptyValue, emptyResult);
        // delegate must not be called for empty input
        Mockito.verifyNoMoreInteractions(delegate);

        // ----- assert null handling -----
        String nullResult = converter.convert(null);
        assertEquals("Null input should also yield the configured empty value", emptyValue, nullResult);

        // ----- assert null delegate throws NPE with correct message -----
        try {
            Converters.newEmptyValueConverter(null, emptyValue);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(),
                    containsString(ConfigMessages.msg.delegateConverterMustNotBeNull().get()));
        }
    }
}

package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_newOptionalLongConverter_9_SBDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- happy path: delegate returns a non‑null Long -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);

        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);
        assertNotNull("The returned converter must not be null", optionalConverter);

        OptionalLong result = optionalConverter.convert("123");
        assertThat("Result should be present when delegate returns a value", result.isPresent(), is(true));
        assertThat("Result value must match the delegate's Long value", result.getAsLong(), is(123L));

        // ----- edge case: delegate returns null -> OptionalLong.empty() -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalLong emptyResult = optionalConverter.convert("null");
        assertThat("Result must be empty when delegate returns null", emptyResult.isPresent(), is(false));

        // ----- null delegate should cause NPE with the correct message -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), is(ConfigMessages.msgConverterIsNull()));
        }
    }
}

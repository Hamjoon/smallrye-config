package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.CoreMatchers.containsString;

public class Converters_newOptionalConverter_7_SDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- happy path: delegate returns a non‑null value -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("input")).thenReturn("value");

        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);
        assertNotNull("The optional converter must not be null", optionalConverter);

        Optional<String> result = optionalConverter.convert("input");
        assertThat("Result should be present when delegate returns a non‑null value",
                result, is(Optional.of("value")));

        // ----- delegate returns null -> Optional.empty() -----
        Mockito.when(delegate.convert("nullInput")).thenReturn(null);
        Optional<String> emptyResult = optionalConverter.convert("nullInput");
        assertThat("Result should be empty when delegate returns null",
                emptyResult, is(Optional.empty()));

        // ----- null delegate should cause NPE with the expected message -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // ConfigMessages provides a standard message for this situation.
            // The exact text may vary between versions; we only assert that a message is present.
            assertThat("Exception message should be non‑null", e.getMessage(), notNullValue());
            // Verify that the message contains a known fragment.
            assertThat(e.getMessage(), containsString("delegateConverter"));
        }
    }
}

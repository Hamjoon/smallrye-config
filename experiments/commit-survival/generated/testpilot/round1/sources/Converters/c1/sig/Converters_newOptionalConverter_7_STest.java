package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_STest {

    @Test
    public void testNewOptionalConverter() {
        // -----------------------------------------------------------------
        // Scenario 1: delegate converts a non‑null value → Optional.of(value)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate1 = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate1.convert("value")).thenReturn("converted");

        Converter<Optional<String>> optionalConverter1 = Converters.newOptionalConverter(delegate1);
        Optional<String> result1 = optionalConverter1.convert("value");

        assertTrue("Result should be present", result1.isPresent());
        assertEquals("converted", result1.get());
        Mockito.verify(delegate1).convert("value");
        Mockito.verifyNoMoreInteractions(delegate1);

        // -----------------------------------------------------------------
        // Scenario 2: null input → Optional.empty() and delegate is NOT called
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate2 = (Converter<String>) Mockito.mock(Converter.class);
        // No stubbing needed – delegate must not be invoked

        Converter<Optional<String>> optionalConverter2 = Converters.newOptionalConverter(delegate2);
        Optional<String> result2 = optionalConverter2.convert(null);

        assertFalse("Result should be empty for null input", result2.isPresent());
        Mockito.verifyZeroInteractions(delegate2);

        // -----------------------------------------------------------------
        // Scenario 3: delegate returns null → Optional.empty()
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate3 = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate3.convert("nullvalue")).thenReturn(null);

        Converter<Optional<String>> optionalConverter3 = Converters.newOptionalConverter(delegate3);
        Optional<String> result3 = optionalConverter3.convert("nullvalue");

        assertFalse("Result should be empty when delegate returns null", result3.isPresent());
        Mockito.verify(delegate3).convert("nullvalue");
        Mockito.verifyNoMoreInteractions(delegate3);
    }
}

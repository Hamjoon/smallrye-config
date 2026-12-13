package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_SBTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- arrange -----
        // Mock a delegate converter that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        // Create the Optional converter using the method under test
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(delegate);

        // ----- act & assert -----
        // 1. Normal conversion – delegate should be invoked and result wrapped in Optional
        Optional<Integer> result = optionalConverter.convert("42");
        assertThat("Converted value should be present", result, is(Optional.of(42)));
        Mockito.verify(delegate, Mockito.times(1)).convert("42");

        // 2. Null input – should yield Optional.empty() and NOT invoke delegate
        Optional<Integer> nullResult = optionalConverter.convert(null);
        assertThat("Null input should produce empty Optional", nullResult, is(Optional.empty()));
        // No additional interaction with delegate for null
        Mockito.verifyNoMoreInteractions(delegate);

        // 3. Empty string input – should also yield Optional.empty() and NOT invoke delegate
        // Reset mock to clear previous verification
        Mockito.reset(delegate);
        Optional<Integer> emptyResult = optionalConverter.convert("");
        assertThat("Empty string input should produce empty Optional", emptyResult, is(Optional.empty()));
        // Delegate must not be called for empty string
        Mockito.verifyZeroInteractions(delegate);
    }
}

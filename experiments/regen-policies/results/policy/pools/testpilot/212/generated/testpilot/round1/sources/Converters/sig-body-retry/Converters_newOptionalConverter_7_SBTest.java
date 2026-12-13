package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link Converters#newOptionalConverter(Converter)}.
 *
 * The test verifies that the optional converter correctly wraps non‑empty
 * values in {@link Optional}, and returns {@link Optional#empty()} for
 * {@code null} or empty string inputs. Mockito is used to ensure the
 * delegate converter is invoked only for the expected cases.
 */
public class Converters_newOptionalConverter_7_SBTest {

    @Test
    public void testNewOptionalConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the Optional converter from Converters
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);

        // Assert: non‑null, non‑empty input is converted and wrapped in Optional
        Optional<String> present = optionalConverter.convert("value");
        assertTrue("Result should be present for non‑empty input", present.isPresent());
        assertEquals("converted", present.get());

        // Assert: null input yields Optional.empty()
        Optional<String> nullResult = optionalConverter.convert(null);
        assertFalse("Result should be empty for null input", nullResult.isPresent());

        // Assert: empty string input yields Optional.empty()
        Optional<String> emptyResult = optionalConverter.convert("");
        assertFalse("Result should be empty for empty string input", emptyResult.isPresent());

        // Verify that the delegate was only invoked for the non‑empty value
        Mockito.verify(delegate).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

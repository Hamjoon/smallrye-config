package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock delegate that simply returns the upper‑cased value
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("VALUE");

        // ----- act -----------------------------------------------------------
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);

        // ----- assert --------------------------------------------------------
        // 1. null input → null (empty handling)
        assertNull("Converter should return null for null input", emptyValueConverter.convert(null));

        // 2. empty string input → null (empty handling)
        assertNull("Converter should return null for empty string input", emptyValueConverter.convert(""));

        // 3. non‑empty input is delegated unchanged
        String result = emptyValueConverter.convert("value");
        assertThat("Non‑empty input must be delegated to the delegate converter",
                result, is("VALUE"));
        // verify that the delegate was called exactly once with the non‑empty value
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        // verify that the delegate was never called with null or empty string
        Mockito.verify(delegate, Mockito.never()).convert(null);
        Mockito.verify(delegate, Mockito.never()).convert("");

        // 4. passing a null delegate must throw NPE
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

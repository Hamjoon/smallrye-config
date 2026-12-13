package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // -------------------------------------------------
        // 1) When the empty value is null the original delegate must be returned unchanged.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegateNull = (Converter<String>) Mockito.mock(Converter.class);
        Converter<String> resultNull = Converters.newEmptyValueConverter(delegateNull, null);
        assertSame("When emptyValue is null the same delegate should be returned", delegateNull, resultNull);

        // -------------------------------------------------
        // 2) When the empty value is non‑null a wrapper converter must be created.
        //    The wrapper should return the empty value for null or empty strings
        //    and delegate to the original converter for any other input.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // Simulate a simple conversion: prepend "converted:" to the input.
        Mockito.when(delegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> "converted:" + invocation.getArgument(0));

        String emptyValue = "EMPTY";
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyValue);

        // The wrapper must be a different instance.
        assertNotSame("A new wrapper converter should be created when emptyValue is non‑null", delegate, wrapper);

        // Empty input (null) → emptyValue
        assertEquals("Wrapper must return the configured empty value for null input",
                     emptyValue, wrapper.convert(null));

        // Empty input (empty string) → emptyValue
        assertEquals("Wrapper must return the configured empty value for empty string input",
                     emptyValue, wrapper.convert(""));

        // Non‑empty input → delegated conversion
        String nonEmpty = "foo";
        assertEquals("Wrapper must delegate conversion for non‑empty input",
                     "converted:foo", wrapper.convert(nonEmpty));

        // Verify that the delegate was invoked exactly once with the non‑empty value.
        Mockito.verify(delegate, Mockito.times(1)).convert(nonEmpty);
        // No other interactions should have happened.
        Mockito.verifyNoMoreInteractions(delegate);
    }
}

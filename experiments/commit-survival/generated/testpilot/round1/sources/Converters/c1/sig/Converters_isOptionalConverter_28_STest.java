package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_STest {

    @Test
    public void testIsOptionalConverter() {
        // -----------------------------------------------------------------
        // 1. A regular (non‑optional) converter must be reported as NOT optional
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> regularConverter = (Converter<String>) Mockito.mock(Converter.class);
        assertFalse("Regular converter should not be considered optional",
                Converters.isOptionalConverter(regularConverter));

        // -----------------------------------------------------------------
        // 2. An Optional converter (produced via Converters.optionalConverter) must be
        //    reported as optional
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Converter<Optional<String>> optionalConverter = Converters.optionalConverter(delegate);

        assertTrue("Optional converter should be recognised as optional",
                Converters.isOptionalConverter(optionalConverter));
    }
}

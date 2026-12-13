package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Optional;

/**
 * Tests for {@link Converters#isOptionalConverter(Converter)}.
 */
public class Converters_isOptionalConverter_28_SBTest {

    @Test
    public void testIsOptionalConverter() {
        // 1. A converter that is an instance of Converters.OptionalConverter
        Converter<String> stringConverter = s -> s; // simple delegate
        Converter<Optional<String>> optionalStringConverter = new Converters.OptionalConverter<>(stringConverter);
        assertTrue("Converter created via OptionalConverter should be recognised as optional",
                Converters.isOptionalConverter(optionalStringConverter));

        // 2. The built‑in optional primitive converters
        assertTrue("OPTIONAL_INT_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue("OPTIONAL_LONG_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue("OPTIONAL_DOUBLE_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // 3. A regular (non‑optional) converter
        Converter<Integer> intConverter = s -> Integer.parseInt(s);
        assertFalse("A normal converter must not be recognised as optional",
                Converters.isOptionalConverter(intConverter));
    }
}

package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_SBTest {

    @Test
    public void testIsOptionalConverter() {
        // A regular (non‑optional) converter
        Converter<String> regular = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };
        assertFalse("Regular converter should not be considered optional",
                Converters.isOptionalConverter(regular));

        // An explicit OptionalConverter implementation
        Converter<String> optional = new Converters.OptionalConverter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };
        assertTrue("Instance of OptionalConverter should be considered optional",
                Converters.isOptionalConverter(optional));

        // The built‑in optional primitive converters
        assertTrue("OPTIONAL_INT_CONVERTER should be considered optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue("OPTIONAL_LONG_CONVERTER should be considered optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue("OPTIONAL_DOUBLE_CONVERTER should be considered optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));
    }
}

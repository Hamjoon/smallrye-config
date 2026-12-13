package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_SBTest {

    @Test
    public void testIsOptionalConverter() {
        // 1. Converters.OptionalConverter instance should be recognised
        Converters.OptionalConverter<String> optionalConverter = new Converters.OptionalConverter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };
        assertTrue("OptionalConverter should be recognised as optional",
                Converters.isOptionalConverter(optionalConverter));

        // 2. Built‑in optional primitive converters should be recognised
        assertTrue("OPTIONAL_INT_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue("OPTIONAL_LONG_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue("OPTIONAL_DOUBLE_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // 3. A regular converter (not optional) must return false
        Converter<String> regularConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value.toUpperCase();
            }
        };
        assertFalse("A regular Converter should NOT be recognised as optional",
                Converters.isOptionalConverter(regularConverter));

        // 4. A converter that equals an optional one but is not the same instance
        //    (e.g., a mock that returns true for equals) should still be recognised
        //    because the implementation checks equality, not identity.
        Converter<Integer> equalToOptionalInt = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }

            @Override
            public boolean equals(Object obj) {
                return Converters.OPTIONAL_INT_CONVERTER.equals(obj);
            }

            @Override
            public int hashCode() {
                return Converters.OPTIONAL_INT_CONVERTER.hashCode();
            }
        };
        assertTrue("Converter equal to OPTIONAL_INT_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(equalToOptionalInt));
    }
}

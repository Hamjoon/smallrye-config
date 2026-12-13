package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;

@ExtendWith(MockitoExtension.class)
class Converters_isOptionalConverter_Test {

    @Test
    void isOptionalConverter_returnsTrue_forCustomOptionalConverter() {
        // Converters.newOptionalConverter returns an instance of the internal OptionalConverter class
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optionalConverter), "Converter created via newOptionalConverter should be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsTrue_forBuiltInOptionalIntConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER), "Built‑in OPTIONAL_INT_CONVERTER should be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsTrue_forBuiltInOptionalLongConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER), "Built‑in OPTIONAL_LONG_CONVERTER should be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsTrue_forBuiltInOptionalDoubleConverter() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER), "Built‑in OPTIONAL_DOUBLE_CONVERTER should be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsFalse_forRegularConverters() {
        // Regular built‑in converters
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER), "STRING_CONVERTER must not be recognised as optional");
        assertFalse(Converters.isOptionalConverter(Converters.BOOLEAN_CONVERTER), "BOOLEAN_CONVERTER must not be recognised as optional");
        // A mock converter that does not implement the OptionalConverter marker interface
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = (Converter<Integer>) (Converter<?>) (c -> null);
        assertFalse(Converters.isOptionalConverter(mockConverter), "A generic mock converter must not be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsTrue_forCustomOptionalIntConverter() {
        // OptionalInt converter created via the public factory
        Converter<OptionalInt> optionalInt = Converters.newOptionalIntConverter(Converters.INTEGER_CONVERTER);
        assertTrue(Converters.isOptionalConverter(optionalInt), "Custom OptionalInt converter should be recognised as optional");
    }

    @Test
    void isOptionalConverter_returnsTrue_whenEqualsMatchesOptionalLongConstant() {
        // A custom converter whose equals() returns true when compared with OPTIONAL_LONG_CONVERTER
        Converter<String> custom = new Converter<String>() {

            @Override
            public String convert(String value) {
                return value;
            }

            @Override
            public boolean equals(Object obj) {
                // Simulate a match against the constant
                return obj == Converters.OPTIONAL_LONG_CONVERTER;
            }
        };
        assertTrue(Converters.isOptionalConverter(custom), "Custom converter whose equals returns true for OPTIONAL_LONG_CONVERTER must be treated as optional");
    }

    @Test
    void isOptionalConverter_returnsFalse_whenEqualsAlwaysFalse() {
        // Converter that overrides equals() to always return false
        Converter<String> alwaysFalse = new Converter<String>() {

            @Override
            public String convert(String value) {
                return value;
            }

            @Override
            public boolean equals(Object obj) {
                return false;
            }
        };
        assertFalse(Converters.isOptionalConverter(alwaysFalse), "Converter with equals() always returning false must not be recognised as optional");
    }

    @Test
    void isOptionalConverter_throws_NullPointerException_whenConverterIsNull() {
        assertThrows(NullPointerException.class, () -> Converters.isOptionalConverter(null), "Passing null should result in NullPointerException");
    }

    @Test
    void isOptionalConverter_propagates_IllegalArgumentException_fromEquals() {
        Converter<String> badEquals = new Converter<String>() {

            @Override
            public String convert(String value) {
                return value;
            }

            @Override
            public boolean equals(Object obj) {
                throw new IllegalArgumentException("equals failure");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converters.isOptionalConverter(badEquals), "Exception thrown from equals() must be propagated");
        assertEquals("equals failure", ex.getMessage());
    }

    @Test
    void isOptionalConverter_propagates_IllegalStateException_fromEquals() {
        Converter<String> illegalState = new Converter<String>() {

            @Override
            public String convert(String value) {
                return value;
            }

            @Override
            public boolean equals(Object obj) {
                throw new IllegalStateException("unexpected state");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Converters.isOptionalConverter(illegalState), "Exception thrown from equals() must be propagated");
        assertEquals("unexpected state", ex.getMessage());
    }
}

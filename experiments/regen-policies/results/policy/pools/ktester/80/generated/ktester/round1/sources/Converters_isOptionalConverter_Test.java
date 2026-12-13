package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import io.smallrye.config.common.AbstractConverter;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converters_isOptionalConverter_Test {

    static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> optionalConverterProvider() {
        // String via factory
        Converter<Optional<String>> optStr = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        // Integer via factory
        Converter<Optional<Integer>> optInt = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
        // Custom converter wrapped with factory
        Converter<Optional<String>> optCustom = Converters.newOptionalConverter(new AbstractConverter<String>() {

            @Override
            public String convert(String v) {
                return v.toUpperCase();
            }
        });
        // Direct use of the public OptionalConverter constructor
        Converter<Optional<String>> directImpl = new Converters.OptionalConverter<>(Converters.STRING_CONVERTER);
        return Stream.of(Arguments.of("Factory created Optional<String> converter should be recognised", optStr), Arguments.of("Factory created Optional<Integer> converter should be recognised", optInt), Arguments.of("Factory wrapping a custom converter should be recognised", optCustom), Arguments.of("Direct OptionalConverter instance should be recognised", directImpl));
    }

    static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> nonOptionalConverterProvider() {
        // Built‑in converters
        Converter<String> stringConv = Converters.STRING_CONVERTER;
        Converter<Boolean> boolConv = Converters.BOOLEAN_CONVERTER;
        Converter<Integer> intConv = Converters.INTEGER_CONVERTER;
        // Custom AbstractConverter
        Converter<Integer> customInt = new AbstractConverter<Integer>() {

            @Override
            public Integer convert(String v) {
                return Integer.valueOf(v);
            }
        };
        return Stream.of(Arguments.of("Built‑in STRING_CONVERTER must not be recognised as optional", stringConv), Arguments.of("Built‑in BOOLEAN_CONVERTER must not be recognised as optional", boolConv), Arguments.of("Built‑in INTEGER_CONVERTER must not be recognised as optional", intConv), Arguments.of("Custom AbstractConverter<Integer> must not be recognised as optional", customInt));
    }

    @Test
    void optionalConverterReturnedByFactoryIsRecognised() {
        Converter<String> stringConv = Converters.getImplicitConverter(String.class);
        Converter<Optional<String>> optionalConv = Converters.newOptionalConverter(stringConv);
        assertTrue(Converters.isOptionalConverter(optionalConv), "Converter created via newOptionalConverter should be recognised as optional");
    }

    @Test
    void optionalIntConverterIsRecognised() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER), "OPTIONAL_INT_CONVERTER should be recognised as optional");
    }

    @Test
    void optionalLongConverterIsRecognised() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER), "OPTIONAL_LONG_CONVERTER should be recognised as optional");
    }

    @Test
    void optionalDoubleConverterIsRecognised() {
        assertTrue(Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER), "OPTIONAL_DOUBLE_CONVERTER should be recognised as optional");
    }

    @Test
    void nonOptionalConvertersAreNotRecognised() {
        assertFalse(Converters.isOptionalConverter(Converters.STRING_CONVERTER), "STRING_CONVERTER must not be recognised as optional");
        assertFalse(Converters.isOptionalConverter(Converters.BOOLEAN_CONVERTER), "BOOLEAN_CONVERTER must not be recognised as optional");
        assertFalse(Converters.isOptionalConverter(Converters.INTEGER_CONVERTER), "INTEGER_CONVERTER must not be recognised as optional");
    }

    @Test
    void customNonOptionalConverterIsNotRecognised() {
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) (value -> value);
        assertFalse(Converters.isOptionalConverter(mockConverter), "A custom non‑optional converter must not be recognised as optional");
    }

    @Test
    void nullConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.isOptionalConverter(null));
    }

    /**
     * Group: Detect OptionalConverter instance (String, Integer, custom)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("optionalConverterProvider")
    @DisplayName("Detect OptionalConverter instances")
    void detectOptionalConverterInstances(String description, Converter<?> converter) {
        assertTrue(Converters.isOptionalConverter(converter), description);
    }

    @Test
    @DisplayName("Non‑optional delegating converter that mimics OPTIONAL_INT_CONVERTER")
    void nonOptionalDelegatingMimicOptionalInt() {
        // A simple delegating converter that forwards to INTEGER_CONVERTER
        // but overrides equals to return true only when compared with OPTIONAL_INT_CONVERTER.
        Converter<Integer> delegating = new AbstractConverter<Integer>() {

            @Override
            public Integer convert(String v) {
                return Converters.INTEGER_CONVERTER.convert(v);
            }

            @Override
            public boolean equals(Object o) {
                return o == Converters.OPTIONAL_INT_CONVERTER;
            }

            @Override
            public int hashCode() {
                return System.identityHashCode(this);
            }
        };
        assertTrue(Converters.isOptionalConverter(delegating), "Delegating converter that returns true for equals(OPTIONAL_INT_CONVERTER) is recognised as optional");
    }

    @Test
    @DisplayName("Equality trick with OPTIONAL_LONG_CONVERTER")
    void equalityTrickWithOptionalLong() {
        Converter<Long> trick = new AbstractConverter<Long>() {

            @Override
            public Long convert(String v) {
                return Long.valueOf(v);
            }

            @Override
            public boolean equals(Object o) {
                return o == Converters.OPTIONAL_LONG_CONVERTER;
            }

            @Override
            public int hashCode() {
                return System.identityHashCode(this);
            }
        };
        assertTrue(Converters.isOptionalConverter(trick), "Converter that equals OPTIONAL_LONG_CONVERTER should be recognised as optional");
    }

//     @Test
//     @DisplayName("OptionalConverter implementation with equals returning false")
//     void optionalConverterWithBadEqualsIsStillRecognised() {
//         // Even if equals returns false, instanceof should cause a positive result.
//         Converters.OptionalConverter<String> conv = new Converters.OptionalConverter<String>() {
// 
//             @Override
//             public Optional<String> convert(String v) {
//                 return Optional.of(v);
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return false;
//             }
//         };
//         assertTrue(Converters.isOptionalConverter(conv), "Instanceof OptionalConverter must win over a false equals implementation");
//     }

    @Test
    @DisplayName("Converter whose equals throws IllegalArgumentException")
    void equalsMethodThrowsExceptionPropagated() {
        Converter<String> badEquals = new AbstractConverter<String>() {

            @Override
            public String convert(String v) {
                return v;
            }

            @Override
            public boolean equals(Object o) {
                throw new IllegalArgumentException("equals failure");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converters.isOptionalConverter(badEquals), "Exception from equals should be propagated");
        assertEquals("equals failure", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonOptionalConverterProvider")
    @DisplayName("Detect non‑OptionalConverter instances")
    void detectNonOptionalConverterInstances(String description, Converter<?> converter) {
        assertFalse(Converters.isOptionalConverter(converter), description);
    }

    @Test
    @DisplayName("OptionalConverter instance (default equals) is recognised")
    void optionalConverterDefaultEqualsIsRecognised() {
        // Using the public constructor; default Object.equals is used.
        Converters.OptionalConverter<String> conv = new Converters.OptionalConverter<>(Converters.STRING_CONVERTER);
        assertTrue(Converters.isOptionalConverter(conv), "Instance of OptionalConverter must be recognised even with default equals");
    }
}
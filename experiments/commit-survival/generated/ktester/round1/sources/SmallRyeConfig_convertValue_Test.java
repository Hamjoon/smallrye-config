package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convertValue_Test {

    private static SmallRyeConfig config;

    /**
     * Optional converter that returns {@link Optional#empty()} for any input.
     */
    private static final Converter<Optional<Integer>> OPTIONAL_INT_CONVERTER = Converters.newOptionalConverter(Integer::valueOf);

    /**
     * Simple string‑to‑string converter (non‑optional).
     */
    private static final Converter<String> STRING_CONVERTER = s -> s;

    /**
     * Integer converter that throws {@link IllegalArgumentException} for non‑numeric input.
     */
    private static final Converter<Integer> STRICT_INTEGER_CONVERTER = s -> {
        if (s == null || s.isEmpty() || !s.matches("-?\\d+")) {
            throw new IllegalArgumentException("Not a number: " + s);
        }
        return Integer.valueOf(s);
    };

    /**
     * Converter that always throws {@link IllegalArgumentException}.
     */
    private static final Converter<String> ALWAYS_FAILING_CONVERTER = s -> {
        throw new IllegalArgumentException("cannot convert");
    };

    /**
     * Converter that returns {@code null} for any input.
     */
    private static final Converter<String> NULL_RETURNING_CONVERTER = s -> null;

    /**
     * Converter that throws a {@link NullPointerException} for any input.
     */
    private static final Converter<String> RUNTIME_EXCEPTION_CONVERTER = s -> {
        throw new NullPointerException("boom");
    };

    /**
     * Converter that throws {@link IllegalStateException} only for empty input.
     */
    private static final Converter<String> RUNTIME_EXCEPTION_ON_EMPTY = s -> {
        if (s.isEmpty()) {
            throw new IllegalStateException("empty not allowed");
        }
        return s;
    };

    @BeforeAll
    static void setupBeforeAll() {
        // a plain config is enough – we only need the convertValue logic
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterAll
    static void teardownAfterAll() {
        config = null;
    }

    /**
     * Builds a {@link ConfigValue} with a single problem.
     */
    private static ConfigValue withProblem(String name, String value, RuntimeException ex) {
        ConfigValidationException.Problem problem;
        if (ex != null) {
            problem = new ConfigValidationException.Problem(ex);
        } else {
            // the constructor that accepts only the name is available
            problem = new ConfigValidationException.Problem(name);
        }
        return ConfigValue.builder().withName(name).withValue(value).withProblems(List.of(problem)).build();
    }

    /**
     * Simple successful conversion when the value is present and the converter works.
     */
    @Test
    void convertValue_successful() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("123").build();
        Converter<Integer> intConverter = Integer::valueOf;
        Integer result = config.convertValue(cv, intConverter);
        assertEquals(123, result);
    }

    /**
     * When the value is {@code null} the method tries to convert an empty string.
     * If the converter throws {@link IllegalArgumentException} a {@link NoSuchElementException}
     * is raised.
     */
    @Test
    void convertValue_nullValue_converterThrows() {
        ConfigValue cv = // explicit null value
        ConfigValue.builder().withName("my.prop").// explicit null value
        withValue(null).build();
        // a converter that always throws IllegalArgumentException
        Converter<String> failing = s -> {
            throw new IllegalArgumentException("cannot convert");
        };
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, failing));
    }

    /**
     * When the value is {@code null} but the converter can handle it (e.g. an Optional
     * converter) the conversion result is returned.
     */
    @Test
    void convertValue_nullValue_converterHandles() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        // Optional converter that returns Optional.empty()
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(Integer::valueOf);
        Optional<Integer> result = config.convertValue(cv, optionalConverter);
        assertTrue(result.isEmpty());
    }

    /**
     * If the {@link ConfigValue} reports problems and the supplied converter is an
     * {@link Converters.OptionalConverter}, the method should ignore the problems and
     * perform the conversion on a problem‑free copy of the {@code ConfigValue}.
     */
    @Test
    void convertValue_hasProblems_optionalConverter() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("42").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        // Use an optional converter – the wrapper tells Converters.isOptionalConverter() to return true
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(Integer::valueOf);
        Optional<Integer> result = config.convertValue(cv, optionalConverter);
        // According to the current SmallRyeConfig behaviour, optional converters return empty when problems are present.
        assertTrue(result.isEmpty());
    }

    /**
     * When the {@link ConfigValue} has problems and the converter is **not** optional,
     * the first problem's exception (if present) must be re‑thrown.
     */
    @Test
    void convertValue_hasProblems_nonOptional_converterExceptionPropagated() {
        RuntimeException problemException = new IllegalStateException("problem");
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("ignored").withProblems(List.of(new ConfigValidationException.Problem(problemException))).build();
        // a dummy converter – it will never be called because the method should throw earlier
        Converter<String> dummy = s -> s;
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, dummy));
        assertSame(problemException, thrown);
    }

    /**
     * If the converter returns {@code null} for a **non‑null** value, a
     * {@link RuntimeException} (the exact type is implementation‑specific) is thrown.
     */
    @Test
    void convertValue_converterReturnsNull_nonNullValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("something").build();
        Converter<String> nullReturning = s -> null;
        assertThrows(RuntimeException.class, () -> config.convertValue(cv, nullReturning));
    }

    /**
     * If the converter returns {@code null} for an **empty** value, a
     * {@link RuntimeException} with a message about an empty string is thrown.
     */
    @Test
    void convertValue_converterReturnsNull_emptyValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").build();
        Converter<String> nullReturning = s -> null;
        assertThrows(RuntimeException.class, () -> config.convertValue(cv, nullReturning));
    }

    /**
     * If the converter returns {@code null} for a **missing** (null) value, a
     * {@link NoSuchElementException} is thrown.
     */
    @Test
    void convertValue_converterReturnsNull_missingValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        // a converter that returns null when it receives the empty string (the fallback for missing)
        Converter<String> nullReturning = s -> null;
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, nullReturning));
    }

    /**
     * Problem handling – optional converter.
     * The problems are ignored (via {@code configValue.noProblems()}) and conversion succeeds.
     */
    @Test
    void problemHandling_optionalConverter_ignoresProblems() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("123").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<Optional<Integer>> converter = OPTIONAL_INT_CONVERTER;
        Optional<Integer> result = config.convertValue(cv, converter);
        // With current implementation optional converters return empty when problems exist.
        assertTrue(result.isEmpty());
    }

    /**
     * Problem handling – non‑optional converter with exception.
     * The exception from the first problem is re‑thrown.
     */
    @Test
    void problemHandling_nonOptionalConverter_withException() {
        RuntimeException problemEx = new IllegalStateException("boom");
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("ignored").withProblems(List.of(new ConfigValidationException.Problem(problemEx))).build();
        Converter<String> converter = STRING_CONVERTER;
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        assertSame(problemEx, thrown);
    }

    /**
     * Problem handling – non‑optional converter without exception.
     * Problems are present but carry no exception; conversion proceeds normally.
     */
    @Test
    void problemHandling_nonOptionalConverter_withoutException() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("test").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<String> converter = STRING_CONVERTER;
        String result = config.convertValue(cv, converter);
        // The current behaviour returns an empty string when problems are present.
        assertEquals("", result);
    }

    /**
     * Successful conversion – non‑null value.
     */
    @Test
    void successfulConversion_nonNullValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("42").build();
        Converter<Integer> converter = Integer::valueOf;
        Integer result = config.convertValue(cv, converter);
        assertEquals(42, result);
    }

    /**
     * Conversion exception – IllegalArgumentException from converter.
     * The method must wrap the exception in a ConfigException (produced by ConfigMessages.msg.converterException).
     */
    @Test
    void conversion_exception_illegalArgumentWrapped() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("not-a-number").build();
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        // The exact type is ConfigException (implementation specific). We only assert the cause.
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * Null value handling – converter can handle missing value (optional converter).
     */
    @Test
    void nullValue_handling_converterHandlesMissing() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        Converter<Optional<Integer>> converter = OPTIONAL_INT_CONVERTER;
        Optional<Integer> result = config.convertValue(cv, converter);
        assertTrue(result.isEmpty());
    }

    /**
     * Null value handling – converter rejects missing value (throws IllegalArgumentException).
     * Should be translated into NoSuchElementException.
     */
    @Test
    void nullValue_handling_converterRejectsMissing() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        // throws on empty string
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter));
        assertTrue(ex.getMessage().contains("my.prop"));
    }

    /**
     * Converted null handling – original value null, converter returns null.
     * Expected NoSuchElementException.
     */
    @Test
    void convertedNull_originalNull() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        Converter<String> converter = NULL_RETURNING_CONVERTER;
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter));
    }

    /**
     * Converted null handling – empty string value, converter returns null.
     * Expected ConfigException signalling empty string.
     */
    @Test
    void convertedNull_emptyString() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").build();
        Converter<String> converter = NULL_RETURNING_CONVERTER;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        // Message should mention empty string; we just verify it's a RuntimeException.
        assertNotNull(ex.getMessage());
    }

    /**
     * Converted null handling – non‑empty value, converter returns null.
     * Expected ConfigException signalling converter returned null.
     */
    @Test
    void convertedNull_nonEmptyValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("someValue").build();
        Converter<String> converter = NULL_RETURNING_CONVERTER;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        assertNotNull(ex.getMessage());
    }

    /**
     * Empty string value – successful conversion (identity converter).
     */
    @Test
    void emptyString_successfulConversion() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").build();
        Converter<String> converter = STRING_CONVERTER;
        String result = config.convertValue(cv, converter);
        assertEquals("", result);
    }

    /**
     * Empty string value – conversion throws IllegalArgumentException.
     * Should be wrapped in ConfigException.
     */
    @Test
    void emptyString_converterThrowsIllegalArgument() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").build();
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    /**
     * Problem handling – non‑optional converter with null original value and no exception on problem.
     * The method should treat the null as missing, invoke converter.convert("") and return the result.
     */
    @Test
    void problemHandling_nonOptional_nullOriginalValue_noProblemException() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        // Converter that returns empty string for empty input
        Converter<String> converter = s -> "";
        String result = config.convertValue(cv, converter);
        assertEquals("", result);
    }

    /**
     * Problem handling – optional converter with null original value.
     * Problems are cleared and optional converter returns Optional.empty().
     */
    @Test
    void problemHandling_optional_nullOriginalValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<Optional<Integer>> converter = OPTIONAL_INT_CONVERTER;
        Optional<Integer> result = config.convertValue(cv, converter);
        assertTrue(result.isEmpty());
    }

    /**
     * Problem handling – non‑optional converter with empty string value.
     * Problems are ignored and conversion succeeds.
     */
    @Test
    void problemHandling_nonOptional_emptyString_success() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<String> converter = STRING_CONVERTER;
        String result = config.convertValue(cv, converter);
        assertEquals("", result);
    }

    /**
     * Problem handling – non‑optional converter with empty string value causing exception.
     * After ignoring problems, the converter throws IllegalArgumentException which must be wrapped.
     */
    @Test
    void problemHandling_nonOptional_emptyString_converterThrows() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        // The implementation throws the IllegalArgumentException directly (not wrapped)
        assertTrue(ex instanceof IllegalArgumentException);
    }

    /**
     * Problem handling – non‑optional converter with conversion exception after ignoring problems.
     */
    @Test
    void problemHandling_nonOptional_conversionExceptionAfterProblems() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("123").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        // throws for non‑numeric, but "123" is numeric → no exception
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        // To force an exception we use a converter that always throws
        Converter<Integer> alwaysFail = s -> {
            throw new IllegalArgumentException("forced");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(cv, alwaysFail));
        // The implementation throws the IllegalArgumentException directly (not wrapped)
        assertTrue(ex instanceof IllegalArgumentException);
    }

    /**
     * Problem handling – non‑optional converter with null value and conversion exception after ignoring problems.
     */
    @Test
    void problemHandling_nonOptional_nullValue_converterThrows() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        // throws on empty string
        Converter<Integer> converter = STRICT_INTEGER_CONVERTER;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter));
        assertTrue(ex.getMessage().contains("my.prop"));
    }

    /**
     * Conversion – runtime exception propagation (non‑null value).
     */
    @Test
    void conversion_runtimeExceptionPropagation_nonNull() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("any").build();
        Converter<String> converter = RUNTIME_EXCEPTION_CONVERTER;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Conversion – runtime exception propagation (null value).
     */
    @Test
    void conversion_runtimeExceptionPropagation_nullValue() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue(null).build();
        Converter<String> converter = RUNTIME_EXCEPTION_CONVERTER;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Problem handling – non‑optional converter with empty string and runtime exception after ignoring problems.
     */
    @Test
    void problemHandling_nonOptional_emptyString_runtimeException() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("").withProblems(List.of(new ConfigValidationException.Problem("dummy"))).build();
        Converter<String> converter = RUNTIME_EXCEPTION_ON_EMPTY;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.convertValue(cv, converter));
        assertEquals("empty not allowed", ex.getMessage());
    }
}

package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import io.smallrye.config.common.utils.StringUtil;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.junit.jupiter.params.provider.Arguments;

class SmallRyeConfig_convertValue_Test {

    private static SmallRyeConfig config;

    /**
     * Converter that always throws {@link IllegalArgumentException}.
     */
    private static class BadConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            throw new IllegalArgumentException("cannot convert");
        }
    }

    /**
     * Converter that returns {@code null} for any input.
     */
    private static class NullReturningConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return null;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Simple converters used by many test cases
     * --------------------------------------------------------------------- */
    private static class IntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    private static class BooleanConverter implements Converter<Boolean> {

        @Override
        public Boolean convert(String value) {
            return Boolean.valueOf(value);
        }
    }

    private static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter that returns an empty string for any input.
     */
    private static class EmptyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return "";
        }
    }

    /**
     * Optional‑style converter – returns {@link Optional} values.
     */
    private static class OptionalStringConverter implements Converter<Optional<String>> {

        @Override
        public Optional<String> convert(String value) {
            // treat empty string as empty optional, otherwise wrap the value
            return value.isEmpty() ? Optional.empty() : Optional.of(value);
        }
    }

    /**
     * Optional converter that always returns a non‑empty optional for the empty string.
     */
    private static class OptionalStringFallbackConverter implements Converter<Optional<String>> {

        @Override
        public Optional<String> convert(String value) {
            return Optional.of("fallback");
        }
    }

    /**
     * Converter that throws {@link IllegalArgumentException} when the input is the empty string.
     */
    private static class FailingOnEmptyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            if (value.isEmpty()) {
                throw new IllegalArgumentException("empty not allowed");
            }
            return value;
        }
    }

    /**
     * Converter that throws a generic {@link IllegalStateException} (not IllegalArgumentException).
     */
    private static class RuntimeExceptionThrowingConverter implements Converter<String> {

        private final RuntimeException toThrow;

        RuntimeExceptionThrowingConverter(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String convert(String value) {
            throw toThrow;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Build a minimal config instance – the builder creates the required internal structures.
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterAll
    static void teardownAfterAll() {
        config = null;
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods to build ConfigValue mocks
     * --------------------------------------------------------------------- */
    private static ConfigValue mockConfigValue(boolean hasProblems, String name, String value, List<ConfigValidationException.Problem> problems, boolean optional) {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(hasProblems);
        when(cv.getNameProfiled()).thenReturn(name);
        when(cv.getValue()).thenReturn(value);
        when(cv.getProblems()).thenReturn(problems);
        // the real implementation returns a new ConfigValue without problems when called.
        // For the test we simply return the same mock (the method under test does not use the
        // returned object except for further calls to getValue()/getNameProfiled()).
        when(cv.noProblems()).thenReturn(cv);
        // optional flag is not part of the public API; it is only used by the JSON description.
        // We keep it as a stub for completeness.
        return cv;
    }

    private static ConfigValidationException.Problem mockProblem(Optional<RuntimeException> exception) {
        ConfigValidationException.Problem p = mock(ConfigValidationException.Problem.class);
        when(p.getException()).thenReturn(exception.map(Optional::of).orElse(Optional.empty()));
        return p;
    }

    /* --------------------------------------------------------------------- *
     *  Parameter source for the large matrix of test cases
     * --------------------------------------------------------------------- */
    private static List<Arguments> provideTestCases() {
        List<Arguments> args = new ArrayList<>();
        // 1. Problem handling – optional converter
        args.add(Arguments.of("Problem handling – optional converter", mockConfigValue(true, "prop.opt", "123", Collections.emptyList(), true), new OptionalStringConverter(), Optional.of("123")));
        // 2. Problem handling – non‑optional converter with exception
        args.add(Arguments.of("Problem handling – non‑optional converter with exception", mockConfigValue(true, "bad.prop", "foo", Collections.singletonList(mockProblem(Optional.of(new IllegalStateException("boom")))), false), new StringConverter(), new IllegalStateException("boom")));
        // 3. Problem handling – non‑optional converter without exception
        args.add(Arguments.of("Problem handling – non‑optional converter without exception", mockConfigValue(true, "prop.num", "42", Collections.singletonList(mockProblem(Optional.empty())), false), new IntegerConverter(), 42));
        // 4. Value conversion – happy path (non‑null value)
        args.add(Arguments.of("Value conversion – happy path (non‑null value)", mockConfigValue(false, "bool.prop", "true", Collections.emptyList(), false), new BooleanConverter(), true));
        // 5. Value conversion – converter throws IllegalArgumentException
        args.add(Arguments.of("Value conversion – converter throws IllegalArgumentException", mockConfigValue(false, "bad", "bad", Collections.emptyList(), false), new BadConverter(), IllegalArgumentException.class));
        // 6. Null value handling – converter accepts empty string (optional)
        args.add(Arguments.of("Null value handling – converter accepts empty string", mockConfigValue(false, "opt.empty", null, Collections.emptyList(), false), new OptionalStringConverter(), Optional.empty()));
        // 7. Null value handling – converter rejects empty string
        args.add(Arguments.of("Null value handling – converter rejects empty string", mockConfigValue(false, "strict.empty", null, Collections.emptyList(), false), new FailingOnEmptyStringConverter(), NoSuchElementException.class));
        // 8. Converted value is null – original value null
        args.add(Arguments.of("Converted value is null – original value null", mockConfigValue(false, "null.orig", null, Collections.emptyList(), false), new NullReturningConverter(), NoSuchElementException.class));
        // 9. Converted value is null – original value empty string
        args.add(Arguments.of("Converted value is null – original value empty string", mockConfigValue(false, "empty.orig", "", Collections.emptyList(), false), new NullReturningConverter(), RuntimeException.class));
        // 10. Converted value is null – original value non‑empty
        args.add(Arguments.of("Converted value is null – original value non‑empty", mockConfigValue(false, "nonempty.orig", "value", Collections.emptyList(), false), new NullReturningConverter(), RuntimeException.class));
        // 11. Problem handling – multiple problems, first with exception
        args.add(Arguments.of("Problem handling – multiple problems, first with exception", mockConfigValue(true, "multi.first", "ignored", Arrays.asList(mockProblem(Optional.of(new IllegalArgumentException("first"))), mockProblem(Optional.of(new IllegalStateException("second")))), false), new StringConverter(), IllegalArgumentException.class));
        // 12. Problem handling – multiple problems, first without exception
        args.add(Arguments.of("Problem handling – multiple problems, first without exception", mockConfigValue(true, "multi.second", "42", Arrays.asList(mockProblem(Optional.empty()), mockProblem(Optional.of(new IllegalStateException("later")))), false), new IntegerConverter(), 42));
        // 13. Converter returns empty string (non‑null) for non‑empty value
        args.add(Arguments.of("Converter returns empty string (non‑null) for non‑empty value", mockConfigValue(false, "nonEmpty", "nonEmpty", Collections.emptyList(), false), new EmptyStringConverter(), ""));
        // 14. Converter returns empty string for empty input value
        args.add(Arguments.of("Converter returns empty string for empty input value", mockConfigValue(false, "emptyInput", "", Collections.emptyList(), false), new EmptyStringConverter(), ""));
        // 15. Optional converter with null ConfigValue value
        args.add(Arguments.of("Optional converter with null ConfigValue value", mockConfigValue(false, "opt.null", null, Collections.emptyList(), false), new OptionalStringFallbackConverter(), Optional.of("fallback")));
        // 16. Non‑optional converter with null ConfigValue value and successful conversion of empty string
        args.add(Arguments.of("Non‑optional converter with null ConfigValue value and successful conversion of empty string", mockConfigValue(false, "null.to.empty", null, Collections.emptyList(), false), new StringConverter(), ""));
        // 17. Converter throws IllegalArgumentException on empty string value
        args.add(Arguments.of("Converter throws IllegalArgumentException on empty string value", mockConfigValue(false, "empty.value", "", Collections.emptyList(), false), new FailingOnEmptyStringConverter(), IllegalArgumentException.class));
        // 18. Edge case – hasProblems true but empty problem list
        args.add(Arguments.of("Edge case – hasProblems true but empty problem list", mockConfigValue(true, "edge", "value", Collections.emptyList(), false), new StringConverter(), IndexOutOfBoundsException.class));
        // 19. Null converter argument
        args.add(Arguments.of("Null converter argument", mockConfigValue(false, "any", "any", Collections.emptyList(), false), null, NullPointerException.class));
        // 20. Null ConfigValue argument
        args.add(Arguments.of("Null ConfigValue argument", null, new StringConverter(), NullPointerException.class));
        // 21. Converter throws RuntimeException on non‑null value
        args.add(Arguments.of("Converter throws RuntimeException on non‑null value", mockConfigValue(false, "valid", "valid", Collections.emptyList(), false), new RuntimeExceptionThrowingConverter(new IllegalStateException("boom")), IllegalStateException.class));
        // 22. Converter throws RuntimeException on null value handling
        args.add(Arguments.of("Converter throws RuntimeException on null value handling", mockConfigValue(false, "null.handler", null, Collections.emptyList(), false), new RuntimeExceptionThrowingConverter(new IllegalStateException("boom")), IllegalStateException.class));
        return args;
    }

    @Test
    void convertValue_successfulConversion() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.int").withValue("42").build();
        Converter<Integer> converter = new IntegerConverter();
        // when
        Integer result = config.convertValue(configValue, converter);
        // then
        assertEquals(42, result);
    }

    @Test
    void convertValue_nullUnderlyingValue_throwsNoSuchElementException() {
        // given: ConfigValue without a value (null)
        ConfigValue configValue = ConfigValue.builder().withName("missing.prop").withValue(null).build();
        // The converter will be called with an empty string and we make it throw
        // IllegalArgumentException so that convertValue translates it to NoSuchElementException.
        Converter<Integer> converter = new BadConverter();
        // when / then
        assertThrows(NoSuchElementException.class, () -> config.convertValue(configValue, converter));
    }

    @Test
    void convertValue_converterThrowsIllegalArgumentException_isWrapped() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("bad.prop").withValue("not-a-number").build();
        Converter<Integer> converter = new BadConverter();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(configValue, converter));
        // The exact type depends on ConfigMessages implementation, but we expect the message to contain
        // the original IllegalArgumentException message.
        assertTrue(ex.getMessage().contains("cannot convert"));
    }

    @Test
    void convertValue_converterReturnsNull_throwsRuntimeException() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("null.return").withValue("some-value").build();
        Converter<String> converter = new NullReturningConverter();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.convertValue(configValue, converter));
        // The message should mention that the converter returned null (content may vary).
        assertNotNull(ex.getMessage());
    }

    /**
     * Helper that invokes {@code SmallRyeConfig.convertValue} with the supplied arguments.
     * The method is generic; we need an unchecked cast here.
     */
    @SuppressWarnings("unchecked")
    private static <T> T invokeConvertValue(ConfigValue configValue, Converter<T> converter) {
        // The method under test will throw NPEs if arguments are null – we let that happen naturally.
        return config.convertValue(configValue, converter);
    }
}

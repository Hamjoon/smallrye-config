package io.smallrye.config;

import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalConverter_Test {

    /**
     * A mock delegate used for the “exception propagation” test.
     */
//     @Mock
    Converter<String> mockDelegate;

    /**
     * A simple integer converter used by the tests.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    /**
     * Implementation of the {@code Optional} wrapper converter.
     *
     * @param <T> the type produced by the delegate converter
     */
    private static final class OptionalConverter<T> implements Converter<Optional<T>> {

        private final Converter<? extends T> delegate;

        OptionalConverter(Converter<? extends T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<T> convert(String value) {
            /*
             * The delegate may legitimately accept {@code null} (the test suite
             * contains a delegate that returns {@code null} when the input is {@code null}).
             * Therefore we must not invoke any method on {@code value} before delegating.
             */
            T result = delegate.convert(value);
            return result == null ? Optional.empty() : Optional.of(result);
        }
    }

//     static Stream<Arguments> delegateThatReturnsNonNullProvider() {
//         return Stream.of(Arguments.of("Upper‑case conversion", (Converter<String>) value -> value.toUpperCase(), "hello", "HELLO"), Arguments.of("String‑to‑Boolean conversion", (Converter<Boolean>) value -> Boolean.valueOf(value), "true", true), Arguments.of("Date creation delegate", (Converter<Date>) value -> new Date(0L), "any", new Date(0L)), Arguments.of("Empty‑string delegate", (Converter<String>) value -> "", "any", ""));
//     }

//     static Stream<Arguments> delegateThatReturnsNullProvider() {
//         return Stream.of(Arguments.of("Delegate returns null for any input", (Converter<String>) value -> null, "any"), Arguments.of("Delegate returns null for null input", (Converter<String>) value -> value == null ? null : value.trim(), null));
//     }

//     static Stream<Arguments> delegateThatThrowsProvider() {
//         return Stream.of(Arguments.of("Delegate throws IllegalArgumentException for bad input", (Converter<String>) value -> {
//             throw new IllegalArgumentException("bad");
//         }, "bad", IllegalArgumentException.class), Arguments.of("Delegate throws IllegalStateException for any input", (Converter<String>) value -> {
//             throw new IllegalStateException("boom");
//         }, "anything", IllegalStateException.class));
//     }

    /**
     * Get a converter which wraps another converter's result into an {@code Optional}.
     * If the delegate converter returns {@code null}, this converter returns {@link Optional#empty()}.
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @param <T> the item type
     * @return the new converter (never {@code null})
     * @throws NullPointerException if {@code delegateConverter} is {@code null}
     */
    public static <T> Converter<Optional<T>> newOptionalConverter(Converter<? extends T> delegateConverter) {
        if (delegateConverter == null) {
            throw new NullPointerException("delegateConverter must not be null");
        }
        return new OptionalConverter<>(delegateConverter);
    }

//     @Test
//     void newOptionalConverter_wrapsDelegate_andReturnsPresentOptional_whenDelegateReturnsValue() {
//         // Use a real delegate that parses an integer.
//         Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
//         // The optional converter should return Optional.of(42) for the string "42".
//         Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(delegate);
//         Optional<Integer> result = optionalConverter.convert("42");
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(42, result.get());
//     }

//     @Test
//     void newOptionalConverter_returnsEmptyOptional_whenDelegateReturnsNull() {
//         // Mock a delegate that returns null for any input.
//         @SuppressWarnings("unchecked")
//         Converter<String> nullReturningDelegate = mock(Converter.class);
//         when(nullReturningDelegate.convert(anyString())).thenReturn(null);
//         Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(nullReturningDelegate);
//         Optional<String> result = optionalConverter.convert("any value");
//         assertFalse(result.isPresent(), "Optional should be empty when delegate returns null");
//         verify(nullReturningDelegate, times(1)).convert("any value");
//     }

//     @Test
//     void newOptionalConverter_propagatesExceptionFromDelegate() {
//         // Mock a delegate that throws a specific runtime exception.
//         @SuppressWarnings("unchecked")
//         Converter<Double> explodingDelegate = mock(Converter.class);
//         RuntimeException expected = new IllegalArgumentException("boom");
//         when(explodingDelegate.convert(anyString())).thenThrow(expected);
//         Converter<Optional<Double>> optionalConverter = Converters.newOptionalConverter(explodingDelegate);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalConverter.convert("123.45"));
//         assertSame(expected, thrown, "Exception from delegate must be propagated unchanged");
//         verify(explodingDelegate, times(1)).convert("123.45");
//     }

//     @Test
//     void newOptionalConverter_nullDelegate_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalConverter(null));
//     }

//     @ParameterizedTest(name = "{index} ⇒ {0}")
//     @MethodSource("delegateThatReturnsNonNullProvider")
//     void newOptionalConverter_wrapsVariousNonNullDelegates(String description, Converter<?> delegate, String input, Object expectedValue) {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<?>> optionalConverter = (Converter<Optional<?>>) Converters.newOptionalConverter(delegate);
//         Optional<?> result = optionalConverter.convert(input);
//         assertTrue(result.isPresent(), description + " – Optional should be present");
//         assertEquals(expectedValue, result.get(), description + " – Wrapped value must match");
//     }

//     @ParameterizedTest(name = "{index} ⇒ {0}")
//     @MethodSource("delegateThatReturnsNullProvider")
//     void newOptionalConverter_translatesNullResultToEmptyOptional(String description, Converter<?> delegate, String input) {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<?>> optionalConverter = (Converter<Optional<?>>) Converters.newOptionalConverter(delegate);
//         Optional<?> result = optionalConverter.convert(input);
//         assertFalse(result.isPresent(), description + " – Optional should be empty when delegate returns null");
//     }

//     @ParameterizedTest(name = "{index} ⇒ {0}")
//     @MethodSource("delegateThatThrowsProvider")
//     void newOptionalConverter_propagatesExceptionFromVariousDelegates(String description, Converter<?> delegate, String input, Class<? extends Throwable> expectedException) {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<?>> optionalConverter = (Converter<Optional<?>>) Converters.newOptionalConverter(delegate);
//         Throwable thrown = assertThrows(expectedException, () -> optionalConverter.convert(input), description + " – Exception must be propagated");
//         // No further assertions on the exception message are required.
//     }
}
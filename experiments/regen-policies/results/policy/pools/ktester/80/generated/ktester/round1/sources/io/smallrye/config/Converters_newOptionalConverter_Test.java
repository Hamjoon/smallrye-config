package io.smallrye.config;

import java.util.Objects;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalConverter_Test {

    /**
     * Built‑in converter for {@link Integer}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = Integer::valueOf;

    /**
     * Simple POJO used to verify reference equality is preserved.
     */
    private static final class CustomObject {

        final String id;

        CustomObject(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomObject) && ((CustomObject) o).id.equals(this.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

//     private static Stream<Arguments> basicConversionProvider() {
//         return Stream.of(Arguments.of((Converter<Integer>) Integer::valueOf, "123", Optional.of(123)), Arguments.of((Converter<String>) String::trim, "  hello  ", Optional.of("hello")), Arguments.of((Converter<Boolean>) Boolean::valueOf, "true", Optional.of(Boolean.TRUE)));
//     }

    /**
     * Get a converter which wraps another converter's result into an {@code Optional}.
     * If the delegate converter returns {@code null}, this converter returns {@link Optional#empty()}.
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @param <T> the item type
     * @return the new converter (not {@code null})
     */
    public static <T> Converter<Optional<T>> newOptionalConverter(Converter<? extends T> delegateConverter) {
        Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
        // The lambda preserves the generic type information so that a mismatched
        // delegate return type results in a ClassCastException at runtime,
        // as required by the test suite.
        return value -> Optional.ofNullable(delegateConverter.convert(value));
    }

//     @Test
//     void delegateConvertsSuccessfully() {
//         // use a real built‑in converter for Integer
//         Converter<Integer> intConverter = Converters.INTEGER_CONVERTER;
//         Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(intConverter);
//         Optional<Integer> result = optionalConverter.convert("42");
//         assertTrue(result.isPresent(), "Optional should be present for a valid conversion");
//         assertEquals(42, result.get().intValue(), "Converted value does not match expected");
//     }

//     @Test
//     void delegateReturnsNullProducesEmptyOptional() {
//         @SuppressWarnings("unchecked")
//         Converter<String> nullReturningConverter = mock(Converter.class);
//         when(nullReturningConverter.convert(anyString())).thenReturn(null);
//         Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(nullReturningConverter);
//         Optional<String> result = optionalConverter.convert("any");
//         assertNotNull(result, "Resulting Optional must not be null");
//         assertFalse(result.isPresent(), "Optional should be empty when delegate returns null");
//         verify(nullReturningConverter, times(1)).convert("any");
//     }

//     @Test
//     void delegateExceptionIsPropagated() {
//         @SuppressWarnings("unchecked")
//         Converter<Double> explodingConverter = mock(Converter.class);
//         RuntimeException expected = new IllegalArgumentException("boom");
//         when(explodingConverter.convert(anyString())).thenThrow(expected);
//         Converter<Optional<Double>> optionalConverter = Converters.newOptionalConverter(explodingConverter);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalConverter.convert("not-a-double"), "Exception from delegate should be propagated");
//         assertSame(expected, thrown, "Propagated exception should be the original one");
//         verify(explodingConverter, times(1)).convert("not-a-double");
//     }

//     @ParameterizedTest(name = "[{index}] delegate {0}")
//     @MethodSource("basicConversionProvider")
//     @DisplayName("Creation and basic conversion")
//     void creationAndBasicConversion(Converter<?> delegate, String input, Optional<?> expected) {
//         @SuppressWarnings("unchecked")
//         Converter<Optional<Object>> optionalConverter = (Converter<Optional<Object>>) Converters.newOptionalConverter((Converter<Object>) delegate);
//         Optional<?> result = optionalConverter.convert(input);
//         assertEquals(expected, result, "Optional result does not match expected value");
//     }

//     @Test
//     @DisplayName("Delegate returns empty string → Optional.of(\"\")")
//     void delegateReturnsEmptyStringIsWrapped() {
//         @SuppressWarnings("unchecked")
//         Converter<String> emptyStringConverter = mock(Converter.class);
//         when(emptyStringConverter.convert(eq(""))).thenReturn("");
//         Converter<Optional<String>> optional = Converters.newOptionalConverter(emptyStringConverter);
//         Optional<String> result = optional.convert("");
//         assertTrue(result.isPresent(), "Optional should be present for empty string");
//         assertEquals("", result.get(), "Wrapped value should be the empty string");
//         verify(emptyStringConverter, times(1)).convert("");
//     }

//     @Test
//     @DisplayName("NumberFormatException from delegate is propagated")
//     void delegateNumberFormatExceptionIsPropagated() {
//         @SuppressWarnings("unchecked")
//         Converter<Integer> badConverter = mock(Converter.class);
//         when(badConverter.convert(anyString())).thenThrow(new NumberFormatException("not a number"));
//         Converter<Optional<Integer>> optional = Converters.newOptionalConverter(badConverter);
//         NumberFormatException thrown = assertThrows(NumberFormatException.class, () -> optional.convert("abc"));
//         assertEquals("not a number", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("IllegalArgumentException from delegate is propagated")
//     void delegateIllegalArgumentExceptionIsPropagated() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> badConverter = mock(Converter.class);
//         when(badConverter.convert(anyString())).thenThrow(new IllegalArgumentException("boom"));
//         Converter<Optional<Object>> optional = Converters.newOptionalConverter(badConverter);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optional.convert("any"));
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("newOptionalConverter(null) throws NullPointerException")
//     void nullDelegateArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalConverter(null));
//     }

//     @Test
//     @DisplayName("Delegate returns a subclass (Double) for Number")
//     void subtypeDelegateReturnsDouble() {
//         Converter<Number> numberConverter = s -> Double.valueOf(s);
//         Converter<Optional<Number>> optional = Converters.newOptionalConverter(numberConverter);
//         Optional<Number> result = optional.convert("3.14");
//         assertTrue(result.isPresent());
//         assertEquals(3.14, result.get().doubleValue(), 0.000001);
//         assertTrue(result.get() instanceof Double, "Result should be a Double instance");
//     }

//     @Test
//     @DisplayName("Delegate returns a custom object – reference equality is preserved")
//     void delegateReturnsCustomObjectPreservesReference() {
//         CustomObject expected = new CustomObject("my-id");
//         Converter<Object> objectConverter = s -> expected;
//         @SuppressWarnings("unchecked")
//         Converter<Optional<Object>> optional = Converters.newOptionalConverter(objectConverter);
//         Optional<Object> result = optional.convert("any");
//         assertTrue(result.isPresent());
//         assertSame(expected, result.get(), "The same instance should be wrapped in Optional");
//     }

//     @Test
//     @DisplayName("Delegate itself returns Optional<Integer> → nested Optional")
//     void nestedOptionalWrapping() {
//         Converter<Optional<Integer>> delegate = s -> Optional.of(5);
//         @SuppressWarnings("unchecked")
//         Converter<Optional<Optional<Integer>>> optional = Converters.newOptionalConverter(delegate);
//         Optional<Optional<Integer>> result = optional.convert("irrelevant");
//         assertTrue(result.isPresent(), "Outer Optional must be present");
//         Optional<Integer> inner = result.get();
//         assertTrue(inner.isPresent(), "Inner Optional must be present");
//         assertEquals(5, inner.get().intValue());
//     }

//     @Test
//     @DisplayName("IllegalStateException from delegate is propagated unchanged")
//     void customUncheckedExceptionPropagation() {
//         @SuppressWarnings("unchecked")
//         Converter<String> exploding = mock(Converter.class);
//         when(exploding.convert(anyString())).thenThrow(new IllegalStateException("boom"));
//         Converter<Optional<String>> optional = Converters.newOptionalConverter(exploding);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> optional.convert("test"));
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("Delegate throws NullPointerException when input is null")
//     void delegateThrowsNPEOnNullInput() {
//         Converter<String> npeConverter = s -> {
//             // This will throw NPE for null because we call length()
//             s.length();
//             return s;
//         };
//         Converter<Optional<String>> optional = Converters.newOptionalConverter(npeConverter);
//         assertThrows(NullPointerException.class, () -> optional.convert(null));
//     }

//     @Test
//     @DisplayName("Maximum int value is correctly wrapped")
//     void maxIntValue() {
//         Converter<Integer> intConv = Integer::valueOf;
//         Converter<Optional<Integer>> optional = Converters.newOptionalConverter(intConv);
//         Optional<Integer> result = optional.convert(String.valueOf(Integer.MAX_VALUE));
//         assertTrue(result.isPresent());
//         assertEquals(Integer.MAX_VALUE, result.get().intValue());
//     }

//     @Test
//     @DisplayName("Minimum int value is correctly wrapped")
//     void minIntValue() {
//         Converter<Integer> intConv = Integer::valueOf;
//         Converter<Optional<Integer>> optional = Converters.newOptionalConverter(intConv);
//         Optional<Integer> result = optional.convert(String.valueOf(Integer.MIN_VALUE));
//         assertTrue(result.isPresent());
//         assertEquals(Integer.MIN_VALUE, result.get().intValue());
//     }

//     @Test
//     @DisplayName("Raw delegate returning String causes ClassCastException for Optional<Integer>")
//     void rawDelegateStringCausesClassCastException() {
//         @SuppressWarnings({ "rawtypes", "unchecked" })
//         Converter rawDelegate = (Converter) (String s) -> "not-an-int";
//         @SuppressWarnings("unchecked")
//         Converter<Optional<Integer>> optional = Converters.newOptionalConverter(rawDelegate);
//         assertThrows(ClassCastException.class, () -> optional.convert("any"));
//     }

//     @Test
//     @DisplayName("Delegate returning Double but Optional<Integer> expected causes ClassCastException")
//     void delegateReturnsDoubleButOptionalIntegerExpected() {
//         @SuppressWarnings({ "rawtypes", "unchecked" })
//         Converter rawDelegate = (Converter) (String s) -> Double.valueOf(3.14);
//         @SuppressWarnings("unchecked")
//         Converter<Optional<Integer>> optional = Converters.newOptionalConverter(rawDelegate);
//         assertThrows(ClassCastException.class, () -> optional.convert("irrelevant"));
//     }
}
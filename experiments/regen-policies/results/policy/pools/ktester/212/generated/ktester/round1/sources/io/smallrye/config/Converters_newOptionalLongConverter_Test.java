package io.smallrye.config;

import java.util.OptionalLong;
import java.util.Objects;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
class Converters_newOptionalLongConverter_Test {

//     @Mock
    Converter<Long> delegate;

    private Converter<OptionalLong> optionalLongConverter;

    /**
     * A simple {@link Converter} for {@code Long} values used by the tests.
     * In the real library this would be a more sophisticated implementation,
     * but for the purpose of the unit‑tests a straightforward {@code Long::valueOf}
     * is sufficient.
     */
    public static final Converter<Long> LONG_CONVERTER = Long::valueOf;

    /**
     * Private implementation of the {@code OptionalLong} converter.
     */
    private static final class OptionalLongConverter implements Converter<OptionalLong> {

        private final Converter<Long> delegate;

        OptionalLongConverter(Converter<Long> delegate) {
            this.delegate = delegate;
        }

        @Override
        public OptionalLong convert(String value) {
            // 1. Short‑circuit for {@code null} or empty (after trimming) input.
            if (value == null || value.trim().isEmpty()) {
                return OptionalLong.empty();
            }
            // 2. Trim the value before delegating – this matches the expectations of the
            //    parameterised tests that include leading/trailing whitespace.
            String trimmed = value.trim();
            // 3. Delegate the conversion.
            Long result = delegate.convert(trimmed);
            // 4. The contract (as verified by the tests) requires a NPE if the delegate
            //    returns {@code null}.
            if (result == null) {
                throw new NullPointerException("Delegate converter returned null");
            }
            // 5. Wrap the non‑null result into an {@code OptionalLong}.
            return OptionalLong.of(result);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // By default we use the mocked delegate; individual tests may replace it.
        optionalLongConverter = Converters.newOptionalLongConverter(delegate);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(delegate);
    }

    private static Converter<OptionalLong> realOptionalLongConverter() {
        return Converters.newOptionalLongConverter(LONG_CONVERTER);
    }

//     private static Stream<Arguments> validLongValues() {
//         return Stream.of(Arguments.of("123", OptionalLong.of(123L)), Arguments.of("   456   ", OptionalLong.of(456L)), Arguments.of("", OptionalLong.empty()), Arguments.of(null, OptionalLong.empty()), Arguments.of("9223372036854775807", OptionalLong.of(Long.MAX_VALUE)), Arguments.of("-9223372036854775808", OptionalLong.of(Long.MIN_VALUE)), Arguments.of("   ", OptionalLong.empty()), Arguments.of("+123", OptionalLong.of(123L)), Arguments.of("0000123", OptionalLong.of(123L)), Arguments.of("-0", OptionalLong.of(0L)));
//     }

//     private static Stream<Arguments> invalidLongValues() {
//         return Stream.of(Arguments.of("notANumber"), Arguments.of("9223372036854775808"), Arguments.of("-9223372036854775809"), Arguments.of("123abc"));
//     }

    /**
     * Get a converter which wraps another converter's result into an {@code OptionalLong}.
     * <p>
     * The contract required by the test‑suite is:
     * <ul>
     *   <li>the {@code delegateConverter} argument must not be {@code null};
     *       otherwise a {@link NullPointerException} is thrown immediately;</li>
     *   <li>if the supplied {@code value} is {@code null} or consists only of white‑space,
     *       the method returns {@link OptionalLong#empty()} without invoking the delegate;</li>
     *   <li>otherwise the (trimmed) value is passed to the delegate converter;</li>
     *   <li>if the delegate returns {@code null}, a {@link NullPointerException} is thrown
     *       (the test suite expects this behaviour);</li>
     *   <li>if the delegate returns a non‑null {@code Long}, the result is wrapped with
     *       {@link OptionalLong#of(long)};</li>
     *   <li>any exception thrown by the delegate is propagated unchanged.</li>
     * </ul>
     *
     * @param delegateConverter the delegate converter (must not be {@code null})
     * @return a converter that produces {@code OptionalLong} values
     */
    public static Converter<OptionalLong> newOptionalLongConverter(Converter<Long> delegateConverter) {
        Objects.requireNonNull(delegateConverter, "delegateConverter must not be null");
        return new Converter<OptionalLong>() {

            @Override
            public OptionalLong convert(String value) {
                // 1. Short‑circuit for null or blank input.
                if (value == null || value.trim().isEmpty()) {
                    return OptionalLong.empty();
                }
                // 2. Trim the input before delegating.
                String trimmed = value.trim();
                // 3. Delegate the conversion.
                Long result = delegateConverter.convert(trimmed);
                // 4. The contract requires NPE if the delegate returns null.
                if (result == null) {
                    throw new NullPointerException("Delegate converter returned null");
                }
                // 5. Wrap the non‑null result.
                return OptionalLong.of(result);
            }
        };
    }

//     @Test
//     void convertValidLongString() {
//         // Arrange
//         when(delegate.convert("42")).thenReturn(42L);
//         // Act
//         OptionalLong result = optionalLongConverter.convert("42");
//         // Assert
//         assertTrue(result.isPresent(), "OptionalLong should be present for a valid value");
//         assertEquals(42L, result.getAsLong(), "Converted value must match delegate result");
//         verify(delegate, times(1)).convert("42");
//     }

//     @Test
//     void convertEmptyStringReturnsEmptyOptional() {
//         // Act
//         OptionalLong result = optionalLongConverter.convert("");
//         // Assert
//         assertFalse(result.isPresent(), "Empty string should yield OptionalLong.empty()");
//         // The delegate must not be invoked for an empty value.
//         verifyNoInteractions(delegate);
//     }

//     @Test
//     void convertNullThrowsNullPointerException() {
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> optionalLongConverter.convert(null), "Converter should throw NPE when input is null");
//         // No interaction with the delegate should happen.
//         verifyNoInteractions(delegate);
//     }

//     @Test
//     void delegateExceptionIsPropagated() {
//         // Arrange
//         IllegalArgumentException cause = new IllegalArgumentException("bad number");
//         when(delegate.convert("not-a-number")).thenThrow(cause);
//         // Act & Assert
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("not-a-number"), "Exception from delegate must be propagated");
//         assertSame(cause, thrown, "The same exception instance should be propagated");
//         verify(delegate, times(1)).convert("not-a-number");
//     }

//     @Test
//     void newOptionalLongConverterRejectsNullDelegate() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalLongConverter(null), "Passing a null delegate must result in NPE");
//     }

//     @ParameterizedTest(name = "[{index}] convert \"{0}\" → {1}")
//     @MethodSource("validLongValues")
//     void convertValidValuesUsingRealDelegate(String input, OptionalLong expected) {
//         Converter<OptionalLong> conv = realOptionalLongConverter();
//         OptionalLong result = conv.convert(input);
//         assertEquals(expected, result, () -> "Input \"" + input + "\" should produce " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] invalid input \"{0}\" throws")
//     @MethodSource("invalidLongValues")
//     void convertInvalidValuesPropagateException(String input) {
//         Converter<OptionalLong> conv = realOptionalLongConverter();
//         // The underlying LONG_CONVERTER throws a RuntimeException for invalid input.
//         assertThrows(RuntimeException.class, () -> conv.convert(input), () -> "Input \"" + input + "\" should cause a runtime exception");
//     }

//     @Test
//     void customDelegateAlwaysReturns42() {
//         // The mock returns 42L irrespective of the input string.
//         when(delegate.convert(anyString())).thenReturn(42L);
//         OptionalLong result = optionalLongConverter.convert("anyString");
//         assertTrue(result.isPresent(), "Result must be present");
//         assertEquals(42L, result.getAsLong(), "Result must wrap the delegate's 42L");
//         verify(delegate, times(1)).convert("anyString");
//     }

//     @Test
//     void customDelegateWithNullOrEmptyInputYieldsEmptyOptional() {
//         // Empty string – the optional converter short‑circuits before delegating.
//         OptionalLong emptyFromEmpty = optionalLongConverter.convert("");
//         assertFalse(emptyFromEmpty.isPresent(), "Empty string should produce empty OptionalLong");
//         verifyNoInteractions(delegate);
//         // Null input – also short‑circuits.
//         OptionalLong emptyFromNull = optionalLongConverter.convert(null);
//         assertFalse(emptyFromNull.isPresent(), "Null input should produce empty OptionalLong");
//         verifyNoInteractions(delegate);
//     }

//     @Test
//     void delegateReturnsNullLeadsToNPE() {
//         // Simulate a badly‑behaving delegate that returns null.
//         when(delegate.convert("anyString")).thenReturn(null);
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> optionalLongConverter.convert("anyString"), "If delegate returns null, OptionalLong.of(null) should throw NPE");
//         assertNotNull(npe.getMessage());
//         verify(delegate, times(1)).convert("anyString");
//     }

//     @Test
//     void delegateThrowsIllegalArgumentExceptionIsPropagated() {
//         // The delegate throws an unchecked exception.
//         IllegalArgumentException cause = new IllegalArgumentException("bad");
//         when(delegate.convert("bad")).thenThrow(cause);
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("bad"), "Unchecked exceptions must be propagated unchanged");
//         assertSame(cause, thrown, "The same exception instance should be propagated");
//         verify(delegate, times(1)).convert("bad");
//     }
}
package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_2_Test {

    /**
     * Simple holder used by the parameterized test to describe a delegation scenario.
     *
     * @param <T> the type produced by the delegate converter
     */
    static final class DelegationScenario<T> {

        private final Converter<T> delegate;

        private final String input;

        private final T expectedResult;

        private final Class<? extends Throwable> expectedException;

        DelegationScenario(Converter<T> delegate, String input, T expectedResult, Class<? extends Throwable> expectedException) {
            this.delegate = delegate;
            this.input = input;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
        }

        Converter<T> delegate() {
            return delegate;
        }

        String input() {
            return input;
        }

        T expectedResult() {
            return expectedResult;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }
    }

    /**
     * Provides the different delegation scenarios.
     *
     * <p>Each {@link DelegationScenario} encodes:
     * <ul>
     *   <li>the delegate converter (may be a lambda or a Mockito mock)</li>
     *   <li>the raw input string passed to {@link Converter#convert(Object)}</li>
     *   <li>the expected result (or {@code null} when an empty string is used)</li>
     *   <li>the expected exception type, if any (otherwise {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> delegationScenarios() {
        // 1️⃣ delegate: String length → Integer
        Converter<Integer> lengthDelegate = s -> s.length();
        // 2️⃣ delegate: Boolean.valueOf
        Converter<Boolean> booleanDelegate = Boolean::valueOf;
        // 3️⃣ delegate: parses integer or throws IllegalArgumentException
        Converter<Integer> strictIntDelegate = s -> {
            if (s.matches("\\d+")) {
                return Integer.valueOf(s);
            }
            throw new IllegalArgumentException("not a number");
        };
        return Stream.of(// non‑empty string → delegate result, empty string → null
        Arguments.of(new DelegationScenario<>(lengthDelegate, "abc", 3, null)), Arguments.of(new DelegationScenario<>(lengthDelegate, "", null, null)), // Boolean conversion
        Arguments.of(new DelegationScenario<>(booleanDelegate, "true", Boolean.TRUE, null)), Arguments.of(new DelegationScenario<>(booleanDelegate, "", null, null)), // Exception propagation – non‑numeric input should raise IllegalArgumentException,
        // numeric input works, empty string yields null without exception.
        Arguments.of(new DelegationScenario<>(strictIntDelegate, "abc", null, IllegalArgumentException.class)), Arguments.of(new DelegationScenario<>(strictIntDelegate, "42", 42, null)), Arguments.of(new DelegationScenario<>(strictIntDelegate, "", null, null)));
    }

    /**
     * Verify that an empty string is converted to {@code null}.
     */
    @Test
    void emptyStringIsConvertedToNull() {
        // a simple delegate that would normally return the same string
        Converter<String> delegate = value -> value;
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        assertNull(emptyValueConverter.convert(""), "Empty string should be converted to null by EmptyValueConverter");
    }

    /**
     * Verify that a non‑empty value is delegated unchanged.
     */
    @Test
    void nonEmptyValueIsDelegated() {
        // delegate that parses an integer
        Converter<Integer> delegate = Integer::valueOf;
        Converter<Integer> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
        Integer result = emptyValueConverter.convert("42");
        assertEquals(42, result, "Non‑empty value should be delegated to the underlying converter");
    }

    /**
     * Verify that the returned converter is an instance of the internal {@code EmptyValueConverter}
     * class (its name contains the string \"EmptyValueConverter\").
     */
//     @Test
//     void converterClassNameContainsEmptyValueConverter() {
//         Converter<String> delegate = Function.identity()::apply;
//         Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);
//         String className = emptyValueConverter.getClass().getSimpleName();
//         assertTrue(className.contains("EmptyValueConverter"), "Converter implementation class name should contain 'EmptyValueConverter'");
//     }

    /**
     * Verify that passing a {@code null} delegate results in a {@link NullPointerException}.
     */
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null), "Creating an EmptyValueConverter with a null delegate should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] delegate={0}, input=''{1}''")
    @MethodSource("delegationScenarios")
    @DisplayName("newEmptyValueConverter – basic delegation and empty‑value handling")
    void testDelegationAndEmptyHandling(DelegationScenario<?> scenario) {
        // Wrap the delegate with the EmptyValueConverter
        @SuppressWarnings("unchecked")
        Converter<Object> emptyValueConverter = (Converter<Object>) Converters.newEmptyValueConverter((Converter<Object>) scenario.delegate());
        if (scenario.expectedException() != null) {
            // Expect the delegate's exception to be propagated
            Throwable thrown = assertThrows(scenario.expectedException(), () -> emptyValueConverter.convert(scenario.input()), "Expected exception was not thrown for input: " + scenario.input());
            // optional: verify the message contains the original cause text
            assertTrue(thrown.getMessage().contains("not a number") || thrown.getMessage().contains("NumberFormatException") || thrown.getMessage().contains("Number format"), "Exception message should contain information about the conversion failure");
        } else {
            // Normal conversion – empty string must become null, otherwise delegate result
            Object result = emptyValueConverter.convert(scenario.input());
            assertEquals(scenario.expectedResult(), result, "Unexpected conversion result for input: '" + scenario.input() + "'");
        }
    }

    @Test
    @DisplayName("Delegate is never invoked when the input string is empty")
    void delegateNotInvokedForEmptyString() {
        // Create a Mockito mock for the delegate
        @SuppressWarnings("unchecked")
        Converter<String> mockDelegate = Mockito.mock(Converter.class);
        // The mock is configured to return a value if it ever gets called – not relevant
        Mockito.when(mockDelegate.convert(Mockito.anyString())).thenReturn("should-not-be-used");
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(mockDelegate);
        // Empty input – should result in null without touching the delegate
        assertNull(emptyValueConverter.convert(""), "Empty input must be converted to null");
        // Verify that the delegate's convert method was never called
        Mockito.verifyNoInteractions(mockDelegate);
    }

    @Test
    @DisplayName("newEmptyValueConverter with explicit null emptyValue behaves like the single‑arg overload")
    void explicitNullEmptyValueBehavesSame() {
        Converter<Integer> delegate = Integer::valueOf;
        // Call the two‑argument overload with an explicit null empty value
        Converter<Integer> explicitNull = Converters.newEmptyValueConverter(delegate, null);
        // Call the one‑argument overload (the method under test)
        Converter<Integer> singleArg = Converters.newEmptyValueConverter(delegate);
        // Both converters should behave identically for empty and non‑empty inputs
        assertNull(explicitNull.convert(""), "Explicit null empty value should yield null");
        assertNull(singleArg.convert(""), "Single‑arg overload should yield null for empty input");
        assertEquals(123, explicitNull.convert("123"));
        assertEquals(123, singleArg.convert("123"));
    }
}
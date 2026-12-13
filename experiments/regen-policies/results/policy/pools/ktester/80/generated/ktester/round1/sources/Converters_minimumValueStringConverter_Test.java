package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueStringConverter_Test {

    @Mock
    Converter<Integer> // a mock delegate for Integer conversion
    mockDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // reset mock before each test
        reset(mockDelegate);
    }

    private static Converter<Boolean> booleanLikeDelegate() {
        return Converters.newTrimmingConverter(value -> {
            if ("YES".equals(value))
                return true;
            if ("NO".equals(value))
                return false;
            throw new IllegalArgumentException("Invalid boolean");
        });
    }

    /**
     * Verify that the returned converter enforces an inclusive minimum value.
     */
    @Test
    void inclusiveMinimum_isEnforced() {
        // Use the real Integer converter for normal conversion
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum = 10, inclusive = true
        Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "10", true);
        // Values equal to or greater than 10 should be accepted
        assertEquals(10, conv.convert("10"));
        assertEquals(15, conv.convert("15"));
        // Values lower than 10 must cause an exception (the exact type is implementation‑specific)
        assertThrows(RuntimeException.class, () -> conv.convert("9"));
    }

    /**
     * Verify that the returned converter enforces an exclusive minimum value.
     */
    @Test
    void exclusiveMinimum_isEnforced() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        // Minimum = 10, inclusive = false
        Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "10", false);
        // Value equal to the minimum must be rejected
        assertThrows(RuntimeException.class, () -> conv.convert("10"));
        // Values greater than the minimum are accepted
        assertEquals(11, conv.convert("11"));
        assertEquals(20, conv.convert("20"));
    }

    /**
     * Verify that the delegate's {@code convert} method is invoked exactly once with the
     * {@code minimumValue} argument during the creation of the minimum‑value converter.
     */
    @Test
    void delegateConvertCalledWithMinimumValue() {
        // Stub the mock delegate to behave like Integer.parseInt for any argument
        when(mockDelegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));
        // Create the converter – this should trigger a single call to delegate.convert("10")
        Converter<Integer> conv = Converters.minimumValueStringConverter(mockDelegate, "10", true);
        // Verify the interaction that happened during construction
        verify(mockDelegate, times(1)).convert("10");
        // Subsequent conversions should delegate to the mock as well
        assertEquals(12, conv.convert("12"));
        // only this additional call
        verify(mockDelegate, times(1)).convert("12");
    }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when the underlying delegate
     * throws it (e.g., when the delegate cannot convert the supplied value).
     */
    @Test
    void delegateExceptionPropagates() {
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert("abc")).thenThrow(new NoSuchElementException("cannot convert"));
        // minimum value does not matter for this test – we use a valid minimum
        when(delegate.convert("5")).thenReturn(5);
        Converter<Integer> conv = Converters.minimumValueStringConverter(delegate, "5", true);
        // The exception from the delegate should propagate
        assertThrows(NoSuchElementException.class, () -> conv.convert("abc"));
    }

    @Test
    void minimumValueConversionFails_throwsIllegalArgumentException() {
        // INTEGER_CONVERTER will throw ConfigMessages.msg.integerExpected which is an IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "notANumber", true));
    }

    @Test
    void customDelegate_branchingInclusiveTrue() {
        Converter<Boolean> delegate = booleanLikeDelegate();
        Converter<Boolean> conv = Converters.minimumValueStringConverter(delegate, "YES", true);
        // "YES" (true) is the minimum, inclusive – accepted
        assertTrue(conv.convert("YES"));
        // "NO" (false) is lower – should be rejected
        assertThrows(RuntimeException.class, () -> conv.convert("NO"));
        // any other string – delegate throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> conv.convert("MAYBE"));
    }

    @Test
    void customDelegate_branchingInvalidMinimum_throwsFromDelegate() {
        Converter<Boolean> delegate = booleanLikeDelegate();
        // minimum value string that triggers the else‑branch of the delegate
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(delegate, "INVALID", true));
    }

    @Test
    void booleanDelegate_inclusiveTrue_minimumTrue() {
        Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", true);
        assertTrue(conv.convert("true"));
        // case‑insensitive
        assertTrue(conv.convert("TRUE"));
        // false is lower than true → rejected
        assertThrows(RuntimeException.class, () -> conv.convert("false"));
    }

    @Test
    void booleanDelegate_inclusiveTrue_minimumFalse() {
        Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", true);
        assertFalse(conv.convert("false"));
        // true > false, accepted
        assertTrue(conv.convert("true"));
    }

    @Test
    void booleanDelegate_inclusiveFalse_minimumTrue() {
        Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "true", false);
        // exact bound rejected
        assertThrows(RuntimeException.class, () -> conv.convert("true"));
        // lower value also rejected (no value greater than true)
        assertThrows(RuntimeException.class, () -> conv.convert("false"));
    }

    @Test
    void booleanDelegate_inclusiveFalse_minimumFalse() {
        Converter<Boolean> conv = Converters.minimumValueStringConverter(Converters.BOOLEAN_CONVERTER, "false", false);
        // false rejected (exclusive)
        assertThrows(RuntimeException.class, () -> conv.convert("false"));
        // true accepted
        assertTrue(conv.convert("true"));
    }

    @Test
    void doubleDelegate_inclusiveTrue() {
        Converter<Double> conv = Converters.minimumValueStringConverter(Converters.DOUBLE_CONVERTER, "0.5", true);
        assertEquals(0.5, conv.convert("0.5"));
        assertEquals(0.6, conv.convert("0.6"));
        assertThrows(RuntimeException.class, () -> conv.convert("0.4"));
    }

    @Test
    void doubleDelegate_inclusiveFalse() {
        Converter<Double> conv = Converters.minimumValueStringConverter(Converters.DOUBLE_CONVERTER, "0.5", false);
        assertThrows(RuntimeException.class, () -> conv.convert("0.5"));
        assertEquals(0.6, conv.convert("0.6"));
        assertThrows(RuntimeException.class, () -> conv.convert("0.4"));
    }

    @Test
    void trimmingDelegate_inclusiveTrue() {
        Converter<String> delegate = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        Converter<String> conv = Converters.minimumValueStringConverter(delegate, "  abc  ", true);
        // "abc" after trimming equals the bound → accepted
        assertEquals("abc", conv.convert("abc"));
        // greater string accepted
        assertEquals("abd", conv.convert("abd"));
        // lower string rejected
        assertThrows(RuntimeException.class, () -> conv.convert("abb"));
    }

    @Test
    void trimmingDelegate_inclusiveFalse() {
        Converter<String> delegate = Converters.newTrimmingConverter(Converters.STRING_CONVERTER);
        Converter<String> conv = Converters.minimumValueStringConverter(delegate, "  abc  ", false);
        // exact bound (after trimming) rejected
        assertThrows(RuntimeException.class, () -> conv.convert("abc"));
        // higher string accepted
        assertEquals("abd", conv.convert("abd"));
        // lower string rejected
        assertThrows(RuntimeException.class, () -> conv.convert("abb"));
    }

    @Test
    void nullDelegate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(null, "10", true));
    }

    @Test
    void nullMinimumValueString_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, null, true));
    }

    @Test
    void delegateReturnsNullBound_throwsNullPointerException() {
        // Use the overload that accepts a Comparator for non‑Comparable types
        Converter<Object> delegate = Converters.newTrimmingConverter(value -> null);
        assertThrows(NullPointerException.class, () -> Converters.minimumValueStringConverter((a, b) -> 0, delegate, "any", true));
    }

    @Test
    void integerMinValueExclusive() {
        Converter<Integer> conv = Converters.minimumValueStringConverter(Converters.INTEGER_CONVERTER, "-2147483648", false);
        // exact min rejected
        assertThrows(RuntimeException.class, () -> conv.convert("-2147483648"));
        // next higher int accepted
        assertEquals(-2147483647, conv.convert("-2147483647"));
    }

    @Test
    void classDelegateConversionFailure() {
        // Use the overload that accepts a Comparator because Class<?> does not implement Comparable
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Class::getName), Converters.CLASS_CONVERTER, "non.existent.Class", true));
    }

    @Test
    void uuidDelegateMalformedString() {
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Converters.UUID_CONVERTER, "not-a-uuid", true));
    }

    @Test
    void patternDelegateInvalidRegex() {
        // Provide a dummy comparator; the conversion of the minimum value will fail first
        assertThrows(PatternSyntaxException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Pattern::pattern), Converters.PATTERN_CONVERTER, "[unclosed", true));
    }

    @Test
    void currencyDelegateUnknownCurrency() {
        // Provide a comparator based on the currency code
        assertThrows(IllegalArgumentException.class, () -> Converters.minimumValueStringConverter(Comparator.comparing(Currency::getCurrencyCode), Converters.CURRENCY_CONVERTER, "XYZ", true));
    }

    @Test
    void bitSetDelegateOddLengthString() {
        // Provide a simple comparator for BitSet
        assertThrows(StringIndexOutOfBoundsException.class, () -> Converters.minimumValueStringConverter(Comparator.comparingInt(BitSet::length), Converters.BITSET_CONVERTER, "ABC", true));
    }

    @Test
    void pathDelegateInvalidPath() {
        assertThrows(InvalidPathException.class, () -> Converters.minimumValueStringConverter(Converters.PATH_CONVERTER, "<>?*", true));
    }

    @Test
    void delegateReturnsNonComparable_throwsClassCastExceptionOnConvert() {
        Converter<Object> delegate = Converters.newTrimmingConverter(value -> new Object());
        Converter<Object> conv = Converters.minimumValueStringConverter((a, b) -> 0, delegate, "any", true);
        // The bound is an Object (non‑Comparable); when we try to convert any value,
        // the wrapper will attempt a comparison and fail with ClassCastException.
        assertThrows(ClassCastException.class, () -> conv.convert("any"));
    }

    @Test
    void delegateThrowsUncheckedException_propagates() {
        Converter<String> delegate = Converters.newTrimmingConverter(value -> {
            throw new IllegalStateException("boom");
        });
        assertThrows(IllegalStateException.class, () -> Converters.minimumValueStringConverter(delegate, "whatever", true));
    }
}

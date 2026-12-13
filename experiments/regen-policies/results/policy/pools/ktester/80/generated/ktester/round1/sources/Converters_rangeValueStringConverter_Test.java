package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_Test {

    private Converter<Integer> delegate;

    private Converter<Integer> intDelegate;

    /**
     * A converter that always returns {@code null}.
     */
    private static class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * A converter that returns a plain {@code Object} (non‑Comparable).
     */
    private static class NonComparableConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            // not Comparable
            return new Object();
        }
    }

    /**
     * A converter that throws a supplied runtime exception during conversion.
     */
    private static class ExceptionThrowingConverter<T> implements Converter<T> {

        private final RuntimeException toThrow;

        ExceptionThrowingConverter(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public T convert(String value) {
            throw toThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in integer converter as a base and spy on it
        delegate = spy(Converters.INTEGER_CONVERTER);
        // Use the built‑in integer converter as a base and spy on it where needed
        intDelegate = spy(Converters.INTEGER_CONVERTER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference
        reset(delegate);
        reset(intDelegate);
    }

    @Test
    void inclusiveMinExclusiveMax() {
        // min = 10 (inclusive), max = 20 (exclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "10", true, "20", false);
        // verify that the delegate was used to convert the boundaries at creation time
        verify(delegate, times(1)).convert("10");
        verify(delegate, times(1)).convert("20");
        // values inside the range
        assertEquals(10, range.convert("10"));
        assertEquals(15, range.convert("15"));
        // value equal to exclusive upper bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("20"));
        // value below the lower bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("9"));
    }

    @Test
    void exclusiveMinInclusiveMax() {
        // min = 5 (exclusive), max = 8 (inclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "5", false, "8", true);
        verify(delegate, times(1)).convert("5");
        verify(delegate, times(1)).convert("8");
        // values strictly greater than min and up to max are accepted
        assertEquals(6, range.convert("6"));
        assertEquals(8, range.convert("8"));
        // value equal to exclusive lower bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("5"));
        // value above the upper bound must fail
        assertThrows(RuntimeException.class, () -> range.convert("9"));
    }

    @Test
    void bothInclusive() {
        // min = -2 (inclusive), max = 2 (inclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "-2", true, "2", true);
        verify(delegate, times(1)).convert("-2");
        verify(delegate, times(1)).convert("2");
        assertEquals(-2, range.convert("-2"));
        assertEquals(0, range.convert("0"));
        assertEquals(2, range.convert("2"));
    }

    @Test
    void bothExclusive() {
        // min = 100 (exclusive), max = 200 (exclusive)
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "100", false, "200", false);
        verify(delegate, times(1)).convert("100");
        verify(delegate, times(1)).convert("200");
        assertEquals(150, range.convert("150"));
        // boundaries themselves must be rejected
        assertThrows(RuntimeException.class, () -> range.convert("100"));
        assertThrows(RuntimeException.class, () -> range.convert("200"));
    }

    @Test
    void conversionFailurePropagates() {
        // The delegate will throw NumberFormatException for non‑numeric input.
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "0", true, "10", true);
        // non‑numeric value should result in the same exception type from the delegate
        assertThrows(NumberFormatException.class, () -> range.convert("not-a-number"));
    }

    @Test
    void nullInputThrows() {
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "0", true, "10", true);
        // The contract of converters is to throw NPE on null input
        assertThrows(NullPointerException.class, () -> range.convert(null));
    }

    @Test
    void delegateConversionCalledOnlyDuringCreation() {
        // Create the range converter – this should trigger conversion of the boundaries
        Converters.rangeValueStringConverter(delegate, "1", true, "5", true);
        // After creation, converting a valid value must not invoke the delegate for the boundaries again
        // clear previous interactions
        reset(delegate);
        Converter<Integer> range = Converters.rangeValueStringConverter(delegate, "1", true, "5", true);
        // clear the boundary conversion calls
        reset(delegate);
        // Convert a value within the range; only the delegate should be called for this value
        range.convert("3");
        verify(delegate, times(1)).convert("3");
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void minimumGreaterThanMaximum_throwsIllegalArgumentException() {
        // minimum (20) > maximum (10) – creation must fail
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "20", true, "10", true));
    }

    @Test
    void exclusiveBoundsWithEqualLimits_throwsIllegalArgumentException() {
        // both bounds exclusive and equal → empty range → illegal
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", false, "10", false));
    }

    @Test
    void delegateFailsToParseMinimum_throwsException() {
        // "abc" cannot be parsed to Integer – the delegate's NumberFormatException must propagate
        assertThrows(NumberFormatException.class, () -> Converters.rangeValueStringConverter(intDelegate, "abc", true, "20", true));
    }

    @Test
    void delegateFailsToParseMaximum_throwsException() {
        // "xyz" cannot be parsed to Integer – the delegate's NumberFormatException must propagate
        assertThrows(NumberFormatException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, "xyz", true));
    }

    @Test
    void nullDelegate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(null, "10", true, "20", true));
    }

    @Test
    void nullMinimumString_throwsNullPointerException() {
        // delegate.convert(null) is expected to throw NPE
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(intDelegate, null, true, "20", true));
    }

    @Test
    void emptyMinimumString_throwsIllegalArgumentException() {
        // Empty string cannot be parsed to Integer – delegate throws ConfigMessages.msg.integerExpected
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "", true, "20", true));
    }

    @Test
    void nullMaximumString_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, null, true));
    }

    @Test
    void emptyMaximumString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(intDelegate, "10", true, "", true));
    }

    @Test
    void delegateReturnsNullForMinimum_throwsException() {
        Converter<Integer> nullMinDelegate = new NullReturningConverter<>();
        // The range builder receives a null lower bound → IllegalArgumentException or NPE
        assertThrows(RuntimeException.class, () -> Converters.rangeValueStringConverter(nullMinDelegate, "any", true, "100", true));
    }

    @Test
    void delegateReturnsNullForMaximum_throwsException() {
        Converter<Integer> nullMaxDelegate = new NullReturningConverter<>();
        assertThrows(RuntimeException.class, () -> Converters.rangeValueStringConverter(nullMaxDelegate, "0", true, "any", true));
    }

    @Test
    void nonComparableDelegate_throwsClassCastExceptionOnConvert() {
        // The delegate returns plain Object instances (not Comparable)
        Converter nonCompDelegate = new NonComparableConverter();
        // Invoke the generic method as a raw call to bypass the Comparable bound
        Converter range = Converters.rangeValueStringConverter(nonCompDelegate, "foo", true, "bar", true);
        // When converting a value, the internal comparator will try to compare Objects → ClassCastException
        assertThrows(ClassCastException.class, () -> range.convert("baz"));
    }

    @Test
    void delegateThrowsUnexpectedExceptionDuringMinimumConversion_propagates() {
        RuntimeException boom = new IllegalStateException("boom");
        Converter<Integer> exploding = new ExceptionThrowingConverter<>(boom);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Converters.rangeValueStringConverter(exploding, "any", true, "100", true));
        assertSame(boom, thrown);
    }

    @Test
    void delegateThrowsUnexpectedExceptionDuringMaximumConversion_propagates() {
        RuntimeException bad = new IllegalArgumentException("bad");
        Converter<Integer> exploding = new ExceptionThrowingConverter<>(bad);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(exploding, "0", true, "any", true));
        assertSame(bad, thrown);
    }

    @Test
    void doubleRangeInclusiveUpperBoundAccepted() {
        Converter<Double> range = Converters.rangeValueStringConverter(Converters.DOUBLE_CONVERTER, "1.5", true, "2.5", true);
        // Upper bound itself must be accepted
        assertEquals(2.5, range.convert("2.5"));
    }

    @Test
    void doubleRangeExclusiveUpperBoundRejected() {
        Converter<Double> range = Converters.rangeValueStringConverter(Converters.DOUBLE_CONVERTER, "1.5", true, "2.5", false);
        // Exact maximum must be rejected
        assertThrows(RuntimeException.class, () -> range.convert("2.5"));
        // Value just below the maximum is accepted
        assertEquals(2.4, range.convert("2.4"));
    }
}

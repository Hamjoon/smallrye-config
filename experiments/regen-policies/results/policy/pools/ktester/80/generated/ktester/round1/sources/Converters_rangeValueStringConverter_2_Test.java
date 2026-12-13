package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converters_rangeValueStringConverter_2_Test {

    @Mock
    Comparator<Integer> // will be used only for interaction verification
    mockComparator;

    @Mock
    Converter<Integer> // mock delegate to verify convert(..) calls
    mockDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock delegate to simply parse the string as an Integer.
        // This mimics a realistic conversion without pulling in the whole SmallRye
        // conversion infrastructure.
        when(mockDelegate.convert(anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return Integer.valueOf(arg);
        });
        // Comparator that behaves like natural order – needed because the
        // {@code rangeValueConverter} implementation will invoke {@code compare}.
        when(mockComparator.compare(anyInt(), anyInt())).thenAnswer(invocation -> {
            Integer a = invocation.getArgument(0);
            Integer b = invocation.getArgument(1);
            return a.compareTo(b);
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination
        reset(mockComparator, mockDelegate);
    }

    private static Stream<Arguments> inclusiveBoundsProvider() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        return Stream.of(Arguments.of("Value strictly inside inclusive range", natural, Converters.INTEGER_CONVERTER, "10", true, "20", true, "15", 15), Arguments.of("Value equal to inclusive lower bound", natural, Converters.INTEGER_CONVERTER, "10", true, "20", true, "10", 10), Arguments.of("Value equal to inclusive upper bound", natural, Converters.INTEGER_CONVERTER, "10", true, "20", true, "20", 20));
    }

    private static Stream<Arguments> exclusiveBoundsProvider() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        return Stream.of(// inside open interval – should succeed (no exception)
        Arguments.of("Value inside exclusive range", natural, Converters.INTEGER_CONVERTER, "10", false, "20", false, "15", null), // lower bound equal – should fail
        Arguments.of("Value equal to exclusive lower bound", natural, Converters.INTEGER_CONVERTER, "10", false, "20", false, "10", IllegalArgumentException.class), // upper bound equal – should fail
        Arguments.of("Value equal to exclusive upper bound", natural, Converters.INTEGER_CONVERTER, "10", false, "20", false, "20", IllegalArgumentException.class));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
        return Stream.of(Arguments.of("Reverse comparator with inclusive bounds – value inside logical range", reverse, "20", true, "10", true, "15", 15), Arguments.of("Reverse comparator with exclusive bounds – lower logical bound rejected", reverse, "20", false, "10", false, "20", IllegalArgumentException.class));
    }

    private static Stream<Arguments> mixedInclusivityProvider() {
        return Stream.of(Arguments.of("Lower bound inclusive – exact minimum accepted", "10", 10), Arguments.of("Upper bound exclusive – exact maximum rejected", "20", IllegalArgumentException.class), Arguments.of("Strictly inside interval accepted", "15", 15));
    }

    private static Stream<Arguments> caseInsensitiveStringProvider() {
        return Stream.of(Arguments.of("Accept lower bound with different case", "Apple", "Apple"), Arguments.of("Accept upper bound with different case", "Banana", "Banana"), Arguments.of("Reject value before lower bound", "aardvark", IllegalArgumentException.class));
    }

    private static Stream<Arguments> doubleScientificNotationProvider() {
        return Stream.of(Arguments.of("Inclusive range with scientific notation – value inside", "1e1", true, "2e1", true, "1.5e1", 15.0), Arguments.of("Exclusive upper bound – exact maximum rejected", "1e1", true, "2e1", false, "2e1", IllegalArgumentException.class));
    }

    @Test
    void delegateIsUsedToConvertBoundaryStrings() {
        // Given
        String minStr = "10";
        String maxStr = "20";
        // When
        @SuppressWarnings("unchecked")
        Converter<Integer> result = Converters.rangeValueStringConverter(mockComparator, mockDelegate, minStr, true, maxStr, true);
        // Then
        // The delegate must have been asked to convert both boundary strings exactly once.
        verify(mockDelegate, times(1)).convert(minStr);
        verify(mockDelegate, times(1)).convert(maxStr);
        // No other interactions with the delegate should have happened at creation time.
        verifyNoMoreInteractions(mockDelegate);
        // The returned converter should not be null.
        assertNotNull(result);
    }

    @Test
    void converterEnforcesRangeUsingRealDelegateAndComparator() {
        // This test uses the real INTEGER_CONVERTER and a natural order comparator
        // to ensure that the produced converter behaves as expected for values
        // inside and outside the defined range.
        // Given
        Comparator<Integer> natural = Integer::compareTo;
        Converter<Integer> integerDelegate = Converters.INTEGER_CONVERTER;
        String min = "5";
        String max = "15";
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(natural, integerDelegate, min, // inclusive lower bound
        true, max, // exclusive upper bound
        false);
        // When / Then
        // Value inside the range (inclusive lower, exclusive upper) should succeed.
        assertEquals(10, rangeConverter.convert("10"));
        // Lower bound inclusive – exactly the minimum should be accepted.
        assertEquals(5, rangeConverter.convert("5"));
        // Upper bound exclusive – the maximum itself must be rejected.
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("15"));
        // Value below the minimum must also be rejected.
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("4"));
    }

    // ---------- Inclusive bounds – value inside range ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inclusiveBoundsProvider")
    void inclusiveBoundsTests(String description, Comparator<Integer> comparator, Converter<Integer> delegate, String min, boolean minInc, String max, boolean maxInc, String input, Integer expected) {
        Converter<Integer> conv = Converters.rangeValueStringConverter(comparator, delegate, min, minInc, max, maxInc);
        assertEquals(expected, conv.convert(input));
    }

    // ---------- Exclusive bounds – value on the edge ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exclusiveBoundsProvider")
    void exclusiveBoundsTests(String description, Comparator<Integer> comparator, Converter<Integer> delegate, String min, boolean minInc, String max, boolean maxInc, String input, Class<? extends Throwable> expectedException) {
        Converter<Integer> conv = Converters.rangeValueStringConverter(comparator, delegate, min, minInc, max, maxInc);
        if (expectedException == null) {
            // No exception expected – verify the conversion result matches the plain delegate conversion.
            Integer expected = Integer.valueOf(input);
            assertEquals(expected, conv.convert(input));
        } else {
            assertThrows(expectedException, () -> conv.convert(input));
        }
    }

    // Helper to handle the case where no exception is expected
    @Test
    void exclusiveBoundsInsideValueSucceeds() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", false, "20", false);
        assertEquals(15, conv.convert("15"));
    }

    // ---------- Invalid range definition (min > max) ----------
    @Test
    void invalidRangeDefinitionThrows() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        // The factory itself does not validate the ordering, but the resulting
        // converter will reject any value because the range is logically impossible.
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "30", true, "20", true);
        // Any conversion attempt should fail with IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> conv.convert("25"));
    }

    // ---------- Delegate conversion error ----------
    @Test
    void delegateConversionErrorOnMinimumThrows() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "notANumber", true, "20", true));
        // Message comes from ConfigMessages; we only verify the type.
        assertNotNull(ex.getMessage());
    }

    @Test
    void delegateConversionErrorOnMaximumThrows() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", true, "badMax", true));
        assertNotNull(ex.getMessage());
    }

    // ---------- Custom comparator – reverse order ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("reverseComparatorProvider")
    void reverseComparatorTests(String description, Comparator<Integer> comparator, String min, boolean minInc, String max, boolean maxInc, String input, Object expectedOrException) {
        Converter<Integer> conv = Converters.rangeValueStringConverter(comparator, Converters.INTEGER_CONVERTER, min, minInc, max, maxInc);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(excClass, () -> conv.convert(input));
        } else {
            assertEquals(expectedOrException, conv.convert(input));
        }
    }

    // ---------- Mixed inclusivity – lower inclusive, upper exclusive ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedInclusivityProvider")
    void mixedInclusivityTests(String description, String input, Object expectedOrException) {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", true, "20", false);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(excClass, () -> conv.convert(input));
        } else {
            assertEquals(expectedOrException, conv.convert(input));
        }
    }

    // ---------- Zero‑length range – inclusive bounds ----------
    @Test
    void zeroLengthRangeInclusiveAcceptsExactValue() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", true, "10", true);
        assertEquals(10, conv.convert("10"));
    }

    @Test
    void zeroLengthRangeInclusiveRejectsOtherValues() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", true, "10", true);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("11"));
    }

    // ---------- Zero‑length range – exclusive bounds ----------
    @Test
    void zeroLengthRangeExclusiveRejectsEvenExactValue() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, "10", false, "10", false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("10"));
    }

    // ---------- Whitespace handling – delegate trims input ----------
    @Test
    void whitespaceHandlingWithTrimmingDelegate() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        Converter<Integer> conv = Converters.rangeValueStringConverter(natural, Converters.INTEGER_CONVERTER, " 10 ", true, " 20 ", true);
        assertEquals(15, conv.convert(" 15 "));
    }

    // ---------- String range with case‑insensitive comparator ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveStringProvider")
    void caseInsensitiveStringRangeTests(String description, String input, Object expectedOrException) {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        Converter<String> conv = Converters.rangeValueStringConverter(ci, Converters.STRING_CONVERTER, "apple", true, "banana", true);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(excClass, () -> conv.convert(input));
        } else {
            assertEquals(expectedOrException, conv.convert(input));
        }
    }

    // ---------- Null comparator argument ----------
    @Test
    void nullComparatorThrowsNPE() {
        // The method itself does not perform a null‑check, but the resulting
        // converter will attempt to use the comparator during conversion and
        // therefore throw a NullPointerException.
        Converter<Integer> conv = Converters.rangeValueStringConverter(null, Converters.INTEGER_CONVERTER, "10", true, "20", true);
        assertThrows(NullPointerException.class, () -> conv.convert("15"));
    }

    // ---------- Double range with scientific notation strings ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("doubleScientificNotationProvider")
    void doubleScientificNotationTests(String description, String min, boolean minInc, String max, boolean maxInc, String input, Object expectedOrException) {
        Comparator<Double> natural = Comparator.naturalOrder();
        Converter<Double> conv = Converters.rangeValueStringConverter(natural, Converters.DOUBLE_CONVERTER, min, minInc, max, maxInc);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(excClass, () -> conv.convert(input));
        } else {
            assertEquals(expectedOrException, conv.convert(input));
        }
    }
}

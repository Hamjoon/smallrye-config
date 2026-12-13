package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_minimumValueConverter_Test {

    /**
     * Very small version implementation used only for testing.
     * It parses strings of the form "major.minor.patch" and compares them
     * lexicographically on each numeric component.
     */
    private static final class Version implements Comparable<Version> {

        private final int major;

        private final int minor;

        private final int patch;

        Version(String version) {
            String[] parts = version.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid version format: " + version);
            }
            this.major = Integer.parseInt(parts[0]);
            this.minor = Integer.parseInt(parts[1]);
            this.patch = Integer.parseInt(parts[2]);
        }

        @Override
        public int compareTo(Version o) {
            int cmp = Integer.compare(this.major, o.major);
            if (cmp != 0)
                return cmp;
            cmp = Integer.compare(this.minor, o.minor);
            if (cmp != 0)
                return cmp;
            return Integer.compare(this.patch, o.patch);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof Version))
                return false;
            Version other = (Version) obj;
            return this.major == other.major && this.minor == other.minor && this.patch == other.patch;
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(major, minor, patch);
        }

        @Override
        public String toString() {
            return major + "." + minor + "." + patch;
        }
    }

    private static Stream<Arguments> inclusiveIntegerProvider() {
        return Stream.of(// equal to inclusive minimum
        Arguments.of(10, "10", true), // greater than minimum
        Arguments.of(10, "15", true), // below minimum
        Arguments.of(10, "9", false));
    }

    private static Stream<Arguments> exclusiveIntegerProvider() {
        return Stream.of(// equal to exclusive minimum -> reject
        Arguments.of(10, "10", false), // greater than minimum -> accept
        Arguments.of(10, "11", true));
    }

    private static Stream<Arguments> inclusiveStringProvider() {
        return Stream.of(// equal
        Arguments.of("b", "b", true), // greater
        Arguments.of("b", "c", true), // lower
        Arguments.of("b", "a", false));
    }

    private static Stream<Arguments> exclusiveStringProvider() {
        return Stream.of(// equal -> reject
        Arguments.of("b", "b", false), // greater -> accept
        Arguments.of("b", "c", true));
    }

    private static Stream<Arguments> inclusiveLongProvider() {
        return Stream.of(Arguments.of(10_000_000_000L, "10000000000", true), Arguments.of(10_000_000_000L, "10000000001", true), Arguments.of(10_000_000_000L, "9999999999", false));
    }

    private static Stream<Arguments> exclusiveLongProvider() {
        return Stream.of(Arguments.of(10_000_000_000L, "10000000000", false), Arguments.of(10_000_000_000L, "10000000001", true));
    }

    private static Stream<Arguments> boundaryIntegerProvider() {
        return Stream.of(// inclusive with MAX_VALUE -> the only possible value is accepted
        Arguments.of(Integer.MAX_VALUE, true, String.valueOf(Integer.MAX_VALUE), true), // exclusive with MAX_VALUE -> no value can satisfy the condition
        Arguments.of(Integer.MAX_VALUE, false, String.valueOf(Integer.MAX_VALUE), false));
    }

    /**
     * Verify that a converter created with an inclusive minimum accepts the minimum value
     * and rejects values below it.
     */
    @Test
    void inclusiveMinimumIsAccepted() {
        // Use the built‑in Integer converter as the delegate
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        int minimum = 5;
        boolean inclusive = true;
        Converter<Integer> minConverter = Converters.minimumValueConverter(delegate, minimum, inclusive);
        // Values equal to or greater than the minimum should be converted successfully
        assertEquals(5, minConverter.convert("5"));
        assertEquals(6, minConverter.convert("6"));
        assertEquals(10, minConverter.convert("10"));
        // Values below the minimum must cause an exception
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("4"));
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("-1"));
    }

    /**
     * Verify that a converter created with an exclusive minimum rejects the minimum value
     * itself but accepts larger values.
     */
    @Test
    void exclusiveMinimumIsRejected() {
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        int minimum = 5;
        boolean inclusive = false;
        Converter<Integer> minConverter = Converters.minimumValueConverter(delegate, minimum, inclusive);
        // Minimum value itself must be rejected
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("5"));
        // Values greater than the minimum are accepted
        assertEquals(6, minConverter.convert("6"));
        assertEquals(100, minConverter.convert("100"));
        // Values below the minimum are also rejected
        assertThrows(IllegalArgumentException.class, () -> minConverter.convert("4"));
    }

    /**
     * Verify that the generic overload using a custom comparator works the same way.
     */
    @Test
    void customComparatorWorks() {
        // Comparator that reverses the natural order (so "minimum" becomes a maximum in normal terms)
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        Converter<Integer> delegate = Converters.INTEGER_CONVERTER;
        int limit = 10;
        boolean inclusive = true;
        // Use the overload that accepts a comparator
        Converter<Integer> rangeConverter = Converters.minimumValueConverter(reverse, delegate, limit, inclusive);
        // Because the comparator is reversed, values *greater* than the limit are considered out of range
        // 5 < 10 => allowed
        assertEquals(5, rangeConverter.convert("5"));
        // inclusive => allowed
        assertEquals(10, rangeConverter.convert("10"));
        // Values greater than the limit should be rejected
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("11"));
        assertThrows(IllegalArgumentException.class, () -> rangeConverter.convert("100"));
    }

    // ---------- Integer inclusive ----------
    @ParameterizedTest(name = "[{index}] inclusive Integer min={0}, value={1}")
    @MethodSource("inclusiveIntegerProvider")
    void inclusiveIntegerMinimum(int minimum, String input, boolean expectSuccess) {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, minimum, true);
        if (expectSuccess) {
            assertEquals(Integer.valueOf(input), conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- Integer exclusive ----------
    @ParameterizedTest(name = "[{index}] exclusive Integer min={0}, value={1}")
    @MethodSource("exclusiveIntegerProvider")
    void exclusiveIntegerMinimum(int minimum, String input, boolean expectSuccess) {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, minimum, false);
        if (expectSuccess) {
            assertEquals(Integer.valueOf(input), conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- String inclusive ----------
    @ParameterizedTest(name = "[{index}] inclusive String min=''{0}'', value=''{1}''")
    @MethodSource("inclusiveStringProvider")
    void inclusiveStringMinimum(String minimum, String input, boolean expectSuccess) {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, minimum, true);
        if (expectSuccess) {
            assertEquals(input, conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- String exclusive ----------
    @ParameterizedTest(name = "[{index}] exclusive String min=''{0}'', value=''{1}''")
    @MethodSource("exclusiveStringProvider")
    void exclusiveStringMinimum(String minimum, String input, boolean expectSuccess) {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, minimum, false);
        if (expectSuccess) {
            assertEquals(input, conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- Long inclusive ----------
    @ParameterizedTest(name = "[{index}] inclusive Long min={0}, value={1}")
    @MethodSource("inclusiveLongProvider")
    void inclusiveLongMinimum(long minimum, String input, boolean expectSuccess) {
        Converter<Long> conv = Converters.minimumValueConverter(Converters.LONG_CONVERTER, minimum, true);
        if (expectSuccess) {
            assertEquals(Long.valueOf(input), conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- Long exclusive ----------
    @ParameterizedTest(name = "[{index}] exclusive Long min={0}, value={1}")
    @MethodSource("exclusiveLongProvider")
    void exclusiveLongMinimum(long minimum, String input, boolean expectSuccess) {
        Converter<Long> conv = Converters.minimumValueConverter(Converters.LONG_CONVERTER, minimum, false);
        if (expectSuccess) {
            assertEquals(Long.valueOf(input), conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- Boundary extreme Integer ----------
    @ParameterizedTest(name = "[{index}] extreme Integer min={0}, inclusive={1}, value={2}")
    @MethodSource("boundaryIntegerProvider")
    void boundaryIntegerExtreme(int minimum, boolean inclusive, String input, boolean expectSuccess) {
        Converter<Integer> conv = Converters.minimumValueConverter(Converters.INTEGER_CONVERTER, minimum, inclusive);
        if (expectSuccess) {
            assertEquals(Integer.valueOf(input), conv.convert(input));
        } else {
            assertThrows(IllegalArgumentException.class, () -> conv.convert(input));
        }
    }

    // ---------- Null delegate ----------
    @Test
    void nullDelegateThrowsNPEOnUse() {
        Converter<Integer> conv = Converters.minimumValueConverter(null, 5, true);
        assertThrows(NullPointerException.class, () -> conv.convert("5"));
    }

    // ---------- Null minimum value ----------
    @Test
    void nullMinimumValueThrowsNPEOnUse() {
        Converter<String> conv = Converters.minimumValueConverter(Converters.STRING_CONVERTER, null, true);
        assertThrows(NullPointerException.class, () -> conv.convert("any"));
    }

    // ---------- Delegate conversion error propagation ----------
    @Test
    void delegateConversionErrorIsPropagated() {
        // Mock a converter that always throws NumberFormatException
        @SuppressWarnings("unchecked")
        Converter<Integer> badConverter = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.when(badConverter.convert(org.mockito.Mockito.anyString())).thenThrow(new NumberFormatException("bad number"));
        Converter<Integer> conv = Converters.minimumValueConverter(badConverter, 0, true);
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> conv.convert("not-a-number"));
        assertEquals("bad number", ex.getMessage());
    }

    // ---------- Custom Comparable type ----------
    @Test
    void customComparableInclusiveAcceptsExactMinimum() {
        Converter<Version> delegate = versionString -> new Version(versionString);
        Converter<Version> conv = Converters.minimumValueConverter(delegate, new Version("1.2.0"), true);
        assertEquals(new Version("1.2.0"), conv.convert("1.2.0"));
    }

    @Test
    void customComparableExclusiveRejectsExactMinimum() {
        Converter<Version> delegate = versionString -> new Version(versionString);
        Converter<Version> conv = Converters.minimumValueConverter(delegate, new Version("1.2.0"), false);
        assertThrows(IllegalArgumentException.class, () -> conv.convert("1.2.0"));
    }

    // ---------- Null conversion result handling ----------
    @Test
    void nullReturningDelegateLeadsToNPEDuringRangeCheck() {
        @SuppressWarnings("unchecked")
        Converter<Integer> nullReturning = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.when(nullReturning.convert(org.mockito.Mockito.anyString())).thenReturn(null);
        Converter<Integer> conv = Converters.minimumValueConverter(nullReturning, 5, true);
        // The RangeCheckConverter will try to compare null with the minimum and throw NPE
        assertThrows(NullPointerException.class, () -> conv.convert("any"));
    }
}

package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_3_Test {

    /* ---------------------------------------------------------------------- */
    private static int[] region(String whole, String sub) {
        int offset = whole.indexOf(sub);
        if (offset < 0) {
            throw new IllegalArgumentException("Sub‑string not found in whole string");
        }
        return new int[] { offset, sub.length() };
    }

    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(// Equality Scenarios
        arguments("Full strings are identical", "config.value", 0, 12, "config.value", 0, 12, true), arguments("Sub‑strings \"XYZ\" from both strings are equal", "abcXYZdef", 3, 3, "123XYZ456", 3, 3, true), arguments("Numeric strings are considered equal (numeric normalization)", "001", 0, 3, "1", 0, 1, true), arguments("Both substrings empty – should be equal", "anyString", 5, 0, "otherString", 3, 0, true), arguments("Case‑sensitive mismatch – should be false", "Config.Value", 0, 12, "config.value", 0, 12, false), arguments("Numeric normalization – leading zeros ignored", "0000", 0, 4, "0", 0, 1, true), arguments("Numeric values differ – should be false", "0012", 0, 4, "13", 0, 2, false), arguments("Identical mixed alphanumeric substrings", "123abc", 0, 6, "123abc", 0, 6, true), arguments("Different numeric part in mixed alphanumeric – false", "123abc", 0, 6, "124abc", 0, 6, false), // Symmetry Verification
        arguments("Symmetry – same substring extracted from different offsets", "prefix-XYZ-suffix", 7, 3, "XYZ", 0, 3, true), // Both Empty Strings
        arguments("Both strings empty", "", 0, 0, "", 0, 0, true));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Error Handling – null first argument
        arguments("Null first string – NPE", null, 0, 3, "abc", 0, 3, NullPointerException.class), // Error Handling – offset beyond length
        arguments("Offset beyond length – StringIndexOutOfBoundsException", "abc", 5, 1, "xyz", 0, 3, StringIndexOutOfBoundsException.class), // Invalid Parameters – negative offset
        arguments("Negative offset – StringIndexOutOfBoundsException", "abc", -1, 2, "ab", 0, 2, StringIndexOutOfBoundsException.class), // Invalid Parameters – null second argument
        arguments("Null second string – NPE", "abc", 0, 3, null, 0, 3, NullPointerException.class), // Additional Error Handling – negative length
        arguments("Negative length – StringIndexOutOfBoundsException", "abcd", 1, -2, "efgh", 0, 4, StringIndexOutOfBoundsException.class), // Additional Error Handling – offset+len exceeds length (first string)
        arguments("Offset+len exceeds first string length – StringIndexOutOfBoundsException", "abcd", 2, 3, "wxyz", 0, 4, StringIndexOutOfBoundsException.class), // Additional Error Handling – offset+len exceeds second string length
        arguments("Offset+len exceeds second string length – StringIndexOutOfBoundsException", "mnop", 0, 4, "qrst", 3, 2, StringIndexOutOfBoundsException.class), // Additional Error Handling – both strings null
        arguments("Both strings null – NPE", null, 0, 0, null, 0, 0, NullPointerException.class));
    }

    @Test
    void exactMatchWholeStrings() {
        // "abc" vs "abc"
        assertTrue(PropertyName.equals("abc", 0, 3, "abc", 0, 3));
        // Different strings must not match
        assertFalse(PropertyName.equals("abc", 0, 3, "abd", 0, 3));
    }

    @Test
    void starMatchesAnySegment() {
        // "foo.bar.baz" region "bar.baz" matches "*" (single segment)
        int[] left = region("foo.bar.baz", "bar.baz");
        assertTrue(PropertyName.equals("foo.bar.baz", left[0], left[1], "*", 0, 1));
        // "foo.bar.baz" region "bar" matches "*" when comparing the middle segment only
        int[] leftBar = region("foo.bar.baz", "bar");
        assertTrue(PropertyName.equals("foo.bar.baz", leftBar[0], leftBar[1], "*", 0, 1));
    }

    @Test
    void quotedSegmentMatchesStar() {
        // Quoted segment "bar.baz" should be treated as a single segment.
        String name = "foo.\"bar.baz\".qux";
        String other = "foo.*.qux";
        // region covering the quoted part (including the quotes)
        int[] quoted = region(name, "\"bar.baz\"");
        // region covering the star in the other string
        int[] star = region(other, "*");
        assertTrue(PropertyName.equals(name, quoted[0], quoted[1], other, star[0], star[1]));
    }

    @Test
    void arrayIndexStarMatchesAnyNumber() {
        // "foo[10]" should match "foo[*]" for the index part.
        String name = "foo[10]";
        String other = "foo[*]";
        // region for the index part (including brackets)
        int[] idxName = region(name, "[10]");
        int[] idxOther = region(other, "[*]");
        assertTrue(PropertyName.equals(name, idxName[0], idxName[1], other, idxOther[0], idxOther[1]));
    }

    @Test
    void mixedStarAndExactSegments() {
        // "foo.bar[0].baz" should match "foo.*[0].baz"
        String name = "foo.bar[0].baz";
        String other = "foo.*[0].baz";
        // region covering "bar" in the first string
        int[] bar = region(name, "bar");
        // region covering "*" in the second string
        int[] star = region(other, "*");
        // The surrounding parts are identical, only the middle segment differs.
        assertTrue(PropertyName.equals(name, bar[0], bar[1], other, star[0], star[1]));
    }

    @Test
    void negativeCasesWhenStarCannotMatch() {
        // Star cannot match across a dot – it matches a single segment only.
        // "foo.bar.baz" region "bar.baz" should NOT match "*"
        int[] region = region("foo.bar.baz", "bar.baz");
        assertFalse(PropertyName.equals("foo.bar.baz", region[0], region[1], "*", 0, 1));
        // Numeric index does not match a non‑numeric literal
        assertFalse(PropertyName.equals("foo[10]", 3, 4, "foo[abc]", 3, 4));
    }

    /**
     * Successful equality/inequality scenarios where the method is expected
     * to return a boolean value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessCases")
    void testSuccessScenarios(String description, String name, int offset, int len, String other, int ooffset, int olen, boolean expected) {
        boolean result = PropertyName.equals(name, offset, len, other, ooffset, olen);
        assertEquals(expected, result, () -> String.format("Failed case: %s – expected %s but got %s", description, expected, result));
    }

    /**
     * Scenarios that are expected to throw an exception (e.g. NPE,
     * StringIndexOutOfBoundsException). The test verifies that the correct
     * exception type is thrown.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionCases")
    void testExceptionScenarios(String description, String name, int offset, int len, String other, int ooffset, int olen, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> PropertyName.equals(name, offset, len, other, ooffset, olen), () -> "Expected exception " + exceptionClass.getSimpleName() + " for case: " + description);
    }
}

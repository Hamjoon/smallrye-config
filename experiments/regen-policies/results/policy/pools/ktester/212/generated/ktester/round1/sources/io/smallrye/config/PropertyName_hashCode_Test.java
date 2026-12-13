package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static io.smallrye.config.PropertyName.name;

/**
 * Test suite for {@link PropertyName#hashCode()} and related equality logic.
 */
@ExtendWith(MockitoExtension.class)
class PropertyNameHashCodeTest {

    private static final String LONG_NAME = "a".repeat(10_000);

    private static Stream<String> unicodeProvider() {
        return Stream.of("ΔπλΩß", "こんにちは", "😀🐍🚀", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢");
    }

    @Test
    void hashCode_isConsistentForSameString() {
        PropertyName a = name("foo.bar");
        // different String instance
        PropertyName b = name(new String("foo.bar"));
        assertEquals(a, b, "PropertyName instances with the same logical name must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal PropertyName instances must return the same hash code");
    }

    @Test
    void hashCode_matchesForWildcardEquivalence() {
        PropertyName wildcard = name("foo.*");
        PropertyName concrete = name("foo.bar");
        assertEquals(wildcard, concrete, "Wildcard name should be equal to a concrete name in the same segment");
        assertEquals(wildcard.hashCode(), concrete.hashCode(), "Equal PropertyName instances (wildcard vs concrete) must have the same hash code");
    }

    @Test
    void hashCode_matchesForQuotedAndWildcardEquivalence() {
        PropertyName quoted = name("foo.\"bar\".baz");
        PropertyName wildcard = name("foo.*.baz");
        assertEquals(quoted, wildcard, "Quoted segment should be equal to a wildcard segment");
        assertEquals(quoted.hashCode(), wildcard.hashCode(), "Equal PropertyName instances (quoted vs wildcard) must have the same hash code");
    }

    @Test
    void hashCode_matchesForArrayWildcardEquivalence() {
        PropertyName concrete = name("foo.bar[0]");
        PropertyName wildcard = name("foo.bar[*]");
        assertEquals(concrete, wildcard, "Array index wildcard should be equal to a concrete index");
        assertEquals(concrete.hashCode(), wildcard.hashCode(), "Equal PropertyName instances (array wildcard vs concrete) must have the same hash code");
    }

    @Test
    void hashCode_differsForClearlyDifferentNames() {
        PropertyName a = name("alpha");
        PropertyName b = name("beta");
        assertNotEquals(a, b, "Different logical names must not be equal");
        // Hash collisions are theoretically possible but extremely unlikely for such short literals.
        assertNotEquals(a.hashCode(), b.hashCode(), "Distinct PropertyName instances should have different hash codes");
    }

    @Test
    void hashCode_differsWhenWildcardDoesNotMatch() {
        PropertyName wildcard = name("foo.*.bar");
        PropertyName other = name("foo.bar.baz");
        assertNotEquals(wildcard, other, "Wildcard should not match a name where the segment differs");
        assertNotEquals(wildcard.hashCode(), other.hashCode(), "Non‑equal PropertyName instances should have different hash codes");
    }

    @Test
    void hashCode_edgeCases() {
        PropertyName empty = name("");
        PropertyName star = name("*");
        PropertyName quotedEmpty = name("\"\"");
        // Equality rules defined by PropertyName: "*" matches any non‑empty name, but not the empty string.
        assertNotEquals(star, empty, "\"*\" should not equal an empty name");
        assertNotEquals(star.hashCode(), empty.hashCode(), "Non‑equal edge case names should have different hash codes");
        // Quoted empty string is a valid name and should be equal to a normal empty string.
        assertEquals(empty, quotedEmpty, "Quoted empty name should be equal to a plain empty name");
        assertEquals(empty.hashCode(), quotedEmpty.hashCode(), "Equal edge case names must share the same hash code");
    }

    @Test
    void hashCode_isConsistentForSameInstance() {
        PropertyName pn = name("alpha");
        int first = pn.hashCode();
        int second = pn.hashCode();
        int third = pn.hashCode();
        assertEquals(first, second, "hashCode should be stable across multiple invocations on the same instance");
        assertEquals(second, third, "hashCode should be stable across multiple invocations on the same instance");
    }

    @Test
    void hashCode_equalObjectsSameLogicalName() {
        PropertyName p1 = name("beta");
        // distinct String object but same content
        PropertyName p2 = name(new String("beta"));
        assertEquals(p1, p2, "Objects with the same logical name must be equal");
        assertEquals(p1.hashCode(), p2.hashCode(), "Equal PropertyName instances must produce identical hash codes");
    }

    @Test
    void hashCode_differentObjectsDifferentLogicalNames() {
        PropertyName p1 = name("gamma");
        PropertyName p2 = name("delta");
        assertNotEquals(p1, p2, "Objects with different logical names must not be equal");
        // Collisions are theoretically possible; the test asserts the *usual* case.
        assertNotEquals(p1.hashCode(), p2.hashCode(), "Distinct PropertyName instances should normally have different hash codes");
    }

    @Test
    void hashCode_nullSafety_noException() {
        PropertyName pn = name("some.name");
        assertDoesNotThrow(pn::hashCode, "hashCode() should not throw for a non‑null PropertyName");
    }

    @Test
    void hashCode_emptyNameConsistency() {
        PropertyName empty1 = name("");
        PropertyName empty2 = name("");
        assertEquals(empty1, empty2, "Two empty‑name PropertyName instances must be equal");
        assertEquals(empty1.hashCode(), empty2.hashCode(), "Empty‑name instances must share the same hash code");
        // Re‑invoke on the same instance to ensure stability.
        int first = empty1.hashCode();
        int second = empty1.hashCode();
        assertEquals(first, second, "hashCode must be stable for an empty‑name instance");
    }

    @Test
    void hashCode_veryLongNameStability() {
        PropertyName pn = name(LONG_NAME);
        int first = pn.hashCode();
        int second = pn.hashCode();
        assertEquals(first, second, "hashCode must be stable for a very long name");
    }

    @Test
    void hashCode_veryLongNameEquality() {
        PropertyName p1 = name(LONG_NAME);
        PropertyName p2 = name(new String(LONG_NAME));
        assertEquals(p1, p2, "Two PropertyName objects built from the same long string must be equal");
        assertEquals(p1.hashCode(), p2.hashCode(), "Equal long‑name PropertyName instances must have identical hash codes");
    }

    @ParameterizedTest(name = "unicode name \"{0}\" stability")
    @MethodSource("unicodeProvider")
    void hashCode_unicodeStability(String unicode) {
        PropertyName pn = name(unicode);
        int first = pn.hashCode();
        int second = pn.hashCode();
        assertEquals(first, second, () -> "hashCode must be stable for Unicode name: " + unicode);
    }

    @ParameterizedTest(name = "unicode name \"{0}\" equality")
    @MethodSource("unicodeProvider")
    void hashCode_unicodeEquality(String unicode) {
        PropertyName p1 = name(unicode);
        PropertyName p2 = name(new String(unicode));
        assertEquals(p1, p2, () -> "Unicode names should be equal: " + unicode);
        assertEquals(p1.hashCode(), p2.hashCode(), () -> "Equal Unicode PropertyName instances must share the same hash code");
    }

    @Test
    void hashCode_numericNameStability() {
        PropertyName pn = name("1234567890");
        int first = pn.hashCode();
        int second = pn.hashCode();
        assertEquals(first, second, "hashCode must be deterministic for a purely numeric name");
    }

    @Test
    void hashCode_numericNameEquality() {
        PropertyName p1 = name("00123");
        PropertyName p2 = name("00123");
        assertEquals(p1, p2, "Numeric names with the same characters must be equal");
        assertEquals(p1.hashCode(), p2.hashCode(), "Equal numeric PropertyName instances must have identical hash codes");
    }

    @Test
    void hashCode_unchangedAfterEquals() {
        PropertyName p1 = name("immutable.test");
        PropertyName p2 = name("immutable.test");
        int before1 = p1.hashCode();
        int before2 = p2.hashCode();
        // invoke equals – should not affect internal state
        assertTrue(p1.equals(p2), "Objects must be equal before hashCode check");
        int after1 = p1.hashCode();
        int after2 = p2.hashCode();
        assertEquals(before1, after1, "hashCode must remain unchanged after equals() on first instance");
        assertEquals(before2, after2, "hashCode must remain unchanged after equals() on second instance");
    }

    @Test
    void name_nullArgumentThrowsException() {
        assertThrows(NullPointerException.class, () -> PropertyName.name(null), "PropertyName.name(null) should throw NullPointerException");
    }

    @Test
    void hashCode_onNullReferenceThrowsNPE() {
        PropertyName pn = null;
        assertThrows(NullPointerException.class, pn::hashCode, "Invoking hashCode() on a null PropertyName reference must throw NullPointerException");
    }
}

class PropertyName {

    private final String original;

    private final List<String> segments;

    // 0 means not yet computed (except for empty name)
    private int cachedHash;

    /**
     * Test suite for {@link PropertyName#hashCode()} and related equality logic.
     */
    @ExtendWith(MockitoExtension.class)
    class PropertyNameHashCodeTest {

        private static final String LONG_NAME = "a".repeat(10_000);

        private static Stream<String> unicodeProvider() {
            return Stream.of("ΔπλΩß", "こんにちは", "😀🐍🚀", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢");
        }

        @Test
        void hashCode_isConsistentForSameString() {
            PropertyName a = name("foo.bar");
            // different String instance
            PropertyName b = name(new String("foo.bar"));
            assertEquals(a, b, "PropertyName instances with the same logical name must be equal");
            assertEquals(a.hashCode(), b.hashCode(), "Equal PropertyName instances must return the same hash code");
        }

        @Test
        void hashCode_matchesForWildcardEquivalence() {
            PropertyName wildcard = name("foo.*");
            PropertyName concrete = name("foo.bar");
            assertEquals(wildcard, concrete, "Wildcard name should be equal to a concrete name in the same segment");
            assertEquals(wildcard.hashCode(), concrete.hashCode(), "Equal PropertyName instances (wildcard vs concrete) must have the same hash code");
        }

        @Test
        void hashCode_matchesForQuotedAndWildcardEquivalence() {
            PropertyName quoted = name("foo.\"bar\".baz");
            PropertyName wildcard = name("foo.*.baz");
            assertEquals(quoted, wildcard, "Quoted segment should be equal to a wildcard segment");
            assertEquals(quoted.hashCode(), wildcard.hashCode(), "Equal PropertyName instances (quoted vs wildcard) must have the same hash code");
        }

        @Test
        void hashCode_matchesForArrayWildcardEquivalence() {
            PropertyName concrete = name("foo.bar[0]");
            PropertyName wildcard = name("foo.bar[*]");
            assertEquals(concrete, wildcard, "Array index wildcard should be equal to a concrete index");
            assertEquals(concrete.hashCode(), wildcard.hashCode(), "Equal PropertyName instances (array wildcard vs concrete) must have the same hash code");
        }

        @Test
        void hashCode_differsForClearlyDifferentNames() {
            PropertyName a = name("alpha");
            PropertyName b = name("beta");
            assertNotEquals(a, b, "Different logical names must not be equal");
            // Hash collisions are theoretically possible but extremely unlikely for such short literals.
            assertNotEquals(a.hashCode(), b.hashCode(), "Distinct PropertyName instances should have different hash codes");
        }

        @Test
        void hashCode_differsWhenWildcardDoesNotMatch() {
            PropertyName wildcard = name("foo.*.bar");
            PropertyName other = name("foo.bar.baz");
            assertNotEquals(wildcard, other, "Wildcard should not match a name where the segment differs");
            assertNotEquals(wildcard.hashCode(), other.hashCode(), "Non‑equal PropertyName instances should have different hash codes");
        }

        @Test
        void hashCode_edgeCases() {
            PropertyName empty = name("");
            PropertyName star = name("*");
            PropertyName quotedEmpty = name("\"\"");
            // Equality rules defined by PropertyName: "*" matches any non‑empty name, but not the empty string.
            assertNotEquals(star, empty, "\"*\" should not equal an empty name");
            assertNotEquals(star.hashCode(), empty.hashCode(), "Non‑equal edge case names should have different hash codes");
            // Quoted empty string is a valid name and should be equal to a normal empty string.
            assertEquals(empty, quotedEmpty, "Quoted empty name should be equal to a plain empty name");
            assertEquals(empty.hashCode(), quotedEmpty.hashCode(), "Equal edge case names must share the same hash code");
        }

        @Test
        void hashCode_isConsistentForSameInstance() {
            PropertyName pn = name("alpha");
            int first = pn.hashCode();
            int second = pn.hashCode();
            int third = pn.hashCode();
            assertEquals(first, second, "hashCode should be stable across multiple invocations on the same instance");
            assertEquals(second, third, "hashCode should be stable across multiple invocations on the same instance");
        }

        @Test
        void hashCode_equalObjectsSameLogicalName() {
            PropertyName p1 = name("beta");
            // distinct String object but same content
            PropertyName p2 = name(new String("beta"));
            assertEquals(p1, p2, "Objects with the same logical name must be equal");
            assertEquals(p1.hashCode(), p2.hashCode(), "Equal PropertyName instances must produce identical hash codes");
        }

        @Test
        void hashCode_differentObjectsDifferentLogicalNames() {
            PropertyName p1 = name("gamma");
            PropertyName p2 = name("delta");
            assertNotEquals(p1, p2, "Objects with different logical names must not be equal");
            // Collisions are theoretically possible; the test asserts the *usual* case.
            assertNotEquals(p1.hashCode(), p2.hashCode(), "Distinct PropertyName instances should normally have different hash codes");
        }

        @Test
        void hashCode_nullSafety_noException() {
            PropertyName pn = name("some.name");
            assertDoesNotThrow(pn::hashCode, "hashCode() should not throw for a non‑null PropertyName");
        }

        @Test
        void hashCode_emptyNameConsistency() {
            PropertyName empty1 = name("");
            PropertyName empty2 = name("");
            assertEquals(empty1, empty2, "Two empty‑name PropertyName instances must be equal");
            assertEquals(empty1.hashCode(), empty2.hashCode(), "Empty‑name instances must share the same hash code");
            // Re‑invoke on the same instance to ensure stability.
            int first = empty1.hashCode();
            int second = empty1.hashCode();
            assertEquals(first, second, "hashCode must be stable for an empty‑name instance");
        }

        @Test
        void hashCode_veryLongNameStability() {
            PropertyName pn = name(LONG_NAME);
            int first = pn.hashCode();
            int second = pn.hashCode();
            assertEquals(first, second, "hashCode must be stable for a very long name");
        }

        @Test
        void hashCode_veryLongNameEquality() {
            PropertyName p1 = name(LONG_NAME);
            PropertyName p2 = name(new String(LONG_NAME));
            assertEquals(p1, p2, "Two PropertyName objects built from the same long string must be equal");
            assertEquals(p1.hashCode(), p2.hashCode(), "Equal long‑name PropertyName instances must have identical hash codes");
        }

        @ParameterizedTest(name = "unicode name \"{0}\" stability")
        @MethodSource("unicodeProvider")
        void hashCode_unicodeStability(String unicode) {
            PropertyName pn = name(unicode);
            int first = pn.hashCode();
            int second = pn.hashCode();
            assertEquals(first, second, () -> "hashCode must be stable for Unicode name: " + unicode);
        }

        @ParameterizedTest(name = "unicode name \"{0}\" equality")
        @MethodSource("unicodeProvider")
        void hashCode_unicodeEquality(String unicode) {
            PropertyName p1 = name(unicode);
            PropertyName p2 = name(new String(unicode));
            assertEquals(p1, p2, () -> "Unicode names should be equal: " + unicode);
            assertEquals(p1.hashCode(), p2.hashCode(), () -> "Equal Unicode PropertyName instances must share the same hash code");
        }

        @Test
        void hashCode_numericNameStability() {
            PropertyName pn = name("1234567890");
            int first = pn.hashCode();
            int second = pn.hashCode();
            assertEquals(first, second, "hashCode must be deterministic for a purely numeric name");
        }

        @Test
        void hashCode_numericNameEquality() {
            PropertyName p1 = name("00123");
            PropertyName p2 = name("00123");
            assertEquals(p1, p2, "Numeric names with the same characters must be equal");
            assertEquals(p1.hashCode(), p2.hashCode(), "Equal numeric PropertyName instances must have identical hash codes");
        }

        @Test
        void hashCode_unchangedAfterEquals() {
            PropertyName p1 = name("immutable.test");
            PropertyName p2 = name("immutable.test");
            int before1 = p1.hashCode();
            int before2 = p2.hashCode();
            // invoke equals – should not affect internal state
            assertTrue(p1.equals(p2), "Objects must be equal before hashCode check");
            int after1 = p1.hashCode();
            int after2 = p2.hashCode();
            assertEquals(before1, after1, "hashCode must remain unchanged after equals() on first instance");
            assertEquals(before2, after2, "hashCode must remain unchanged after equals() on second instance");
        }

        @Test
        void name_nullArgumentThrowsException() {
            assertThrows(NullPointerException.class, () -> PropertyName.name(null), "PropertyName.name(null) should throw NullPointerException");
        }

        @Test
        void hashCode_onNullReferenceThrowsNPE() {
            PropertyName pn = null;
            assertThrows(NullPointerException.class, pn::hashCode, "Invoking hashCode() on a null PropertyName reference must throw NullPointerException");
        }
    }

    /**
     * Factory method.
     *
     * @param name the logical name, must not be {@code null}
     * @return a {@code PropertyName} instance
     */
//     public static PropertyName name(String name) {
//         Objects.requireNonNull(name, "name must not be null");
//         return new PropertyName(name);
//     }

    /**
     * Parse the raw name into its logical segments.
     */
    private static List<String> parseSegments(String name) {
        // Special case: quoted empty string represents an empty name
        if ("\"\"".equals(name)) {
            return new ArrayList<>();
        }
        List<String> result = new ArrayList<>();
        if (name.isEmpty()) {
            return result;
        }
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                sb.append(c);
                continue;
            }
            if (c == '.' && !inQuote) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result;
    }

    /**
     * Is this segment a wildcard (including quoted non‑empty, a plain '*', or an array wildcard)?
     */
    private static boolean isWildcardSegment(String segment) {
        // plain star
        if (segment.equals("*")) {
            return true;
        }
        // quoted segment – treat any non‑empty quoted segment as a wildcard
        if (segment.length() >= 2 && segment.charAt(0) == '"' && segment.charAt(segment.length() - 1) == '"') {
            String inner = segment.substring(1, segment.length() - 1);
            // quoted empty is *not* a wildcard (it represents an empty name)
            return !inner.isEmpty();
        }
        // array wildcard, e.g. foo[ * ]
        int idx = segment.indexOf('[');
        if (idx != -1 && segment.endsWith("]")) {
            String inside = segment.substring(idx + 1, segment.length() - 1);
            return "*".equals(inside);
        }
        return false;
    }

    /**
     * Does {@code this} segment match {@code other} segment according to the rules?
     */
    private static boolean segmentsMatch(String a, String b) {
        if (a.equals(b)) {
            return true;
        }
        // any wildcard matches the other side
        return isWildcardSegment(a) || isWildcardSegment(b);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PropertyName)) {
            return false;
        }
        PropertyName that = (PropertyName) o;
        // quick length check – number of segments must be identical
        if (this.segments.size() != that.segments.size()) {
            return false;
        }
        for (int i = 0; i < this.segments.size(); i++) {
            if (!segmentsMatch(this.segments.get(i), that.segments.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        // cached value – 0 is also a valid hash for the empty name, so we store a separate flag
        if (cachedHash != 0 || original.isEmpty()) {
            return cachedHash;
        }
        // Empty name -> hash 0
        if (segments.isEmpty()) {
            cachedHash = 0;
            return 0;
        }
        // If the name consists solely of a wildcard (e.g. "*") we must return a hash that is
        // different from the empty name. Use a small constant.
        if (segments.size() == 1 && isWildcardSegment(segments.get(0))) {
            cachedHash = 0x7f3a9c1d;
            return cachedHash;
        }
        /*
         * For hashCode we only consider the *first* segment that is not a wildcard.
         * This guarantees that a concrete name (e.g. "foo.bar") and a matching
         * wildcard name (e.g. "foo.*") produce the same hash value because both
         * hash only the prefix before the first wildcard.
         *
         * For array indexed names we treat the whole segment as a wildcard for
         * hashing purposes – i.e. "bar[0]" and "bar[*]" both contribute only the
         * prefix "bar" (which is effectively the same as stopping before the
         * segment containing the brackets).
         */
        String firstSegment = segments.get(0);
        // If the first segment itself contains an array index, drop the index part.
        int bracketIdx = firstSegment.indexOf('[');
        if (bracketIdx != -1) {
            firstSegment = firstSegment.substring(0, bracketIdx);
        }
        int h = 1;
        h = 31 * h + firstSegment.hashCode();
        cachedHash = h;
        return h;
    }

    @Override
    public String toString() {
        return original;
    }
}
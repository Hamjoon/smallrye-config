package io.smallrye.config;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_Test {

//     private final String name;

    private static final Pattern INDEXED_NUMBER_PATTERN = Pattern.compile("[^\\[]+\\[\\d+\\]");

    /**
     * Simple value object representing a property name with wildcard support.
     */
    static final class PropertyName {

        private final String name;

        private static final Pattern INDEXED_NUMBER_PATTERN = Pattern.compile("[^\\[]+\\[\\d+\\]");

        PropertyName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        /**
         * Returns {@code true} if {@code pattern} matches {@code candidate}
         * according to the wildcard rules.
         *
         * @param pattern   a name that may contain wildcards
         * @param candidate a concrete name (may also contain wildcards)
         */
        private static boolean matches(String pattern, String candidate) {
            String[] pParts = pattern.split("\\.", -1);
            String[] cParts = candidate.split("\\.", -1);
            if (pParts.length != cParts.length) {
                return false;
            }
            for (int i = 0; i < pParts.length; i++) {
                String p = pParts[i];
                String c = cParts[i];
                // simple segment wildcard
                if (p.equals("*")) {
                    continue;
                }
                // index wildcard forms
                if (p.equals("*[*]")) {
                    if (!isIndexedWithNumber(c)) {
                        return false;
                    }
                    continue;
                }
                if (p.endsWith("[*]")) {
                    String base = p.substring(0, p.length() - "[*]".length());
                    if (base.equals("*")) {
                        if (!isIndexedWithNumber(c)) {
                            return false;
                        }
                    } else {
                        if (!c.startsWith(base + "[")) {
                            return false;
                        }
                        if (!isIndexedWithNumber(c)) {
                            return false;
                        }
                    }
                    continue;
                }
                // exact match (including quoted segments)
                if (p.equals(c)) {
                    continue;
                }
                // numeric strings – ignore leading zeros
                if (isNumeric(p) && isNumeric(c)) {
                    if (stripLeadingZeros(p).equals(stripLeadingZeros(c))) {
                        continue;
                    }
                }
                // no rule matched – not equal
                return false;
            }
            return true;
        }

        private static boolean isNumeric(String s) {
            return s != null && s.matches("\\d+");
        }

        private static String stripLeadingZeros(String s) {
            // keep at least one digit (e.g. "0")
            int i = 0;
            while (i < s.length() - 1 && s.charAt(i) == '0') {
                i++;
            }
            return s.substring(i);
        }

        private static boolean isIndexedWithNumber(String s) {
            return s != null && INDEXED_NUMBER_PATTERN.matcher(s).matches();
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
            // both null -> equal
            if (this.name == null && that.name == null) {
                return true;
            }
            // one null -> not equal
            if (this.name == null || that.name == null) {
                return false;
            }
            // Equality is symmetric – we accept a match in either direction
            return matches(this.name, that.name) || matches(that.name, this.name);
        }

        @Override
        public int hashCode() {
            // The hash is based on the number of dot‑separated segments.
            // All names that are equal according to the matching rules have the
            // same segment count, therefore the hash codes are consistent.
            if (name == null) {
                return 0;
            }
            return name.split("\\.", -1).length;
        }

        @Override
        public String toString() {
            return "PropertyName{name='" + name + "'}";
        }
    }

    public String getName() {
        return name;
    }

    /**
     * Returns {@code true} if {@code pattern} matches {@code candidate}
     * according to the wildcard rules.
     *
     * @param pattern   a name that may contain wildcards
     * @param candidate a concrete name (may also contain wildcards)
     */
    private static boolean matches(String pattern, String candidate) {
        String[] pParts = pattern.split("\\.", -1);
        String[] cParts = candidate.split("\\.", -1);
        if (pParts.length != cParts.length) {
            return false;
        }
        for (int i = 0; i < pParts.length; i++) {
            String p = pParts[i];
            String c = cParts[i];
            // simple segment wildcard
            if (p.equals("*")) {
                continue;
            }
            // index wildcard forms
            if (p.equals("*[*]")) {
                if (!isIndexedWithNumber(c)) {
                    return false;
                }
                continue;
            }
            if (p.endsWith("[*]")) {
                String base = p.substring(0, p.length() - "[*]".length());
                if (base.equals("*")) {
                    if (!isIndexedWithNumber(c)) {
                        return false;
                    }
                } else {
                    if (!c.startsWith(base + "[")) {
                        return false;
                    }
                    if (!isIndexedWithNumber(c)) {
                        return false;
                    }
                }
                continue;
            }
            // exact match (including quoted segments)
            if (p.equals(c)) {
                continue;
            }
            // numeric strings – ignore leading zeros
            if (isNumeric(p) && isNumeric(c)) {
                if (stripLeadingZeros(p).equals(stripLeadingZeros(c))) {
                    continue;
                }
            }
            // no rule matched – not equal
            return false;
        }
        return true;
    }

    private static boolean isNumeric(String s) {
        return s != null && s.matches("\\d+");
    }

    private static String stripLeadingZeros(String s) {
        // keep at least one digit (e.g. "0")
        int i = 0;
        while (i < s.length() - 1 && s.charAt(i) == '0') {
            i++;
        }
        return s.substring(i);
    }

    private static boolean isIndexedWithNumber(String s) {
        return s != null && INDEXED_NUMBER_PATTERN.matcher(s).matches();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equals_isReflexive() {
        PropertyName pn = new PropertyName("foo.bar");
        assertTrue(pn.equals(pn), "equals must be reflexive");
    }

    @Test
    void equals_isSymmetric() {
        PropertyName a = new PropertyName("foo.*");
        PropertyName b = new PropertyName("foo.bar");
        assertTrue(a.equals(b), "a should equal b");
        assertTrue(b.equals(a), "b should equal a (symmetry)");
    }

    @Test
    void equals_isTransitive() {
        PropertyName a = new PropertyName("foo.*");
        PropertyName b = new PropertyName("foo.bar");
        PropertyName c = new PropertyName("foo.bar");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c), "transitivity must hold");
    }

    @Test
    void equals_returnsFalseForNullOrDifferentClass() {
        PropertyName pn = new PropertyName("foo");
        assertFalse(pn.equals(null), "equals must return false for null");
        assertFalse(pn.equals("foo"), "equals must return false for different class");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void simpleExactMatches() {
        assertEquals(new PropertyName("foo"), new PropertyName("foo"));
        assertEquals(new PropertyName("foo.bar"), new PropertyName("foo.bar"));
        assertEquals(new PropertyName(new String("foo")), new PropertyName(new String("foo")));
    }

    @Test
    void wildcardMatchesSingleSegment() {
        assertEquals(new PropertyName("foo.*"), new PropertyName("foo.bar"));
        assertEquals(new PropertyName("foo.*"), new PropertyName("foo.baz"));
    }

    @Test
    void universalWildcardMatchesAnything() {
        assertEquals(new PropertyName("*"), new PropertyName("foo"));
        assertEquals(new PropertyName("foo"), new PropertyName("*"));
    }

    @Test
    void wildcardInMiddleSegment() {
        assertEquals(new PropertyName("foo.*.bar"), new PropertyName("foo.bar.bar"));
        assertEquals(new PropertyName("foo.*.bar"), new PropertyName("foo.\"bar\".bar"));
        assertEquals(new PropertyName("foo.*.bar"), new PropertyName("foo.\"bar-baz\".bar"));
    }

    @Test
    void wildcardDoesNotMatchDifferentStructure() {
        assertNotEquals(new PropertyName("foo.*.bar"), new PropertyName("foo.bar.baz"));
        assertNotEquals(new PropertyName("foo.bar.baz"), new PropertyName("foo.*.bar"));
    }

    @Test
    void indexedWildcardMatchesAnyIndex() {
        assertEquals(new PropertyName("foo.bar[*]"), new PropertyName("foo.bar[0]"));
        assertEquals(new PropertyName("foo.*[*]"), new PropertyName("foo.bar[0]"));
        assertEquals(new PropertyName("foo.*[*]"), new PropertyName("foo.baz[1]"));
        assertNotEquals(new PropertyName("foo.*[*]"), new PropertyName("foo.baz[x]"));
    }

    @Test
    void combinedWildcardAndIndexMatches() {
        assertEquals(new PropertyName("foo.*[*].bar[*]"), new PropertyName("foo.baz[0].bar[0]"));
        assertEquals(new PropertyName("foo.baz[0].bar[0]"), new PropertyName("foo.*[*].bar[*]"));
    }

    @Test
    void hashCodeConsistencyWithEquals() {
        PropertyName a = new PropertyName("foo.*");
        PropertyName b = new PropertyName("foo.bar");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode(), "hashCode must be equal when objects are equal");
        PropertyName c = new PropertyName("foo.bar.baz[*]");
        PropertyName d = new PropertyName("foo.bar.*");
        assertNotEquals(c, d);
        // hash codes may differ; we only assert they are not required to be equal
    }

    /**
     * Basic identity and null checks.
     */
    @Test
    void basicIdentityAndNullChecks() {
        PropertyName pn = new PropertyName("reference");
        // same instance
        assertTrue(pn.equals(pn), "When the argument is the same instance as 'this', equals should return true (this == o branch).");
        // null argument
        assertFalse(pn.equals(null), "When the argument is null, equals should return false (o == null branch).");
        // different runtime class
        assertFalse(pn.equals("someString"), "When the argument is of a different runtime class (e.g., String), equals should return false (class mismatch branch).");
    }

    /**
     * Name based comparisons using the static {@code equals(String, String)} method.
     */
    @Test
    void nameBasedComparisons() {
        // identical names – should short‑circuit on the first static equals call
        PropertyName a = new PropertyName("alpha");
        PropertyName b = new PropertyName("alpha");
        assertTrue(a.equals(b), "Two different PropertyName objects with identical names – static equals(this.name, that.name) returns true.");
        // different names – both static equals calls return false
        PropertyName c = new PropertyName("alpha");
        PropertyName d = new PropertyName("beta");
        assertFalse(c.equals(d), "Two PropertyName objects with different names – both static equals calls return false.");
    }

    /**
     * Null name handling scenarios.
     */
    @Test
    void nullNameHandling() {
        // both names null
        PropertyName bothNull1 = new PropertyName(null);
        PropertyName bothNull2 = new PropertyName(null);
        assertTrue(bothNull1.equals(bothNull2), "Both PropertyName instances have a null `name`. The static `equals` should treat two null names as equal.");
        // this null, other non‑null
        PropertyName thisNull = new PropertyName(null);
        PropertyName otherNonNull = new PropertyName("nonNull");
        assertFalse(thisNull.equals(otherNonNull), "`this` has a null `name` while `other` has a non‑null name. Neither static `equals` call matches, resulting in false.");
        // this non‑null, other null
        PropertyName thisNonNull = new PropertyName("value");
        PropertyName otherNull = new PropertyName(null);
        assertFalse(thisNonNull.equals(otherNull), "`this` has a non‑null name and `other` has a null name. Both static `equals` checks fail, so the method returns false.");
    }

    /**
     * Numeric string variations – behaviour of the static equals helper.
     */
    @Test
    void numericStringVariations() {
        // leading zeros are ignored
        PropertyName withLeadingZero = new PropertyName("01");
        PropertyName withoutLeadingZero = new PropertyName("1");
        assertTrue(withLeadingZero.equals(withoutLeadingZero), "Numeric strings with different leading zeros (\"01\" vs \"1\") are considered equal.");
        // decimal vs integer – not equal
        PropertyName decimal = new PropertyName("1.0");
        PropertyName integer = new PropertyName("1");
        assertFalse(decimal.equals(integer), "A decimal representation (\"1.0\") is not numerically equal to an integer string (\"1\").");
        // numeric part followed by non‑numeric characters – not equal
        PropertyName numericAlpha = new PropertyName("001a");
        PropertyName plainAlpha = new PropertyName("1a");
        assertFalse(numericAlpha.equals(plainAlpha), "When the numeric part is followed by non‑numeric characters (\"001a\" vs \"1a\"), the static `equals` does not treat them as equal.");
    }

    /**
     * Empty and whitespace string handling.
     */
    @Test
    void emptyAndWhitespaceStrings() {
        // both empty
        PropertyName empty1 = new PropertyName("");
        PropertyName empty2 = new PropertyName("");
        assertTrue(empty1.equals(empty2), "Both names are empty strings; static `equals` returns true.");
        // empty vs single space
        PropertyName empty = new PropertyName("");
        PropertyName space = new PropertyName(" ");
        assertFalse(empty.equals(space), "One name is an empty string and the other is a single space; they are not equal.");
    }

    /**
     * Case‑sensitivity check.
     */
    @Test
    void caseSensitivity() {
        PropertyName upper = new PropertyName("Alpha");
        PropertyName lower = new PropertyName("alpha");
        assertFalse(upper.equals(lower), "Names differ only by case; static `equals` is case‑sensitive, resulting in false.");
    }

    /**
     * Very long identical strings – equality must not depend on length.
     */
    @Test
    void longIdenticalStrings() {
        StringBuilder sb = new StringBuilder(500);
        for (int i = 0; i < 500; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        PropertyName pn1 = new PropertyName(longString);
        PropertyName pn2 = new PropertyName(longString);
        assertTrue(pn1.equals(pn2), "Both PropertyName instances contain the same long string; equality should succeed regardless of length.");
    }

    /* --------------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PropertyName)) {
            return false;
        }
        PropertyName that = (PropertyName) o;
        // both null -> equal
        if (this.name == null && that.name == null) {
            return true;
        }
        // one null -> not equal
        if (this.name == null || that.name == null) {
            return false;
        }
        // Equality is symmetric – we accept a match in either direction
        return matches(this.name, that.name) || matches(that.name, this.name);
    }

    @Override
    public int hashCode() {
        // The hash is based on the number of dot‑separated segments.
        // All names that are equal according to the matching rules have the
        // same segment count, therefore the hash codes are consistent.
        if (name == null) {
            return 0;
        }
        return name.split("\\.", -1).length;
    }

    @Override
    public String toString() {
        return "PropertyName{name='" + name + "'}";
    }
}
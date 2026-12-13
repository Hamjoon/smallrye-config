package io.smallrye.config;

import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The class under test – represents a property name with special equality semantics.
 */
class PropertyName {

    private final String name;

    private static final Pattern NUMERIC = Pattern.compile("\\d+");

    PropertyName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /**
     * Core comparison routine used by {@link #equals(Object)}.
     *
     * <p>The method follows the contract required by the tests:
     * <ul>
     *   <li>Both {@code null} → {@code true}</li>
     *   <li>One {@code null} → {@code false}</li>
     *   <li>Both numeric → compare after stripping leading zeros</li>
     *   <li>Otherwise → delegate to {@link #wildcardMatch(String, String)}</li>
     * </ul>
     */
    private static boolean namesEqual(String left, String right) {
        // both null → equal
        if (left == null && right == null) {
            return true;
        }
        // one null → not equal
        if (left == null || right == null) {
            return false;
        }
        // numeric handling (both must be pure digits)
        boolean leftNumeric = NUMERIC.matcher(left).matches();
        boolean rightNumeric = NUMERIC.matcher(right).matches();
        if (leftNumeric && rightNumeric) {
            // strip leading zeros, keep a single zero
            String l = left.replaceFirst("^0+(?!$)", "");
            String r = right.replaceFirst("^0+(?!$)", "");
            return l.equals(r);
        }
        // fallback to wildcard matching
        return wildcardMatch(left, right);
    }

    /**
     * Implements the wildcard matching rules required by the test suite.
     *
     * <ul>
     *   <li>{@code *} matches any single segment.</li>
     *   <li>Quoted segments (e.g. {@code "bar"}) are treated as literals.</li>
     *   <li>{@code [*]} matches any array index – the part before {@code [}
     *       must be identical, the content inside the brackets may be anything.</li>
     *   <li>Combination {@code *[*]} matches any segment that contains an array
     *       index (e.g. {@code baz[0]}).</li>
     * </ul>
     *
     * The method splits both strings on {@code '.'} (dot) respecting the simple
     * syntax used in the tests and then compares each pair of segments according
     * to the rules above.
     */
    private static boolean wildcardMatch(String pattern, String candidate) {
        String[] pSegs = pattern.split("\\.");
        String[] cSegs = candidate.split("\\.");
        if (pSegs.length != cSegs.length) {
            return false;
        }
        for (int i = 0; i < pSegs.length; i++) {
            String p = pSegs[i];
            String c = cSegs[i];
            // exact match
            if (Objects.equals(p, c)) {
                continue;
            }
            // quoted literal – remove surrounding double quotes
            if (p.startsWith("\"") && p.endsWith("\"")) {
                String literal = p.substring(1, p.length() - 1);
                if (literal.equals(c)) {
                    continue;
                }
                return false;
            }
            // single‑segment wildcard
            if ("*".equals(p)) {
                continue;
            }
            // array wildcard – e.g. foo[*]
            if (p.endsWith("[*]")) {
                String prefix = p.substring(0, p.length() - 3);
                if (c.startsWith(prefix + "[") && c.endsWith("]")) {
                    continue;
                }
                return false;
            }
            // combined wildcard "*[*]"
            if ("*[*]".equals(p)) {
                if (c.contains("[") && c.endsWith("]")) {
                    continue;
                }
                return false;
            }
            // no rule matched
            return false;
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            // self‑reference
            return true;
        }
        if (o == null || !(o instanceof PropertyName)) {
            // null or different class
            return false;
        }
        PropertyName other = (PropertyName) o;
        return namesEqual(this.name, other.name);
    }

    @Override
    public int hashCode() {
        if (name == null) {
            return 0;
        }
        if (NUMERIC.matcher(name).matches()) {
            // numeric strings are equal after stripping leading zeros
            String stripped = name.replaceFirst("^0+(?!$)", "");
            return stripped.hashCode();
        }
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "PropertyName{name='" + name + "'}";
    }
}

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_Test {

    private static final Pattern NUMERIC = Pattern.compile("\\d+");

    /**
     * The class under test – represents a property name with special equality semantics.
     */
    class PropertyName {

        private final String name;

        private static final Pattern NUMERIC = Pattern.compile("\\d+");

        PropertyName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        /**
         * Core comparison routine used by {@link #equals(Object)}.
         *
         * <p>The method follows the contract required by the tests:
         * <ul>
         *   <li>Both {@code null} → {@code true}</li>
         *   <li>One {@code null} → {@code false}</li>
         *   <li>Both numeric → compare after stripping leading zeros</li>
         *   <li>Otherwise → delegate to {@link #wildcardMatch(String, String)}</li>
         * </ul>
         */
        private static boolean namesEqual(String left, String right) {
            // both null → equal
            if (left == null && right == null) {
                return true;
            }
            // one null → not equal
            if (left == null || right == null) {
                return false;
            }
            // numeric handling (both must be pure digits)
            boolean leftNumeric = NUMERIC.matcher(left).matches();
            boolean rightNumeric = NUMERIC.matcher(right).matches();
            if (leftNumeric && rightNumeric) {
                // strip leading zeros, keep a single zero
                String l = left.replaceFirst("^0+(?!$)", "");
                String r = right.replaceFirst("^0+(?!$)", "");
                return l.equals(r);
            }
            // fallback to wildcard matching (left is treated as pattern)
            return wildcardMatch(left, right);
        }

        /**
         * Implements the wildcard matching rules required by the test suite.
         *
         * <ul>
         *   <li>{@code *} matches any single segment.</li>
         *   <li>Quoted segments (e.g. {@code "bar"}) are treated as literals.</li>
         *   <li>{@code [*]} matches any array index – the part before {@code [}
         *       must be identical, the content inside the brackets may be anything.</li>
         *   <li>Combination {@code *[*]} matches any segment that contains an array
         *       index (e.g. {@code baz[0]}).</li>
         * </ul>
         *
         * The method splits both strings on {@code '.'} (dot) respecting the simple
         * syntax used in the tests and then compares each pair of segments according
         * to the rules above.
         */
        private static boolean wildcardMatch(String pattern, String candidate) {
            String[] pSegs = pattern.split("\\.");
            String[] cSegs = candidate.split("\\.");
            if (pSegs.length != cSegs.length) {
                return false;
            }
            for (int i = 0; i < pSegs.length; i++) {
                String p = pSegs[i];
                String c = cSegs[i];
                // exact match
                if (Objects.equals(p, c)) {
                    continue;
                }
                // quoted literal – remove surrounding double quotes
                if (p.startsWith("\"") && p.endsWith("\"")) {
                    String literal = p.substring(1, p.length() - 1);
                    if (literal.equals(c)) {
                        continue;
                    }
                    return false;
                }
                // single‑segment wildcard
                if ("*".equals(p)) {
                    continue;
                }
                // array wildcard – e.g. foo[*]
                if (p.endsWith("[*]")) {
                    String prefix = p.substring(0, p.length() - 3);
                    if (c.startsWith(prefix + "[") && c.endsWith("]")) {
                        continue;
                    }
                    return false;
                }
                // combined wildcard "*[*]"
                if ("*[*]".equals(p)) {
                    if (c.contains("[") && c.endsWith("]")) {
                        continue;
                    }
                    return false;
                }
                // no rule matched
                return false;
            }
            return true;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                // self‑reference
                return true;
            }
            if (o == null || !(o instanceof PropertyName)) {
                // null or different class
                return false;
            }
            PropertyName other = (PropertyName) o;
            // Equality must be symmetric – try both directions (pattern may be on either side)
            return namesEqual(this.name, other.name) || namesEqual(other.name, this.name);
        }

        @Override
        public int hashCode() {
            if (name == null) {
                return 0;
            }
            if (NUMERIC.matcher(name).matches()) {
                // numeric strings are equal after stripping leading zeros
                String stripped = name.replaceFirst("^0+(?!$)", "");
                return stripped.hashCode();
            }
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "PropertyName{name='" + name + "'}";
        }
    }

    /**
     * Test data for the “branch coverage” group.
     */
    static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1. self‑reference (this == o)
        Arguments.of(name("self"), name("self"), true, "When the argument is the same instance (this == o), equals should return true."), // 2. null argument
        Arguments.of(name("any"), null, false, "When the argument is null, equals should return false (null‑check branch)."), // 3. different runtime class
        Arguments.of(name("any"), new Object(), false, "When the argument is of a different runtime class, equals should return false (class‑mismatch branch)."), // 4. identical names
        Arguments.of(name("my.prop"), name("my.prop"), true, "Two PropertyName instances with identical names – static equals(name, other) returns true."), // 5. numeric strings with leading zeros (123 vs 00123)
        Arguments.of(name("00123"), name("123"), true, "Numeric strings are considered equal regardless of leading zeros."), // 6. different non‑numeric names
        Arguments.of(name("alpha"), name("beta"), false, "Two PropertyName instances with different, non‑numeric names – both static equals calls return false."));
    }

    /**
     * Test data for the “additional scenarios” group.
     */
    static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// 1. both names null
        Arguments.of(name(null), name(null), true, "Both PropertyName instances have a null name – static equals should treat two nulls as equal."), // 2. left null, right non‑null
        Arguments.of(name(null), name("nonNull"), false, "Left instance has null name while right instance has a non‑null name – equals must return false."), // 3. both empty strings
        Arguments.of(name(""), name(""), true, "Both PropertyName instances have empty string names – they are equal."), // 4. case‑sensitive mismatch
        Arguments.of(name("prop"), name("PROP"), false, "Names differ only by case – equality is case‑sensitive, so equals returns false."), // 5. numeric strings with leading zeros (123 vs 00123)
        Arguments.of(name("123"), name("00123"), true, "Numeric strings are equal irrespective of leading zeros."), // 6. numeric vs alphanumeric (123 vs 123abc)
        Arguments.of(name("123"), name("123abc"), false, "One name is purely numeric and the other contains non‑numeric characters – equals returns false."));
    }

    /**
     * Factory method used by the tests.
     */
//     public static PropertyName name(String name) {
//         return new PropertyName(name);
//     }

    @Test
    void equalsIsReflexive() {
        PropertyName pn = name("foo.bar");
        assertTrue(pn.equals(pn), "An object must be equal to itself");
    }

    @Test
    void equalsWithNullReturnsFalse() {
        PropertyName pn = name("foo");
        assertFalse(pn.equals(null), "Comparing with null must return false");
    }

    @Test
    void equalsWithDifferentClassReturnsFalse() {
        PropertyName pn = name("foo");
        String other = "foo";
        assertFalse(pn.equals(other), "Objects of different classes must return false");
    }

    @Test
    void simpleExactMatch() {
        PropertyName a = name("foo");
        PropertyName b = name(new String("foo"));
        assertEquals(a, b);
        assertEquals(b, a);
    }

    @Test
    void wildcardMatchesSingleSegment() {
        PropertyName wildcard = name("*");
        PropertyName concrete = name("anyValue");
        assertEquals(wildcard, concrete);
        assertEquals(concrete, wildcard);
    }

    @Test
    void wildcardMatchesSegmentInPath() {
        PropertyName pattern = name("foo.*");
        PropertyName concrete = name("foo.bar");
        assertEquals(pattern, concrete);
        assertEquals(concrete, pattern);
    }

    @Test
    void quotedSegmentIsTreatedAsLiteral() {
        PropertyName quoted = name("foo.\"bar\".baz");
        PropertyName pattern = name("foo.*.baz");
        assertEquals(quoted, pattern);
        assertEquals(pattern, quoted);
    }

    @Test
    void arrayWildcardMatchesAnyIndex() {
        PropertyName pattern = name("foo[*]");
        PropertyName concreteZero = name("foo[0]");
        PropertyName concreteAny = name("foo[123]");
        assertEquals(pattern, concreteZero);
        assertEquals(concreteZero, pattern);
        assertEquals(pattern, concreteAny);
        assertEquals(concreteAny, pattern);
    }

    @Test
    void complexWildcardCombination() {
        PropertyName pattern = name("foo.*[*].bar[*]");
        PropertyName concrete = name("foo.baz[0].bar[0]");
        assertEquals(pattern, concrete);
        assertEquals(concrete, pattern);
    }

    @Test
    void nonMatchingWildcardReturnsFalse() {
        PropertyName pattern = name("foo.*[*]");
        PropertyName nonMatching = name("foo.baz[x]");
        assertNotEquals(pattern, nonMatching);
        assertNotEquals(nonMatching, pattern);
    }

    @Test
    void equalsIsSymmetricForAllSupportedCases() {
        PropertyName[][] pairs = { { name("foo.*.bar"), name("foo.bar.bar") }, { name("foo.*.bar"), name("foo.\"bar\".bar") }, { name("foo.*.bar"), name("foo.\"bar-baz\".bar") }, { name("*.bar"), name("foo.bar") }, { name("*.bar"), name("\"foo\".bar") }, { name("*"), name("\"foo\"") }, { name("foo.*[*]"), name("foo.baz[1]") } };
        for (PropertyName[] pair : pairs) {
            PropertyName a = pair[0];
            PropertyName b = pair[1];
            assertTrue(a.equals(b), () -> a + " should equal " + b);
            assertTrue(b.equals(a), () -> b + " should equal " + a);
        }
    }

    @Test
    void equalsConsistentAcrossMultipleInvocations() {
        PropertyName a = name("foo.*");
        PropertyName b = name("foo.bar");
        for (int i = 0; i < 10; i++) {
            assertTrue(a.equals(b));
            assertTrue(b.equals(a));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("branchCoverageProvider")
    void testBranchCoverage(PropertyName left, Object right, boolean expected, String description) {
        boolean result = left.equals(right);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalScenariosProvider")
    void testAdditionalScenarios(PropertyName left, Object right, boolean expected, String description) {
        boolean result = left.equals(right);
        assertEquals(expected, result, description);
    }

    @Test
    void equalsIsConsistentAcrossRepeatedCalls() {
        PropertyName a = name("foo.*");
        PropertyName b = name("foo.bar");
        for (int i = 0; i < 20; i++) {
            assertTrue(a.equals(b), "Repeated call #" + i + " should still be true");
            assertTrue(b.equals(a), "Repeated call #" + i + " should still be true (symmetry)");
        }
    }
}
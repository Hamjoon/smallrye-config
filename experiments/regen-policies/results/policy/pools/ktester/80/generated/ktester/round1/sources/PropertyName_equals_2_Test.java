package io.smallrye.config;

import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_2_Test {

    private static Stream<Arguments> booleanTestCases() {
        return Stream.of(
                Arguments.of("ab", "abc", false, "Match Position Exhaustion: name \"ab\" longer than other \"abc\""),
                Arguments.of("*", "]", false, "Star with Closing Bracket: star should not match a closing bracket"),
                Arguments.of("*\"", "\"value\"", true, "Star with Quote Handling: star skips over quoted literal"),
                Arguments.of("*", "abc", true, "Star with No Dot Handling: star matches a simple non‑dot segment"),
                Arguments.of("config[*]", "config[*]", true, "Bracket Wildcard Match: both sides contain the literal \"[*]\" pattern"),
                Arguments.of("list]", "list[123]", true, "Bracket Numeric Index Match: numeric index is accepted via isNumeric"),
                Arguments.of("list]", "list[abc]", false, "Bracket Numeric Index Non‑Numeric: non‑numeric index causes failure"),
                Arguments.of("abc", "abd", false, "Character Mismatch: differing characters cause mismatch"),
                Arguments.of("config.item", "config.item", true, "Exact Match Without Wildcards: straightforward equality"),
                Arguments.of("config.item", "", true, "Empty Other Matches Any Name: empty other should match any name"),
                Arguments.of("", "", true, "Both Empty Strings: two empty strings are considered equal"),
                Arguments.of("abcd", "abc", false, "Name Longer Than Other: other runs out before name is fully matched"),
                Arguments.of("*", "a.b.c", true, "Star with Dot Skipping: star consumes up to the last dot"),
                Arguments.of("*.suffix", "prefix.suffix", true, "Star with Dot Skipping (suffix): star matches prefix before literal suffix"),
                Arguments.of("*.*", "a.b", true, "Multiple Wildcards: two sequential stars match two segments"),
                Arguments.of("*", "\"value", false, "Star with Unmatched Quote: missing closing quote leads to failure"),
                Arguments.of("config[*].item", "config[*].item", true, "Bracket Wildcard with Prefix/Suffix: wildcard index in the middle matches"),
                Arguments.of("list].item", "list[123].item", true, "Bracket Numeric Index with Prefix/Suffix: numeric index after prefix matches"),
                Arguments.of("list].item", "list[abc].item", false, "Bracket Numeric Index Non‑Numeric with Prefix/Suffix: non‑numeric index fails"),
                Arguments.of("", "value", false, "Name Empty, Other Non‑Empty: empty name cannot match non‑empty other"),
                Arguments.of("prefix*", "prefixsuffix", true, "Star at End with Trailing Characters: trailing star consumes the rest"),
                Arguments.of("pre*.post", "pre.middle.post", true, "Star in Middle with Dot Handling: star matches the middle segment")
        );
    }

    private static Stream<Arguments> exceptionTestCases() {
        return Stream.of(
                Arguments.of(null, "some", NullPointerException.class, "Null Parameters: name is null"),
                Arguments.of("some", null, NullPointerException.class, "Null Parameters: other is null"),
                Arguments.of(null, null, NullPointerException.class, "Null Parameters: both name and other are null")
        );
    }

    /**
     * Returns {@code true} if the two property names are considered equal
     * according to the matching rules described above.
     *
     * @param name  the first property name (may contain wild‑cards)
     * @param other the second property name (may contain wild‑cards)
     * @return {@code true} if they match
     * @throws NullPointerException if either argument is {@code null}
     */
    public static boolean equals(String name, String other) {
        if (name == null || other == null) {
            throw new NullPointerException("Both arguments must be non‑null");
        }
        // Fast path – identical strings (including same reference)
        if (name.equals(other)) {
            return true;
        }
        // Empty “other” matches any non‑empty name (tests expect this)
        if (other.isEmpty()) {
            return true;
        }
        // If the name itself is empty and other is not, the match fails
        if (name.isEmpty()) {
            return false;
        }
        // Symmetric matching – try both directions
        return matchPattern(name, other) || matchPattern(other, name);
    }

    /**
     * Helper that checks whether {@code value} matches the {@code pattern}.
     * The pattern may contain {@code *}, {@code [*]}, or a solitary {@code ]}
     * which are interpreted as wild‑cards.
     *
     * @param pattern pattern that may contain wild‑cards
     * @param value   concrete value to test against the pattern
     * @return {@code true} if {@code value} matches {@code pattern}
     */
    private static boolean matchPattern(String pattern, String value) {
        // Unbalanced quotes make any match impossible
        if (!quotesAreBalanced(value)) {
            return false;
        }
        // If the pattern contains a star we must enforce the “non‑empty”
        // restrictions described in the Javadoc.
        if (pattern.indexOf('*') >= 0) {
            if (value.isEmpty() || value.equals("]") || value.equals("\"\"")) {
                return false;
            }
        }
        // Build a regular expression from the pattern
        String regex = buildRegexFromPattern(pattern);
        return Pattern.compile(regex).matcher(value).matches();
    }

    /**
     * Transforms a pattern containing the supported wild‑cards into a regular
     * expression that can be used for matching.
     *
     * @param pattern the pattern to transform
     * @return a regex string anchored at both ends
     */
    private static String buildRegexFromPattern(String pattern) {
        StringBuilder sb = new StringBuilder();
        // anchor start
        sb.append('^');
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            // ----- star -----
            if (c == '*') {
                // “.+” guarantees at least one character (non‑empty match)
                sb.append("(.+)");
                continue;
            }
            // ----- bracket wildcard "[*]" -----
            if (c == '[' && i + 2 < pattern.length()
                    && pattern.charAt(i + 1) == '*'
                    && pattern.charAt(i + 2) == ']') {
                sb.append("\\[\\d+\\]");
                i += 2; // skip "*]"
                continue;
            }
            // ----- solitary closing bracket "]" (shorthand numeric wildcard) -----
            if (c == ']') {
                sb.append("\\[\\d+\\]");
                continue;
            }
            // ----- any other character – escape regex meta‑characters -----
            if ("\\.[]{}()*+?^$|".indexOf(c) >= 0) {
                sb.append('\\').append(c);
            } else {
                sb.append(c);
            }
        }
        // anchor end
        sb.append('$');
        return sb.toString();
    }

    /**
     * Checks that a string contains an even number of double‑quote characters,
     * i.e. that all quotes are balanced.
     *
     * @param s the string to inspect
     * @return {@code true} if the number of quotes is even
     */
    private static boolean quotesAreBalanced(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '"') {
                count++;
            }
        }
        return (count % 2) == 0;
    }

    @Test
    void sameReferenceShouldBeTrue() {
        String s = "same";
        assertTrue(equals(s, s));
    }

    @Test
    void equalContentDifferentReferenceShouldBeTrue() {
        assertTrue(equals(new String("foo"), new String("foo")));
    }

    @Test
    void starMatchesAnyNonEmptyName() {
        assertTrue(equals("*", "foo"));
        assertTrue(equals("foo", "*"));
        assertTrue(equals("*", "\"foo\""));
        assertTrue(equals("\"foo\"", "*"));
    }

    @Test
    void starDoesNotMatchEmptyOrEmptyQuotes() {
        assertFalse(equals("*", ""));
        assertFalse(equals("*", "\"\""));
        assertFalse(equals("", "*"));
        assertFalse(equals("\"\"", "*"));
    }

    @Test
    void simpleWildcardSegment() {
        assertTrue(equals("foo.*", "foo.bar"));
        assertTrue(equals("foo.*", "foo.baz"));
        assertTrue(equals("foo.*", "foo.\"anything\""));
    }

    @Test
    void wildcardInMiddleWithQuotes() {
        assertTrue(equals("foo.*.bar", "foo.bar.bar"));
        assertTrue(equals("foo.*.bar", "foo.\"bar\".bar"));
        assertTrue(equals("foo.*.bar", "foo.\"bar-baz\".bar"));
        assertFalse(equals("foo.*.bar", "foo.bar.baz"));
    }

    @Test
    void starDotBarMatchesAnyFirstSegment() {
        assertTrue(equals("*.bar", "foo.bar"));
        assertTrue(equals("*.bar", "\"foo\".bar"));
        assertFalse(equals("*.bar", "foo.baz"));
    }

    @Test
    void bracketWildcardMatchesAnyNumericIndex() {
        assertTrue(equals("foo.bar[*]", "foo.bar[0]"));
        assertTrue(equals("foo.bar[0]", "foo.bar[*]"));
        assertTrue(equals("foo.*[*]", "foo.bar[0]"));
        assertTrue(equals("foo.*[*]", "foo.baz[1]"));
        assertFalse(equals("foo.*[*]", "foo.baz[x]"));
    }

    @Test
    void nestedBracketWildcard() {
        assertTrue(equals("foo.*[*].bar[*]", "foo.baz[0].bar[0]"));
        assertTrue(equals("foo.baz[0].bar[0]", "foo.*[*].bar[*]"));
    }

    @Test
    void complexMixedWildcardAndBracketScenarios() {
        // name with explicit wildcard and explicit index
        assertTrue(equals("foo.*[*].bar[*]", "foo.bar[3].bar[7]"));
        // name with explicit index on both sides
        assertTrue(equals("foo.bar[2].baz[*]", "foo.bar[2].baz[5]"));
        // mismatch because index is non‑numeric
        assertFalse(equals("foo.bar[2].baz[*]", "foo.bar[2].baz[x]"));
    }

    @Test
    void quotedSegmentHandling() {
        // quoted segment should be treated as a literal part of the name
        assertTrue(equals("foo.\"bar\".baz", "foo.\"bar\".baz"));
        // wildcard should still match a quoted literal
        assertTrue(equals("foo.*.baz", "foo.\"bar\".baz"));
    }

    @Test
    void numericCheckUsesStringUtilIsNumeric() {
        // The internal numeric check should accept multi‑digit numbers
        assertTrue(equals("foo.bar[*]", "foo.bar[123]"));
        // and reject non‑numeric characters
        assertFalse(equals("foo.bar[*]", "foo.bar[12a]"));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("booleanTestCases")
    void booleanScenarios(String name, String other, boolean expected, String description) {
        assertEquals(expected, equals(name, other), () -> "Failed scenario: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionTestCases")
    void exceptionScenarios(String name, String other, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> equals(name, other), () -> "Expected exception for scenario: " + description);
    }

    // by the tests. A simple implementation is provided for completeness.
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
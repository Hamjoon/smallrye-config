package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_2_Test {

    static Stream<Arguments> basicEqualityProvider() {
        return Stream.of(// Exact same strings
        Arguments.of("simple", "simple", true, "Exact same strings should be equal."), // Case sensitivity
        Arguments.of("Simple", "simple", false, "Case sensitivity: different case characters are not considered equal."), // Two empty strings
        Arguments.of("", "", true, "Two empty strings are equal."), // Empty vs non‑empty
        Arguments.of("", "nonEmpty", false, "Empty string vs non‑empty string should not be equal."));
    }

    static Stream<Arguments> lengthMismatchProvider() {
        return Stream.of(Arguments.of("abc", "abcd", false, "Strings where one is a proper prefix of the other must not be considered equal."), Arguments.of("abcd", "abc", false, "Reverse of the previous case – equality must be symmetric."));
    }

    static Stream<Arguments> numericEdgeCasesProvider() {
        return Stream.of(Arguments.of("123", "123", true, "Identical numeric strings are equal."), Arguments.of("00123", "123", false, "Leading zeros change the literal string; the method does not perform numeric normalization."), Arguments.of("12a3", "12a3", true, "Mixed alphanumeric strings are compared as plain text."));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("my.prop", "my.prop", true, "Dots are treated like any other character – identical strings are equal."), Arguments.of("my-prop", "my_prop", false, "Hyphen and underscore are distinct characters, so the strings are not equal."), Arguments.of("my$prop", "my$prop", true, "Strings containing symbols like '$' are compared verbatim."));
    }

    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of(" myprop", "myprop", false, "Leading whitespace makes the strings different."), Arguments.of("myprop ", "myprop", false, "Trailing whitespace also results in inequality."), Arguments.of("my prop", "my prop", true, "Internal spaces are part of the string; identical strings with spaces are equal."));
    }

    static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("café", "café", true, "Unicode characters are compared exactly; identical Unicode strings are equal."), Arguments.of("café", "CAFÉ", false, "Case differences in Unicode characters are not ignored."));
    }

    @Test
    void simpleExactMatch() {
        assertTrue(PropertyName.equals("foo", "foo"));
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
    }

    @Test
    void wildcardMatchesSingleSegment() {
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("*.bar", "foo.bar"));
        // reverse direction (the method checks both orders internally)
        assertTrue(PropertyName.equals("foo.bar", "foo.*"));
        assertTrue(PropertyName.equals("foo.bar", "*.bar"));
    }

    @Test
    void wildcardMatchesAnySegmentIncludingQuoted() {
        assertTrue(PropertyName.equals("foo.*.baz", "foo.\"bar\".baz"));
        assertTrue(PropertyName.equals("foo.*.baz", "foo.\"bar-baz\".baz"));
    }

    @Test
    void starMatchesWholeName() {
        assertTrue(PropertyName.equals("*", "foo"));
        assertTrue(PropertyName.equals("foo", "*"));
        assertTrue(PropertyName.equals("*", "\"any\""));
        assertTrue(PropertyName.equals("\"any\"", "*"));
    }

    @Test
    void arrayWildcardMatchesIndex() {
        assertTrue(PropertyName.equals("foo.bar[*]", "foo.bar[0]"));
        assertTrue(PropertyName.equals("foo.bar[0]", "foo.bar[*]"));
        assertTrue(PropertyName.equals("foo.*[*]", "foo.bar[0]"));
        assertTrue(PropertyName.equals("foo.*[*]", "foo.baz[1]"));
    }

    @Test
    void complexWildcardWithMultipleArraySegments() {
        assertTrue(PropertyName.equals("foo.*[*].bar[*]", "foo.baz[0].bar[0]"));
    }

    @Test
    void quotedNameMatchesStar() {
        assertTrue(PropertyName.equals("foo", "\"foo\""));
        assertTrue(PropertyName.equals("\"foo\"", "foo"));
    }

    @Test
    void simpleMismatch() {
        assertFalse(PropertyName.equals("sync", "async"));
        assertFalse(PropertyName.equals("async-client", "sync-client"));
    }

    @Test
    void wildcardDoesNotMatchDifferentStructure() {
        assertFalse(PropertyName.equals("foo.*.bar", "foo.bar.baz"));
        assertFalse(PropertyName.equals("foo.bar.baz", "foo.*.bar"));
    }

    @Test
    void arrayWildcardMismatch() {
        assertFalse(PropertyName.equals("foo.*[*]", "foo.baz[x]"));
        assertFalse(PropertyName.equals("foo.baz[x]", "foo.*[*]"));
    }

    @Test
    void emptyAndStarDoNotMatch() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("", "*"));
    }

    @Test
    void nullFirstArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals(null, "foo"));
    }

    @Test
    void nullSecondArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals("foo", null));
    }

    @Test
    void bothArgumentsNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals(null, null));
    }

    /**
     * Basic Equality – exact matches, case sensitivity, empty strings.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicEqualityProvider")
    void basicEquality(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }

    /**
     * Null Handling – verify that NPE is thrown for any null argument.
     */
    @Test
    void nullHandlingFirstArgument() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals(null, "nonNull"));
    }

    @Test
    void nullHandlingSecondArgument() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals("nonNull", null));
    }

    @Test
    void nullHandlingBothArguments() {
        assertThrows(NullPointerException.class, () -> PropertyName.equals(null, null));
    }

    /**
     * Length Mismatch – strings of different lengths must not match.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("lengthMismatchProvider")
    void lengthMismatch(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }

    /**
     * Numeric Edge Cases – numeric strings are compared verbatim.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("numericEdgeCasesProvider")
    void numericEdgeCases(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }

    /**
     * Special Characters – verify that punctuation is treated as ordinary characters.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("specialCharactersProvider")
    void specialCharacters(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }

    /**
     * Whitespace Sensitivity – leading/trailing spaces affect equality.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("whitespaceProvider")
    void whitespaceSensitivity(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }

    /**
     * Unicode and Case Sensitivity – Unicode characters are compared exactly.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unicodeProvider")
    void unicodeAndCaseSensitivity(String name, String other, boolean expected, String description) {
        assertEquals(expected, PropertyName.equals(name, other), description);
    }
}

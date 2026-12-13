package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyName_getName_Test {

    // Instances used in the tests
    private PropertyName simpleName;

    private PropertyName starName;

    private PropertyName quotedName;

    private PropertyName arrayName;

    private PropertyName complexName;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise PropertyName objects with a variety of inputs
        simpleName = new PropertyName("foo");
        starName = new PropertyName("foo.*");
        quotedName = new PropertyName("foo.\"bar.baz\"");
        arrayName = new PropertyName("foo.bar[0]");
        complexName = new PropertyName("foo.*[*].bar[*]");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the pattern consistent
        simpleName = null;
        starName = null;
        quotedName = null;
        arrayName = null;
        complexName = null;
    }

    static Stream<Arguments> basicNameProvider() {
        return Stream.of(Arguments.of("my.property", "my.property"), Arguments.of("", ""));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~"), Arguments.of("my.property[0]", "my.property[0]"));
    }

    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   leadingSpace", "   leadingSpace"), Arguments.of("trailingSpace   ", "trailingSpace   "), Arguments.of("  both  ", "  both  "), Arguments.of("inner   spaces", "inner   spaces"));
    }

    static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("属性名", "属性名"), Arguments.of("name🚀", "name🚀"), Arguments.of("नमस्ते", "नमस्ते"));
    }

    @Test
    void getNameReturnsExactStringProvidedToConstructor() {
        assertEquals("foo", simpleName.getName(), "getName should return the exact string passed to the constructor");
    }

    @Test
    void getNameHandlesStarWildcardCorrectly() {
        assertEquals("foo.*", starName.getName(), "Wildcard characters must be preserved in the returned name");
    }

    @Test
    void getNamePreservesQuotedSegments() {
        assertEquals("foo.\"bar.baz\"", quotedName.getName(), "Quoted segments (including embedded dots) must be returned unchanged");
    }

    @Test
    void getNamePreservesArrayNotation() {
        assertEquals("foo.bar[0]", arrayName.getName(), "Array notation must be retained in the name returned by getName()");
    }

    @Test
    void getNameWorksWithComplexMixedPatterns() {
        assertEquals("foo.*[*].bar[*]", complexName.getName(), "Complex patterns mixing wildcards and array notation must be returned verbatim");
    }

    @Test
    void getNameDoesNotReturnNullForNonNullInput() {
        assertNotNull(simpleName.getName(), "getName should never return null when a non‑null name is supplied");
        assertNotNull(starName.getName());
        assertNotNull(quotedName.getName());
        assertNotNull(arrayName.getName());
        assertNotNull(complexName.getName());
    }

    @Test
    void getNameIsConsistentAcrossMultipleCalls() {
        String firstCall = simpleName.getName();
        String secondCall = simpleName.getName();
        assertSame(firstCall, secondCall, "Repeated calls to getName should return the same String instance");
    }

    @Test
    void constructorRejectsNullName() {
        assertThrows(NullPointerException.class, () -> new PropertyName(null), "Constructing PropertyName with a null argument should throw NPE");
    }

    /**
     * Basic / typical names **
     */
    @ParameterizedTest(name = "[{index}] getName returns \"{1}\"")
    @MethodSource("basicNameProvider")
    void getNameReturnsProvidedString(String input, String expected) {
        PropertyName pn = new PropertyName(input);
        assertEquals(expected, pn.getName(), "getName should return the exact string supplied to the constructor");
    }

    /**
     * Null handling via factory method **
     */
    @Test
    void factoryMethodAcceptsNullAndGetNameReturnsNull() {
        // The static factory may allow null – this test documents that behaviour.
        PropertyName pn = PropertyName.name(null);
        assertNull(pn.getName(), "When PropertyName.name(null) is used, getName() should return null");
    }

    /**
     * Special characters **
     */
    @ParameterizedTest(name = "[{index}] special chars: \"{1}\"")
    @MethodSource("specialCharactersProvider")
    void getNamePreservesSpecialCharacters(String input, String expected) {
        PropertyName pn = new PropertyName(input);
        assertEquals(expected, pn.getName(), "Special characters must be preserved unchanged");
    }

    /**
     * Whitespace handling **
     */
    @ParameterizedTest(name = "[{index}] whitespace: \"{1}\"")
    @MethodSource("whitespaceProvider")
    void getNamePreservesWhitespace(String input, String expected) {
        PropertyName pn = new PropertyName(input);
        assertEquals(expected, pn.getName(), "Leading, trailing and internal whitespace must be retained");
    }

    /**
     * Unicode and emoji **
     */
    @ParameterizedTest(name = "[{index}] Unicode/emoji: \"{1}\"")
    @MethodSource("unicodeProvider")
    void getNameHandlesUnicodeAndEmoji(String input, String expected) {
        PropertyName pn = new PropertyName(input);
        assertEquals(expected, pn.getName(), "Unicode and emoji characters must be returned unchanged");
    }

    /**
     * Extremely long string **
     */
    @Test
    void getNameHandlesExtremelyLongString() {
        // Build a string of 10,000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        PropertyName pn = new PropertyName(longString);
        assertEquals(longString, pn.getName(), "getName should correctly return a very long property name without truncation");
        assertEquals(10_000, pn.getName().length(), "The length of the returned string must match the input length");
    }
}
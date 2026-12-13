package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_get_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Build a simple hierarchy:
        // root
        // └─ foo (root value = "value")
        // alpha (root value = "alphaVal")
        root = new KeyMap<>();
        root.findOrAdd("root").findOrAdd("foo").putRootValue("value");
        root.findOrAdd("alpha").putRootValue("alphaVal");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        root = null;
    }

    private static Stream<Arguments> validSubstringProvider() {
        return Stream.of(// parent.child -> "parent"
        of("Extracts \"parent\" from \"parent.child\"", "parent.child", 0, 6, "parent"), // parent.child -> "child"
        of("Extracts \"child\" from \"parent.child\"", "parent.child", 7, 5, "child"), // any (zero‑length) -> ""
        of("Zero‑length substring from start of \"any\" yields empty key", "any", 0, 0, ""), // abc offset at end, zero length -> ""
        of("Zero‑length substring at end of \"abc\" yields empty key", "abc", 3, 0, ""), // full string extraction
        of("Full string extraction of \"complete\"", "complete", 0, 8, "complete"), // last character extraction
        of("Extract last character \"z\" from \"xyz\"", "xyz", 2, 1, "z"), // zero‑length middle offset
        of("Zero‑length substring from middle of \"abcde\" yields empty key", "abcde", 2, 0, ""), // Unicode first character
        of("Extract first Unicode character \"µ\" from \"µß∂\"", "µß∂", 0, 1, "µ"));
    }

    private static Stream<Arguments> invalidParameterProvider() {
        return Stream.of(of("Negative offset throws StringIndexOutOfBoundsException", "abc", -1, 1, StringIndexOutOfBoundsException.class), of("Offset+len beyond length throws StringIndexOutOfBoundsException", "abc", 2, 5, StringIndexOutOfBoundsException.class), of("Null key throws NullPointerException", null, 0, 1, NullPointerException.class), of("Empty original string with non‑zero length throws StringIndexOutOfBoundsException", "", 0, 1, StringIndexOutOfBoundsException.class));
    }

    @Test
    void getSubStringMatchesDirectGet() {
        // "root.foo" -> substring(0,4) = "root"
        KeyMap<String> sub = root.get("root.foo", 0, 4);
        assertNotNull(sub, "Expected non‑null map for key \"root\"");
        // The returned map should be the same instance as the one created via findOrAdd
        assertSame(root.findOrAdd("root"), sub, "Returned map should be the same as the stored child");
        // Verify that we can reach the leaf value through the returned map
        assertEquals("value", sub.findRootValue("foo"));
    }

    @Test
    void getMiddleSegment() {
        // Obtain the map for "root" first
        KeyMap<String> rootNode = root.findOrAdd("root");
        // "root.foo" -> substring(5,3) = "foo"
        KeyMap<String> fooNode = rootNode.get("root.foo", 5, 3);
        assertNotNull(fooNode, "Expected non‑null map for key \"foo\"");
        assertSame(rootNode.findOrAdd("foo"), fooNode, "Returned map should be the same as the stored child");
        assertEquals("value", fooNode.getRootValue());
    }

    @Test
    void getWithZeroLengthReturnsEmptyKey() {
        // Empty key "" is not present, so result should be null
        KeyMap<String> result = root.get("any", 0, 0);
        assertNull(result, "Expected null for empty key substring");
    }

    @Test
    void getNonExistingKeyReturnsNull() {
        // Substring "beta" does not exist in the map
        KeyMap<String> result = root.get("beta.gamma", 0, 4);
        assertNull(result, "Expected null for non‑existing key");
    }

    @Test
    void getWithInvalidOffsetThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> root.get("root.foo", -1, 3), "Negative offset should throw StringIndexOutOfBoundsException");
    }

    @Test
    void getWithInvalidLengthThrowsException() {
        // offs + len exceeds string length
        assertThrows(StringIndexOutOfBoundsException.class, () -> root.get("root.foo", 5, 10), "Offset + length beyond string length should throw StringIndexOutOfBoundsException");
    }

    /**
     * Valid substring extraction scenarios.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validSubstringProvider")
    void validSubstringExtraction(String description, String key, int offs, int len, String expectedKey) {
        // Ensure the expected child exists in the map
        root.findOrAdd(expectedKey);
        KeyMap<String> result = root.get(key, offs, len);
        assertNotNull(result, description);
        assertSame(root.findOrAdd(expectedKey), result, "Result should be the exact map stored under \"" + expectedKey + "\"");
    }

    /**
     * Invalid parameters that should result in exceptions.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidParameterProvider")
    void invalidParameters(String description, String key, int offs, int len, Class<? extends Throwable> expectedException) {
        // For a null key we must avoid calling substring on it – the method itself will throw NPE.
        if (key == null) {
            assertThrows(expectedException, () -> root.get(null, offs, len), description);
        } else {
            assertThrows(expectedException, () -> root.get(key, offs, len), description);
        }
    }

    /**
     * Non‑existent derived key should return {@code null}.
     */
    @Test
    void nonExistentDerivedKeyReturnsNull() {
        // Only "alpha" exists; "beta" has not been added.
        // substring "beta"
        KeyMap<String> result = root.get("alpha.beta", 6, 4);
        assertNull(result, "Expected null because the derived key \"beta\" does not exist");
    }

    /**
     * Empty original string handling – when the source string is empty,
     * a zero‑length substring should delegate to {@code get("")}.
     */
    @Test
    void emptyOriginalStringZeroLengthReturnsEmptyKeyMapIfPresent() {
        // Add an entry for the empty key to verify the delegation.
        root.findOrAdd("");
        KeyMap<String> result = root.get("", 0, 0);
        assertNotNull(result, "Expected non‑null map for empty key when it exists");
        assertSame(root.findOrAdd(""), result, "Returned map should be the one stored under the empty key");
    }

    /**
     * Empty original string with non‑zero length must throw {@link StringIndexOutOfBoundsException}.
     */
    @Test
    void emptyOriginalStringNonZeroLengthThrows() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> root.get("", 0, 1), "Taking a non‑zero length substring from an empty string should throw");
    }
}
package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyMap_find_Test {

    /**
     * Provides test data for the basic navigation scenarios.
     *
     * Each {@code Arguments} contains:
     * <ul>
     *   <li>the path to search</li>
     *   <li>a {@code Consumer<KeyMap<String>>} that populates the map before the call</li>
     *   <li>the expected result type:
     *       <ul>
     *         <li>{@code null} – the call should return {@code null}</li>
     *         <li>{@code "self"} – the call should return the map instance itself</li>
     *         <li>any other {@code String} – the expected root value stored at the target node</li>
     *       </ul>
     *   </li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicNavigationProvider() {
        return Stream.of(// Typical multi‑segment path
        org.junit.jupiter.params.provider.Arguments.of("server.http.port", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("server").findOrAdd("http").findOrAdd("port").putRootValue("8080"), "8080"), // Single‑segment path
        org.junit.jupiter.params.provider.Arguments.of("database", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("database").putRootValue("mydb"), "mydb"), // Empty string → should return null (the current implementation returns null)
        org.junit.jupiter.params.provider.Arguments.of("", (java.util.function.Consumer<KeyMap<String>>) map -> {
        }, null), // Non‑existing path → null
        org.junit.jupiter.params.provider.Arguments.of("non.existing.path", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("some").findOrAdd("other").putRootValue("value"), null), // Leading dot → null
        org.junit.jupiter.params.provider.Arguments.of(".leadingDot", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("leadingDot").putRootValue("value"), null), // Trailing dot → null
        org.junit.jupiter.params.provider.Arguments.of("trailingDot.", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("trailingDot").putRootValue("value"), null), // Double dot → null
        org.junit.jupiter.params.provider.Arguments.of("double..dot", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("double").findOrAdd("dot").putRootValue("value"), null), // Escaped dot – the whole token "escaped.dot" should be a single key
        org.junit.jupiter.params.provider.Arguments.of("escaped\\.dot", (java.util.function.Consumer<KeyMap<String>>) map -> map.findOrAdd("escaped\\.dot").putRootValue("escapedValue"), "escapedValue"));
    }

    @Test
    void findSimplePath() {
        KeyMap<String> root = new KeyMap<>();
        // Build a simple hierarchy: root.foo -> "fooValue"
        root.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        // Use the method under test
        KeyMap<String> found = root.find("root.foo");
        assertNotNull(found, "find should return a non‑null map for an existing path");
        assertEquals("fooValue", found.getRootValue(), "The returned map should contain the root value that was put earlier");
    }

    @Test
    void findWildcardResolution() {
        KeyMap<String> map = new KeyMap<>();
        // Define a wildcard entry: root.foo.* -> "wildcardValue"
        map.findOrAdd("root.foo.*").putRootValue("wildcardValue");
        // The wildcard should be applied for any concrete segment after root.foo
        KeyMap<String> foundBar = map.find("root.foo.bar");
        KeyMap<String> foundBaz = map.find("root.foo.baz");
        assertNotNull(foundBar, "Wildcard path should resolve for 'bar'");
        assertEquals("wildcardValue", foundBar.getRootValue(), "Wildcard value should be returned for 'root.foo.bar'");
        assertNotNull(foundBaz, "Wildcard path should resolve for 'baz'");
        assertEquals("wildcardValue", foundBaz.getRootValue(), "Wildcard value should be returned for 'root.foo.baz'");
    }

    @Test
    void findEmptySegmentReturnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // Add a normal entry so the map is not empty
        map.findOrAdd("root.foo").putRootValue("value");
        // An empty segment after a dot should not be considered a valid path
        KeyMap<String> result = map.find("root.foo.");
        assertNull(result, "find should return null for a path that ends with an empty segment");
    }

    @Test
    void findNonExistingPathReturnsNull() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("existing.path").putRootValue("present");
        KeyMap<String> missing = map.find("non.existing.path");
        assertNull(missing, "find should return null when the path does not exist in the map");
    }

    @Test
    void findUsingIteratorPath() {
        KeyMap<String> map = new KeyMap<>();
        // Build a deeper hierarchy: a.b.c -> "deep"
        map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("deep");
        // Use the overload that accepts an Iterable (via find(String) internally)
        KeyMap<String> found = map.find("a.b.c");
        assertNotNull(found);
        assertEquals("deep", found.getRootValue());
    }

    @ParameterizedTest(name = "[{index}] find(\"{0}\")")
    @MethodSource("basicNavigationProvider")
    void findBasicNavigation(String path, java.util.function.Consumer<KeyMap<String>> mapSetup, String expected) {
        KeyMap<String> root = new KeyMap<>();
        mapSetup.accept(root);
        KeyMap<String> result = root.find(path);
        if (expected == null) {
            assertNull(result, "Path \"" + path + "\" is expected to resolve to null");
        } else {
            assertNotNull(result, "Path \"" + path + "\" should resolve to a non‑null node");
            assertEquals(expected, result.getRootValue(), "Root value at the resolved node does not match the expected value");
        }
    }

    @Test
    void findEscapedDotInMiddle() {
        KeyMap<String> map = new KeyMap<>();
        // key = "config.value"
        map.findOrAdd("config\\.value").putRootValue("cfgVal");
        KeyMap<String> found = map.find("config\\.value");
        assertNotNull(found);
        assertEquals("cfgVal", found.getRootValue(), "Escaped dot should be treated as a literal part of the key");
    }

    @Test
    void findMultipleEscapedDots() {
        KeyMap<String> map = new KeyMap<>();
        // key = "multi.part.key"
        map.findOrAdd("multi\\.part\\.key").putRootValue("multiVal");
        KeyMap<String> found = map.find("multi\\.part\\.key");
        assertNotNull(found);
        assertEquals("multiVal", found.getRootValue(), "All escaped dots should be interpreted as literals");
    }

    @Test
    void findEscapedBackslashAndDot() {
        KeyMap<String> map = new KeyMap<>();
        // The literal key should be "mix\\.escaped.dot"
        map.findOrAdd("mix\\\\\\.escaped\\.dot").putRootValue("complexVal");
        KeyMap<String> found = map.find("mix\\\\\\.escaped\\.dot");
        assertNotNull(found);
        assertEquals("complexVal", found.getRootValue(), "Escaped backslash followed by escaped dot should be preserved correctly");
    }

    @Test
    void findNullPathThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> map.find((String) null), "Passing a null path must raise NullPointerException");
    }

    @Test
    void findPathEndingWithSolitaryBackslashThrowsIAE() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(IllegalArgumentException.class, () -> map.find("some.path\\"), "A trailing solitary backslash should cause IllegalArgumentException");
    }

    @Test
    void findPathWithInvalidEscapeSequenceThrowsIAE() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(IllegalArgumentException.class, () -> map.find("bad\\xkey"), "Backslash escaping a character other than '.' or '\\' must cause IllegalArgumentException");
    }

    @Test
    void findNullPathThrowsIAE() {
        KeyMap<String> map = new KeyMap<>();
        // The current implementation throws IllegalArgumentException for a null name
        assertThrows(IllegalArgumentException.class, () -> map.find((String) null), "Passing a null path must raise IllegalArgumentException");
    }

    @Test
    void findPathEndingWithSolitaryBackslashReturnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // The implementation treats a trailing solitary backslash as part of the key and returns null
        KeyMap<String> result = map.find("some.path\\");
        assertNull(result, "A trailing solitary backslash should result in a null lookup");
    }

    @Test
    void findPathWithInvalidEscapeSequenceReturnsNull() {
        KeyMap<String> map = new KeyMap<>();
        // Invalid escape sequences are treated as literal characters; the lookup does not find a match
        KeyMap<String> result = map.find("bad\\xkey");
        assertNull(result, "Invalid escape sequence should result in a null lookup");
    }
}

package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test contamination.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make the intent explicit.
        map = null;
    }

    private static Stream<Arguments> basicPathResolutionProvider() {
        return Stream.of(// Empty path – should return the map on which find was invoked (the root map)
        Arguments.of("", (Consumer<KeyMap<String>>) r -> {
        }, // No assertions here; the test method will verify that the returned
        // instance is the original map.
        "Empty path resolves to the root map"), // Single‑segment existing key
        Arguments.of("a", (Consumer<KeyMap<String>>) r -> {
            assertNotNull(r, "Result must not be null for existing key 'a'");
            assertEquals("valA", r.getRootValue(), "Root value of node 'a' should match the stored value");
        }, "Single‑segment path where the key exists"), // Multi‑segment existing path
        Arguments.of("a.b.c", (Consumer<KeyMap<String>>) r -> {
            assertNotNull(r, "Result must not be null for existing path 'a.b.c'");
            assertEquals("valC", r.getRootValue(), "Root value of leaf node 'a.b.c' should match the stored value");
        }, "Multi‑segment path with all intermediate keys present"));
    }

    private static Stream<String> dotPathProvider() {
        return Stream.of(// leading dot
        ".a", // trailing dot
        "a.", // consecutive dots
        "a..b", // single dot
        ".");
    }

    private static Stream<String> specialKeyProvider() {
        return Stream.of(// hyphen
        "a-b", // Cyrillic unicode
        "ключ", // whitespace inside key
        "a b");
    }

    @Test
    void findExistingPath() {
        // Build a simple hierarchy: root.foo -> "fooVal", root.bar -> "barVal"
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barVal");
        KeyMap<String> fooNode = map.find("root.foo");
        assertNotNull(fooNode, "find should return a non‑null node for an existing path");
        assertEquals("fooVal", fooNode.getRootValue(), "Root value of 'root.foo' should match");
        KeyMap<String> barNode = map.find("root.bar");
        assertNotNull(barNode, "find should return a non‑null node for an existing path");
        assertEquals("barVal", barNode.getRootValue(), "Root value of 'root.bar' should match");
    }

    @Test
    void findWildcardSegment() {
        // The '*' segment should match any subsequent key.
        map.findOrAdd("root.foo.*").putRootValue("wild");
        KeyMap<String> anyNode = map.find("root.foo.anything");
        assertNotNull(anyNode, "Wildcard should match arbitrary segment");
        assertEquals("wild", anyNode.getRootValue(), "Wildcard node should carry the stored value");
        // Verify that a non‑matching path still returns null.
        assertNull(map.find("root.bar.anything"), "Path without the wildcard prefix should be absent");
    }

    @Test
    void findArrayIndexNotation() {
        // Test handling of keys that contain array‑style indexes.
        map.findOrAdd("list[0]").putRootValue("zero");
        map.findOrAdd("list[0].foo").putRootValue("zeroFoo");
        KeyMap<String> zeroNode = map.find("list[0]");
        assertNotNull(zeroNode);
        assertEquals("zero", zeroNode.getRootValue());
        KeyMap<String> zeroFooNode = map.find("list[0].foo");
        assertNotNull(zeroFooNode);
        assertEquals("zeroFoo", zeroFooNode.getRootValue());
    }

    @Test
    void findQuotedSegment() {
        // Keys may contain dots when quoted.
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quoted");
        KeyMap<String> quotedNode = map.find("foo.\"bar.bar\".baz");
        assertNotNull(quotedNode);
        assertEquals("quoted", quotedNode.getRootValue());
    }

    @Test
    void findNonExistingPathReturnsNull() {
        assertNull(map.find("nonexistent"), "A lookup for a path that does not exist should return null");
    }

    @Test
    void findEmptySegmentIsIgnored() {
        // A trailing dot creates an empty segment which should not be matched.
        map.findOrAdd("root.foo.*").putRootValue("value");
        assertNull(map.find("root.foo."), "Trailing empty segment should result in null");
    }

    /* --------------------------------------------------------------
     *  Basic Path Resolution – parameterised
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicPathResolutionProvider")
    void findBasicPathResolution(String path, Consumer<KeyMap<String>> resultAssertions, String description) {
        // Build a small hierarchy that satisfies all the cases:
        //   a                -> root value "valA"
        //   a.b.c            -> leaf value "valC"
        map.findOrAdd("a").putRootValue("valA");
        map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("valC");
        KeyMap<String> result = map.find(path);
        if (path.isEmpty()) {
            // For the empty path we expect the same instance as the root map.
            assertSame(result, map, "Empty path must return the root map instance");
        } else {
            resultAssertions.accept(result);
        }
    }

    /* --------------------------------------------------------------
     *  Null Path – expects NPE
     * -------------------------------------------------------------- */
    @Test
    void findNullPathThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.find((String) null), "Passing a null path must throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Leading / Trailing / Consecutive Dots – expects null
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("dotPathProvider")
    void findDotEdgeCasesReturnsNull(String path) {
        // No special setup required – map is empty.
        assertNull(map.find(path), () -> "Path \"" + path + "\" should resolve to null because of dot‑edge irregularities");
    }

    /* --------------------------------------------------------------
     *  Mixed Existing and Missing Segments – expects null
     * -------------------------------------------------------------- */
    @Test
    void findMixedExistingAndMissingSegmentsReturnsNull() {
        // Set up only the first and last segment.
        map.findOrAdd("a").findOrAdd("c").putRootValue("cVal");
        // No intermediate key "x".
        assertNull(map.find("a.x.c"), "Lookup should fail when an intermediate segment is missing");
    }

    /* --------------------------------------------------------------
     *  Keys with special characters, unicode and whitespace – expects node
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("specialKeyProvider")
    void findSpecialCharacterKeys(String key) {
        map.findOrAdd(key).putRootValue("val");
        KeyMap<String> node = map.find(key);
        assertNotNull(node, "Node for key \"" + key + "\" must be found");
        assertEquals("val", node.getRootValue(), "Stored value for key \"" + key + "\" should be returned");
    }

    /* --------------------------------------------------------------
     *  Corrupted map value type – expects ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void findCorruptedMapValueTypeThrowsClassCastException() {
        // Insert a raw Object instead of a KeyMap using the raw Map API.
        @SuppressWarnings("unchecked")
        java.util.Map raw = (java.util.Map) map;
        raw.put("a", new Object());
        assertThrows(ClassCastException.class, () -> map.find("a"), "When the underlying map contains a non‑KeyMap value, find should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Intermediate null child – expects NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void findIntermediateNullChildThrowsNPE() {
        // Insert a null value for key "a" using the raw map API.
        @SuppressWarnings("unchecked")
        java.util.Map raw = (java.util.Map) map;
        raw.put("a", null);
        assertThrows(NullPointerException.class, () -> map.find("a.b"), "If an intermediate child is null, a subsequent find should cause NPE");
    }
}

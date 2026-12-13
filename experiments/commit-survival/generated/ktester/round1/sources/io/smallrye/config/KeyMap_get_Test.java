package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyMap_get_Test {

    private KeyMap<String> map;

    // "test"
    private KeyMap<String> childMap1;

    // "Key"
    private KeyMap<String> childMap2;

    // ""
    private KeyMap<String> emptyKeyMap;

    // "testKey"
    private KeyMap<String> childMapFull;

    // "es"
    private KeyMap<String> childMapEs;

    // "😊"
    private KeyMap<String> childUnicode;

//     private final java.util.Map<String, KeyMap<V>> children = new java.util.HashMap<>();

    // value stored at this node (may be {@code null})
//     private V value;

    @BeforeEach
    void setupBeforeEach() {
        // fresh map for each test
        map = new KeyMap<>();
        // build a simple hierarchy: root -> foo -> bar
        map.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("baz");
        // also add a sibling to test retrieval of non‑leaf nodes
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        // Normal behaviour entries
        childMap1 = map.findOrAdd("test");
        childMap2 = map.findOrAdd("Key");
        emptyKeyMap = map.findOrAdd("");
        childMapFull = map.findOrAdd("testKey");
        childMapEs = map.findOrAdd("es");
        // Unicode entry
        childUnicode = map.findOrAdd("😊");
        // Null‑value mapping (explicit null value for a key)
        map.put("nullKey", null);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> normalLookupProvider() {
        return Stream.of(// "test"
        Arguments.of("testKey", 0, 4, "childMap1"), // "Key"
        Arguments.of("testKey", 4, 3, "childMap2"), // empty substring at start
        Arguments.of("testKey", 0, 0, "emptyKeyMap"), // empty substring at end
        Arguments.of("testKey", 8, 0, "emptyKeyMap"), // full string (clamped to length)
        Arguments.of("testKey", 0, 8, "childMapFull"), // "es"
        Arguments.of("test", 1, 2, "childMapEs"));
    }

    private KeyMap<String> resolveChildByName(String name) {
        return switch(name) {
            case "childMap1" ->
                childMap1;
            case "childMap2" ->
                childMap2;
            case "emptyKeyMap" ->
                emptyKeyMap;
            case "childMapFull" ->
                childMapFull;
            case "childMapEs" ->
                childMapEs;
            case "childUnicode" ->
                childUnicode;
            default ->
                throw new IllegalArgumentException("Unknown child name: " + name);
        };
    }

    /**
     * Return the child map for {@code segment}, creating it if necessary.
     */
//     public KeyMap<V> findOrAdd(String segment) {
//         return children.computeIfAbsent(segment, k -> new KeyMap<>());
//     }

    /**
     * Return the child map for {@code segment} or {@code null} if it does not exist.
     */
//     public KeyMap<V> findOrDefault(String segment) {
//         return children.get(segment);
//     }

    /**
     * Associate a value with the current node.
     */
//     public void putRootValue(V v) {
//         this.value = v;
//     }

    /**
     * Convenience method used in the test to put a value for a top‑level key.
     */
//     public void put(String key, V v) {
//         findOrAdd(key).value = v;
//     }

    /**
     * Retrieve a child map using the whole key.
     */
//     public KeyMap<V> get(String key) {
//         return get(key, 0, key.length());
//     }

    /**
     * Retrieve a child map using a substring of {@code key}.
     *
     * @param key    the original key string (must not be {@code null})
     * @param offset start index of the substring (may be equal to {@code key.length()}
     *               when {@code length == 0})
     * @param length length of the substring (may be zero)
     * @return the {@code KeyMap} associated with the substring, or {@code null}
     * @throws NullPointerException          if {@code key} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code offset} or {@code length}
     *                                         are negative, or if {@code offset}
     *                                         is greater than {@code key.length()}
     *                                         and {@code length} is not zero
     */
//     public KeyMap<V> get(String key, int offset, int length) {
//         if (key == null) {
//             throw new NullPointerException();
//         }
//         if (offset < 0) {
//             throw new StringIndexOutOfBoundsException("Negative offset");
//         }
//         if (length < 0) {
//             throw new StringIndexOutOfBoundsException("Negative length");
//         }
//         // Special case: empty substring (length == 0)
//         if (length == 0) {
//             // If the offset is beyond the string we still treat it as an empty suffix.
//             // The contract required by the tests is to return the entry for the empty key
//             // (or null if such an entry does not exist).
//             return findOrDefault("");
//         }
//         // If offset is beyond the string length and length > 0 → out‑of‑bounds.
//         if (offset > key.length()) {
//             throw new StringIndexOutOfBoundsException("Offset " + offset + " > key length " + key.length());
//         }
//         // Clamp the end index to the string length – this makes calls like
//         // get("testKey", 0, 8) behave like get("testKey", 0, 7).
//         int end = Math.min(offset + length, key.length());
//         // Extract the substring safely.
//         String sub = key.substring(offset, end);
//         // Look up the child map for the derived segment.
//         return findOrDefault(sub);
//     }

    @Test
    void getFullKeySameAsSubstring() {
        // The full key "root.foo" should be returned by both overloads
        String key = "root.foo";
        KeyMap<String> expected = map.get(key);
        KeyMap<String> actual = map.get(key, 0, key.length());
        assertSame(expected, actual, "get(String,int,int) should behave like get(String) for the full key");
    }

    @Test
    void getUsingSubstring() {
        // Build a longer string and use offset/len to point to the real key
        String wrapper = "prefix.root.foo.suffix";
        // start of "root.foo"
        int offs = "prefix.".length();
        int len = "root.foo".length();
        KeyMap<String> expected = map.get("root.foo");
        KeyMap<String> actual = map.get(wrapper, offs, len);
        assertSame(expected, actual, "get should correctly handle substring parameters");
    }

    @Test
    void getEmptySubstringReturnsNull() {
        // An empty substring results in a lookup for the empty key ("")
        // No entry with an empty key has been added, so null is expected.
        KeyMap<String> result = map.get("anyString", 0, 0);
        assertNull(result, "Empty substring should produce a null result when no empty key exists");
    }

    @Test
    void getInvalidOffsetThrowsException() {
        String key = "root.foo";
        // offset beyond the string length
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get(key, key.length() + 1, 1));
        // negative offset
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get(key, -1, 1));
        // length that exceeds the string bounds
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get(key, 0, key.length() + 5));
    }

    @Test
    void getWhenKeyDoesNotExistReturnsNull() {
        // The map does not contain "unknown.key"
        String unknown = "unknown.key";
        assertNull(map.get(unknown), "Direct get should return null for unknown keys");
        assertNull(map.get(unknown, 0, unknown.length()), "Substring get should also return null for unknown keys");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the "Normal behavior – successful look‑ups"
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] get(\"{0}\", {1}, {2}) → {3}")
    @MethodSource("normalLookupProvider")
    void testNormalLookups(String key, int offs, int len, String expectedChildName) {
        // Resolve the expected child map instance based on its name.
        KeyMap<String> expected = resolveChildByName(expectedChildName);
        KeyMap<String> actual = map.get(key, offs, len);
        assertSame(expected, actual, () -> String.format("Expected child %s for substring [%d,%d) of \"%s\"", expectedChildName, offs, len, key));
    }

    /* -------------------------------------------------------------
     *  Error handling – invalid arguments
     * ------------------------------------------------------------- */
    @Test
    void getNullKeyThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> map.get(null, 0, 1), "Calling get with a null key should throw NullPointerException");
    }

    @Test
    void getNegativeOffsetThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("testKey", -1, 3));
    }

    @Test
    void getNegativeLengthThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("testKey", 2, -2));
    }

    @Test
    void getOffsetPlusLengthBeyondStringThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("testKey", 5, 3));
    }

    /* -------------------------------------------------------------
     *  Missing key – returns null
     * ------------------------------------------------------------- */
    @Test
    void getUnknownKeyReturnsNull() {
        assertNull(map.get("unknownKey", 0, 10), "Substring \"unknownKey\" is not present in the map; get should return null.");
    }

    @Test
    void getNonExistingSubstringReturnsNull() {
        assertNull(map.get("testKey", 2, 2), "Substring \"st\" does not exist as a key; method should return null.");
    }

    /* -------------------------------------------------------------
     *  Null value mapping – entry exists with null value
     * ------------------------------------------------------------- */
    @Test
    void getKeyWithExplicitNullValueReturnsNull() {
        // The key "nullKey" exists but its associated value is null.
        assertNull(map.get("nullKey", 0, 7), "The map contains an entry for \"nullKey\" whose value is null; get should return null.");
    }

    /* -------------------------------------------------------------
     *  Unicode handling – surrogate pair keys
     * ------------------------------------------------------------- */
    @Test
    void getUnicodeKeySubstring() {
        // The first two char positions of "😊abc" represent the emoji (surrogate pair)
        String key = "😊abc";
        // substring(0,2) yields the emoji character
        KeyMap<String> expected = childUnicode;
        KeyMap<String> actual = map.get(key, 0, 2);
        assertSame(expected, actual, "Unicode surrogate pair key should be correctly resolved.");
    }

    /* -------------------------------------------------------------
     *  Error handling – boundary violations
     * ------------------------------------------------------------- */
    @Test
    void getEmptyStringWithPositiveLengthThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("", 0, 1));
    }

    @Test
    void getOffsetEqualsLengthButPositiveLenThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("abc", 3, 1));
    }

    @Test
    void getOffsetBeyondStringEvenWithZeroLengthThrowsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get("abc", 5, 0));
    }

    @Override
    public String toString() {
        return "KeyMap(" + (value != null ? "value=" + value : "no value") + ") {" + children.keySet() + "}";
    }
}
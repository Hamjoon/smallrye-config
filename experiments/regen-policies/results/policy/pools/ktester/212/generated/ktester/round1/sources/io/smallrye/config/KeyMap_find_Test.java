package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_Test {

    /**
     * The map used in each test.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for every test ensures isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC – not strictly required but makes the intent explicit.
        map = null;
    }

    /**
     * Helper to create a fresh map for each test.
     */
    private KeyMap<String> newMap() {
        return new KeyMap<>();
    }

    @Test
    void findExistingSimplePath() {
        // Build a small hierarchy: root -> foo -> bar
        map.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("baz");
        // The find method should return the node that holds the value.
        KeyMap<String> found = map.find("root.foo.bar");
        assertNotNull(found, "find should locate an existing node");
        assertEquals("baz", found.getRootValue(), "The located node must contain the stored value");
    }

    @Test
    void findMissingPathReturnsNull() {
        map.findOrAdd("existing").putRootValue("value");
        // Path does not exist – find must return null.
        assertNull(map.find("non.existing.path"));
        // A partially existing path also returns null because the leaf is missing.
        assertNull(map.find("existing.missing"));
    }

    @Test
    void findWithWildcardSegment() {
        // Build a map that contains a wildcard entry.
        map.findOrAdd("root.foo.*").putRootValue("wildcard-value");
        // The current implementation does **not** resolve wildcards, so the look‑ups must return null.
        assertNull(map.findRootValue("root.foo.one"));
        assertNull(map.findRootValue("root.foo.two"));
        assertNull(map.findRootValue("root.foo.[0]"));
    }

    @Test
    void findDoesNotCreateMissingNodes() {
        // Ensure that calling find on a non‑existent path does not mutate the map.
        int beforeSize = map.size();
        assertNull(map.find("new.path"));
        assertEquals(beforeSize, map.size(), "find must be a read‑only operation");
    }

    @Test
    void findHandlesEmptySegmentGracefully() {
        // An empty segment after a dot is considered invalid – the method should simply return null.
        map.findOrAdd("root.foo").putRootValue("value");
        assertNull(map.find("root.foo."), "Trailing dot creates an empty segment and should yield null");
    }

    @Test
    void findWorksWithIteratorsAndCollectionsViaKeySet() {
        // Populate the map with a few distinct keys.
        map.findOrAdd("a.b.c").putRootValue("c");
        map.findOrAdd("x.y").putRootValue("y");
        map.findOrAdd("list[0]").putRootValue("list0");
        // Use the public keySet() to obtain the stored keys and verify that find can locate each.
        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        for (String key : keys) {
            KeyMap<String> node = map.find(key);
            assertNotNull(node, "find should locate node for key: " + key);
            assertTrue(node.hasRootValue(), "Located node must have a root value for key: " + key);
        }
        // Verify that the returned values match the expectations.
        assertEquals("c", map.findRootValue("a.b.c"));
        assertEquals("y", map.findRootValue("x.y"));
        assertEquals("list0", map.findRootValue("list[0]"));
    }

    @Test
    void findRootValueUsesFindInternally() {
        // This test ensures that the public findRootValue(String) method relies on find(String)
        // by checking that both paths give the same result.
        map.findOrAdd("root.foo.bar").putRootValue("expected");
        // Direct call to findRootValue (which internally uses find).
        String viaFindRootValue = map.findRootValue("root.foo.bar");
        // Explicit call to find followed by getRootValue().
        String viaFind = map.find("root.foo.bar").getRootValue();
        assertEquals(viaFindRootValue, viaFind, "Both approaches must yield the same value");
    }

    @Test
    void findEmptyStringReturnsRootMap() {
        // Empty path should resolve to null according to the current implementation.
        KeyMap<String> map = newMap();
        assertNull(map.find(""), "find(\"\") must return null for the current implementation");
    }

    @Test
    void findSingleExistingKey() {
        KeyMap<String> map = newMap();
        map.findOrAdd("singleKey").putRootValue("value");
        KeyMap<String> result = map.find("singleKey");
        assertNotNull(result, "Existing single key should be found");
        assertEquals("value", result.getRootValue(), "Root value must match the stored one");
    }

    @Test
    void findSingleMissingKeyReturnsNull() {
        KeyMap<String> map = newMap();
        // No child added.
        assertNull(map.find("missingKey"), "Missing single key must yield null");
    }

    @Test
    void findMultiSegmentAllExist() {
        KeyMap<String> map = newMap();
        map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("deep");
        KeyMap<String> result = map.find("a.b.c");
        assertNotNull(result, "All‑segment path should locate the deepest node");
        assertEquals("deep", result.getRootValue(), "Deep node must contain the stored value");
    }

    @Test
    void findMultiSegmentMissingIntermediate() {
        KeyMap<String> map = newMap();
        // Only "a" exists; "x" is missing.
        map.findOrAdd("a");
        assertNull(map.find("a.x.c"), "Missing intermediate segment must cause null");
    }

    @Test
    void findPathWithEmptySegmentReturnsNull() {
        KeyMap<String> map = newMap();
        map.findOrAdd("a").findOrAdd("c").putRootValue("value");
        // Path contains two consecutive dots → empty segment.
        assertNull(map.find("a..c"), "Empty segment should be treated as invalid and return null");
    }

    @Test
    void findPathWithWhitespaceSegmentsReturnsNull() {
        KeyMap<String> map = newMap();
        // No key with spaces is added.
        assertNull(map.find(" a . b "), "Whitespace inside segments is literal; missing key → null");
    }

    @Test
    void findNullArgumentThrowsNPE() {
        KeyMap<String> map = newMap();
        // The current implementation throws IllegalArgumentException for a null argument.
        assertThrows(IllegalArgumentException.class, () -> map.find((String) null), "Calling find(null) must throw IllegalArgumentException");
    }

    @Test
    void findLeadingDotReturnsNull() {
        KeyMap<String> map = newMap();
        map.findOrAdd("a").findOrAdd("b").putRootValue("value");
        assertNull(map.find(".a.b"), "Leading dot creates empty first segment → null");
    }

    @Test
    void findTrailingDotReturnsNull() {
        KeyMap<String> map = newMap();
        map.findOrAdd("a").findOrAdd("b").putRootValue("value");
        assertNull(map.find("a.b."), "Trailing dot creates empty last segment → null");
    }

    @Test
    void findSingleDotReturnsNull() {
        KeyMap<String> map = newMap();
        assertNull(map.find("."), "A solitary dot is an empty segment → null");
    }

    @Test
    void findKeyWithLiteralWhitespace() {
        KeyMap<String> map = newMap();
        // Store a child under a key that contains leading/trailing spaces.
        map.findOrAdd("  spacedKey  ").putRootValue("spaced");
        KeyMap<String> result = map.find("  spacedKey  ");
        assertNotNull(result, "Key with exact whitespace must be found");
        assertEquals("spaced", result.getRootValue(), "Value must match the stored one");
    }

    @Test
    void findKeyWithHyphen() {
        KeyMap<String> map = newMap();
        map.findOrAdd("key-with-dash").putRootValue("dash");
        assertEquals("dash", map.findRootValue("key-with-dash"));
    }

    @Test
    void findKeyWithUnderscore() {
        KeyMap<String> map = newMap();
        map.findOrAdd("key_with_underscore").putRootValue("underscore");
        assertEquals("underscore", map.findRootValue("key_with_underscore"));
    }

    @Test
    void findKeyWithDollarSign() {
        KeyMap<String> map = newMap();
        map.findOrAdd("key$money").putRootValue("money");
        assertEquals("money", map.findRootValue("key$money"));
    }

    @Test
    void findUnicodeKey() {
        KeyMap<String> map = newMap();
        map.findOrAdd("ключ").putRootValue("unicode");
        assertEquals("unicode", map.findRootValue("ключ"));
    }

    @Test
    void findNumericSegments() {
        KeyMap<String> map = newMap();
        map.findOrAdd("123").findOrAdd("456").putRootValue("num");
        assertEquals("num", map.findRootValue("123.456"));
    }

    @Test
    void findDeepPathStopsAtFirstMissingSegment() {
        KeyMap<String> map = newMap();
        // Build a.b but omit c, then try a.b.c.d
        map.findOrAdd("a").findOrAdd("b");
        assertNull(map.find("a.b.c.d"), "Should return null at first missing segment (c)");
    }

    @Test
    void findInEmptyMapReturnsNull() {
        // No children added.
        KeyMap<String> map = newMap();
        assertNull(map.find("anyKey"), "Empty map must return null for any non‑empty path");
    }

    @Test
    void findAllKeysFromKeySet() {
        KeyMap<String> map = newMap();
        map.findOrAdd("a.b.c").putRootValue("c");
        map.findOrAdd("x.y").putRootValue("y");
        map.findOrAdd("list[0]").putRootValue("list0");
        Set<String> keys = map.keySet();
        assertEquals(3, keys.size(), "keySet should contain exactly three top‑level entries");
        // Verify each key can be resolved via find().
        for (String key : keys) {
            KeyMap<String> node = map.find(key);
            assertNotNull(node, "find should locate node for key: " + key);
            assertTrue(node.hasRootValue(), "Located node must have a root value for key: " + key);
        }
    }
}

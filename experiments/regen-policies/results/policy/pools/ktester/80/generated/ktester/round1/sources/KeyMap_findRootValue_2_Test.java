package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_2_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up for the current implementation
        map = null;
    }

    @Test
    void findRootValue_simplePath() {
        // arrange
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        // act
        String foo = map.findRootValue(new NameIterator("root.foo"));
        String bar = map.findRootValue(new NameIterator("root.bar"));
        // assert
        assertEquals("fooValue", foo);
        assertEquals("barValue", bar);
    }

    @Test
    void findRootValue_wildcardResolution() {
        // arrange – build a map that contains a wildcard entry
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("wildcardValue");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("specificValue");
        // act – resolve both a wildcard match and a more specific match
        String wildcard = map.findRootValue(new NameIterator("root.foo.bar.any"));
        String specific = map.findRootValue(new NameIterator("root.foo.bar.any.baz"));
        // assert
        assertEquals("wildcardValue", wildcard);
        assertEquals("specificValue", specific);
    }

    @Test
    void findRootValue_emptySegmentIsIgnored() {
        // arrange – a map with a wildcard under “root.foo”
        map.findOrAdd("root.foo.*").putRootValue("value");
        // act – path that contains an empty segment after a dot
        String result = map.findRootValue(new NameIterator("root.foo."));
        // assert – empty segment should not match anything, therefore null
        assertNull(result);
    }

    @Test
    void findRootValue_quotedSegmentIsTreatedAsLiteral() {
        // arrange – a key that contains a dot inside quotes
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quotedValue");
        // act – resolve using the same quoted representation
        String result = map.findRootValue(new NameIterator("foo.\"bar.bar\".baz"));
        // assert
        assertEquals("quotedValue", result);
    }

    @Test
    void findRootValue_usingIteratorOverList() {
        // arrange – same data as in other tests but added via a List
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").collect(java.util.stream.Collectors.toList())).putRootValue("listWildcard");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").collect(java.util.stream.Collectors.toList())).putRootValue("listSpecific");
        // act
        String wildcard = map.findRootValue(new NameIterator("root.foo.bar.something"));
        String specific = map.findRootValue(new NameIterator("root.foo.bar.something.baz"));
        // assert
        assertEquals("listWildcard", wildcard);
        assertEquals("listSpecific", specific);
    }

    @Test
    void findRootValue_invalidNameIteratorThrows() {
        // act & assert – null name should cause an exception from NameIterator constructor
        assertThrows(IllegalArgumentException.class, () -> {
            new NameIterator(null);
        });
        // act & assert – position not at a delimiter should cause an exception
        assertThrows(IllegalArgumentException.class, () -> {
            // position 2 is not a '.' in "ab.c"
            new NameIterator("ab.c", 2);
        });
    }

    /**
     * When the NameIterator is empty (represents the root of the map) and the root node
     * has a root value, findRootValue should return that value.
     */
    @Test
    void findRootValue_emptyIteratorRootValue() {
        // arrange – set a root value on the map itself
        map.putRootValue("rootVal");
        // act
        String result = map.findRootValue(new NameIterator(""));
        // assert
        assertEquals("rootVal", result);
    }

    /**
     * A single‑segment path that exists and whose node holds a root value should return that value.
     */
    @Test
    void findRootValue_singleSegmentPathWithRoot() {
        // arrange
        map.findOrAdd("single").putRootValue("singleVal");
        // act
        String result = map.findRootValue(new NameIterator("single"));
        // assert
        assertEquals("singleVal", result);
    }

    /**
     * A multi‑segment path that exists (a → b → c) and whose terminal node has a root value
     * should return that value.
     */
    @Test
    void findRootValue_multiSegmentPathWithRoot() {
        // arrange
        map.findOrAdd("a", "b", "c").putRootValue("deepVal");
        // act
        String result = map.findRootValue(new NameIterator("a.b.c"));
        // assert
        assertEquals("deepVal", result);
    }

    /**
     * When the path exists but the terminal node does not have a root value,
     * findRootValue must return null.
     */
    @Test
    void findRootValue_existingPathWithoutRootValue() {
        // arrange – create the path but do NOT set a root value
        map.findOrAdd("x", "y");
        // act
        String result = map.findRootValue(new NameIterator("x.y"));
        // assert
        assertNull(result);
    }

    /**
     * If the supplied NameIterator points to a path that is not present in the map,
     * the method should return null.
     */
    @Test
    void findRootValue_nonExistingPath() {
        // act – no setup for this path
        String result = map.findRootValue(new NameIterator("non.existent.path"));
        // assert
        assertNull(result);
    }

    /**
     * NameIterator may contain empty segments (consecutive delimiters). The implementation
     * should treat empty segments as legitimate keys; the test verifies that a path
     * "a" → "" → "b" can store and retrieve a root value.
     */
    @Test
    void findRootValue_pathWithEmptySegments() {
        // arrange – note the empty string as a key segment
        map.findOrAdd("a", "", "b").putRootValue("abVal");
        // act
        String result = map.findRootValue(new NameIterator("a..b"));
        // assert
        assertEquals("abVal", result);
    }

    /**
     * Only the deepest node holds a root value; intermediate nodes have none.
     * findRootValue must traverse the full depth and return the leaf's root value.
     */
    @Test
    void findRootValue_deepNestingNoRootAtIntermediateNodes() {
        // arrange – create deep hierarchy, root value only on the leaf
        map.findOrAdd("lvl1", "lvl2", "lvl3", "lvl4").putRootValue("leafVal");
        // act
        String result = map.findRootValue(new NameIterator("lvl1.lvl2.lvl3.lvl4"));
        // assert
        assertEquals("leafVal", result);
    }

    /**
     * Calling findRootValue must not modify the map structure.
     * After the lookup the map should still contain the same keys and the same root value.
     */
    @Test
    void findRootValue_immutabilityAfterLookup() {
        // arrange
        map.findOrAdd("immutable", "test").putRootValue("immutableVal");
        // capture a snapshot of the key set before lookup
        var keysBefore = map.keySet().toArray(new String[0]);
        // act
        String result = map.findRootValue(new NameIterator("immutable.test"));
        assertEquals("immutableVal", result);
        // assert – map structure unchanged
        var keysAfter = map.keySet().toArray(new String[0]);
        assertArrayEquals(keysBefore, keysAfter, "Key set should be unchanged after findRootValue");
        // also verify the root value is still present
        assertEquals("immutableVal", map.findOrAdd("immutable", "test").getRootValue(), "Root value must remain after lookup");
    }

    /**
     * Passing a null NameIterator to findRootValue should result in a NullPointerException
     * because the method dereferences the argument without a null‑check.
     */
    @Test
    void findRootValue_nullNameIterator() {
        // act & assert
        assertThrows(NullPointerException.class, () -> map.findRootValue((NameIterator) null));
    }
}

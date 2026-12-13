package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class KeyMapTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (including constructors) extracted from KeyMap
     * ---------------------------------------------------------------------- */
    // Constructors
    // public KeyMap(final int initialCapacity, final float loadFactor)
    // public KeyMap(final int initialCapacity)
    // public KeyMap()
    //
    // Public instance methods
    // public KeyMap<V> get(final String key, int offs, int len)
    // public KeyMap<V> getAny()
    // public KeyMap<V> getOrCreateAny()
    // public KeyMap<V> putAny(KeyMap<V> any)
    // public KeyMap<V> putAnyIfAbsent(KeyMap<V> any)
    // public boolean hasRootValue()
    // public V getRootValue()
    // public V getRootValueOrDefault(final V defaultVal)
    // public V getOrComputeRootValue(final Supplier<V> supplier)
    // public V removeRootValue()
    // public V putRootValue(final V rootValue)
    // public KeyMap<V> find(final String path)
    // public KeyMap<V> find(final NameIterator ni)
    // public KeyMap<V> find(final Iterator<String> iter)
    // public KeyMap<V> find(final Iterable<String> i)
    // public KeyMap<V> findOrAdd(final String path)
    // public KeyMap<V> findOrAdd(final NameIterator path)
    // public KeyMap<V> findOrAdd(final Iterator<String> iter)
    // public KeyMap<V> findOrAdd(final Iterable<String> i)
    // public KeyMap<V> findOrAdd(final String... keys)
    // public KeyMap<V> findOrAdd(final String[] keys, int off, int len)
    // public V findRootValue(final String path)
    // public V findRootValue(final NameIterator ni)
    // public boolean hasRootValue(final String path)
    // public boolean hasRootValue(final NameIterator ni)
    // public boolean hasRootValue(final Iterable<String> i)
    // public <P, V2> KeyMap<V2> map(P param, BiFunction<P, V, V2> conversion)
    // public <V2> KeyMap<V2> map(Function<V, V2> conversion)
    // public void putAll(final KeyMap<V> m)
    // public void putAll(final Map<? extends String, ? extends KeyMap<V>> m)
    // public Set<String> keySet()
    // public StringBuilder toString(StringBuilder b)
    // public String toString()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructors() {
        KeyMap<String> km1 = new KeyMap<>(10, 0.75f);
        assertNotNull(km1);
        KeyMap<String> km2 = new KeyMap<>(5);
        assertNotNull(km2);
        KeyMap<String> km3 = new KeyMap<>();
        assertNotNull(km3);
    }

    @Test
    public void testRootValueOperations() {
        KeyMap<String> km = new KeyMap<>();

        // initially no root value
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
        assertEquals("default", km.getRootValueOrDefault("default"));

        // putRootValue should store value and return previous (null)
        assertNull(km.putRootValue("root"));
        assertTrue(km.hasRootValue());
        assertEquals("root", km.getRootValue());

        // getOrComputeRootValue should NOT recompute when value already present
        Supplier<String> supplier = () -> {
            throw new AssertionError("Supplier should not be called when value exists");
        };
        assertEquals("root", km.getOrComputeRootValue(supplier));

        // removeRootValue should return old value and clear it
        assertEquals("root", km.removeRootValue());
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());

        // getOrComputeRootValue should compute when absent
        Supplier<String> compute = () -> "computed";
        assertEquals("computed", km.getOrComputeRootValue(compute));
        assertTrue(km.hasRootValue());
        assertEquals("computed", km.getRootValue());
    }

    @Test
    public void testAnyNodeHandling() {
        KeyMap<String> km = new KeyMap<>();

        // initially any is null
        assertNull(km.getAny());

        // getOrCreateAny creates a new any node
        KeyMap<String> any1 = km.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, km.getAny());

        // subsequent calls return the same instance
        assertSame(any1, km.getOrCreateAny());

        // putAny replaces the any node and returns the old one
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> oldAny = km.putAny(newAny);
        assertSame(any1, oldAny);
        assertSame(newAny, km.getAny());

        // putAnyIfAbsent does not replace when already present
        KeyMap<String> anotherAny = new KeyMap<>();
        assertSame(newAny, km.putAnyIfAbsent(anotherAny));
        assertSame(newAny, km.getAny());

        // putAnyIfAbsent replaces when absent
        km.putAny(null);
        assertNull(km.getAny());
        assertNull(km.putAnyIfAbsent(anotherAny));
        assertSame(anotherAny, km.getAny());
    }

    @Test
    public void testGetWithSubstringParameters() {
        KeyMap<String> km = new KeyMap<>();
        km.put("first", new KeyMap<>());
        km.put("second", new KeyMap<>());

        // Using get(String, int, int) should delegate to get(String)
        KeyMap<String> result = km.get("first", 0, 5);
        assertNotNull(result);
        assertSame(km.get("first"), result);

        // Edge case: offs/len out of bounds should throw StringIndexOutOfBoundsException
        try {
            km.get("first", 10, 2);
            fail("Expected StringIndexOutOfBoundsException");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected
        }
    }

    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a.b.c").putRootValue("value");

        // find should locate the node
        KeyMap<String> found = km.find("a.b.c");
        assertNotNull(found);
        assertEquals("value", found.getRootValue());

        // find with NameIterator
        NameIterator ni = new NameIterator("a.b.c");
        assertSame(found, km.find(ni));

        // find with iterator
        List<String> parts = Arrays.asList("a", "b", "c");
        assertSame(found, km.find(parts.iterator()));
    }

    @Test
    public void testFindWithWildcardAndIndexSegments() {
        KeyMap<String> km = new KeyMap<>();
        // Create structure: list[0] = "zero", list[*] = "any"
        km.findOrAdd("list[0]").putRootValue("zero");
        km.findOrAdd("list[*]").putRootValue("any");

        // Wildcard path should return the wildcard node
        assertEquals("any", km.find("list[*]").getRootValue());

        // Index path should return the specific node
        assertEquals("zero", km.find("list[0]").getRootValue());

        // Using "*" as a segment should resolve to any node at that level
        km.getOrCreateAny().putRootValue("globalAny");
        assertEquals("globalAny", km.find("*").getRootValue());
    }

    @Test
    public void testFindRootValueAndHasRootValueWithPath() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("x.y").putRootValue("xy");
        km.findOrAdd("z").putRootValue("zVal");

        assertTrue(km.hasRootValue("x.y"));
        assertEquals("xy", km.findRootValue("x.y"));

        assertTrue(km.hasRootValue("z"));
        assertEquals("zVal", km.findRootValue("z"));

        assertFalse(km.hasRootValue("non.existing"));
        assertNull(km.findRootValue("non.existing"));
    }

    @Test
    public void testMapConversion() {
        KeyMap<Integer> km = new KeyMap<>();
        km.putRootValue(10);
        km.findOrAdd("child").putRootValue(20);
        km.getOrCreateAny().putRootValue(5);

        // Convert Integer -> String
        Function<Integer, String> conv = Object::toString;
        KeyMap<String> mapped = km.map(conv);

        // Verify root values converted
        assertEquals("10", mapped.getRootValue());
        assertEquals("20", mapped.find("child").getRootValue());
        assertEquals("5", mapped.getAny().getRootValue());

        // Verify the structure (keys) is preserved
        Set<String> originalKeys = km.keySet();
        Set<String> mappedKeys = mapped.keySet();
        assertEquals(originalKeys, mappedKeys);
    }

    @Test
    public void testPutAllMergesMapsIncludingAny() {
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("a").putRootValue("A");
        src.findOrAdd("b.c").putRootValue("BC");
        src.getOrCreateAny().putRootValue("ANY_SRC");

        KeyMap<String> dst = new KeyMap<>();
        dst.findOrAdd("a").putRootValue("OLD_A");
        dst.findOrAdd("b").putRootValue("B_OLD");
        dst.getOrCreateAny().putRootValue("ANY_DST");

        dst.putAll(src);

        // Existing keys should keep their own root values unless overwritten by src's sub‑maps
        assertEquals("OLD_A", dst.find("a").getRootValue()); // root value unchanged
        assertEquals("BC", dst.find("b.c").getRootValue()); // new sub‑key added
        assertEquals("ANY_DST", dst.getAny().getRootValue()); // any node root value unchanged
        // src's any node values should be merged into dst's any node
        assertEquals("ANY_SRC", dst.getAny().findRootValue("")); // same any node now contains src's value as child
    }

    @Test
    public void testKeySetGeneratesCompositeKeys() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a.b").putRootValue("ab");
        km.findOrAdd("a.c").putRootValue("ac");
        km.findOrAdd("list[0]").putRootValue("zero");
        km.findOrAdd("list[*]").putRootValue("any");

        Set<String> keys = km.keySet();

        // Expected composite keys
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a.b", "a.c",
                "list[0]", "list[*]"
        ));
        assertEquals(expected, keys);
    }

    @Test
    public void testToStringRepresentation() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("root");
        km.findOrAdd("child").putRootValue("cval");
        km.getOrCreateAny().putRootValue("anyval");

        String str = km.toString();

        // Basic checks – should contain class name and values
        assertTrue(str.startsWith("KeyMap("));
        assertTrue(str.contains("value=root"));
        assertTrue(str.contains("child=>"));
        assertTrue(str.contains("(any)=>"));
        assertTrue(str.endsWith("}"));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindWithEmptySegmentReturnsNull() {
        KeyMap<String> km = new KeyMap<>();
        // Path with two dots creates an empty segment ("a..b")
        assertNull(km.find("a..b"));
    }

    @Test
    public void testFindOrAddCreatesIntermediateAnyNodesWhenWildcardUsed() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("x.*.y").putRootValue("wildcard");

        // The middle segment should be the any node
        KeyMap<String> anyNode = km.find("x.*");
        assertNotNull(anyNode);
        assertEquals("wildcard", anyNode.find("y").getRootValue());
    }

    @Test
    public void testFindOrAddWithInvalidIndexSegmentFallsBackToPlainKey() {
        KeyMap<String> km = new KeyMap<>();
        // Invalid index because it contains letters
        km.findOrAdd("arr[foo]").putRootValue("invalid");
        // Should be stored under the literal key "arr[foo]"
        assertEquals("invalid", km.find("arr[foo]").getRootValue());
    }

    @Test
    public void testGetOrComputeRootValueSupplierThrowsExceptionPropagates() {
        KeyMap<String> km = new KeyMap<>();
        Supplier<String> badSupplier = () -> {
            throw new IllegalStateException("boom");
        };
        try {
            km.getOrComputeRootValue(badSupplier);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    @Test
    public void testMapWithParamBiFunctionHandlesNullValuesCorrectly() {
        KeyMap<Integer> km = new KeyMap<>();
        km.putRootValue(null); // explicit null root value
        km.findOrAdd("sub").putRootValue(2);

        BiFunction<String, Integer, String> conversion = (p, v) -> (v == null ? p + ":null" : p + ":" + v);
        KeyMap<String> mapped = km.map("prefix", conversion);

        // Root null should be converted using the param
        assertEquals("prefix:null", mapped.getRootValue());

        // Sub node non‑null conversion
        assertEquals("prefix:2", mapped.find("sub").getRootValue());
    }

    @Test
    public void testPutAllWithStandardMapDoesNotCastToKeyMap() {
        KeyMap<String> km = new KeyMap<>();
        Map<String, KeyMap<String>> plainMap = new HashMap<>();
        plainMap.put("plain", new KeyMap<>());
        km.putAll(plainMap); // should delegate to HashMap.putAll without special handling
        assertNotNull(km.get("plain"));
    }

    @Test
    public void testKeySetDoesNotIncludeNonLeafSegmentsWithoutRootValue() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("parent.child").putRootValue("leaf");
        // "parent" itself has no root value, so it should not appear as a key
        Set<String> keys = km.keySet();
        assertFalse(keys.contains("parent"));
        assertTrue(keys.contains("parent.child"));
    }
}

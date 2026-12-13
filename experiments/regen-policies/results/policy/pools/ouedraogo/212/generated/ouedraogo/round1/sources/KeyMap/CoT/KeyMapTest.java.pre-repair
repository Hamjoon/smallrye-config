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

    /* --------------------------------------------------------------
     *  1. List of public methods (including constructors)
     * -------------------------------------------------------------- */
    // Constructors
    //   KeyMap(int initialCapacity, float loadFactor)
    //   KeyMap(int initialCapacity)
    //   KeyMap()
    //
    // Public instance methods
    //   KeyMap<V> get(String key, int offs, int len)
    //   KeyMap<V> getAny()
    //   KeyMap<V> getOrCreateAny()
    //   KeyMap<V> putAny(KeyMap<V> any)
    //   KeyMap<V> putAnyIfAbsent(KeyMap<V> any)
    //   boolean hasRootValue()
    //   V getRootValue()
    //   V getRootValueOrDefault(V defaultVal)
    //   V getOrComputeRootValue(Supplier<V> supplier)
    //   V removeRootValue()
    //   V putRootValue(V rootValue)
    //   KeyMap<V> find(String path)
    //   KeyMap<V> find(NameIterator ni)
    //   KeyMap<V> find(Iterator<String> iter)
    //   KeyMap<V> find(Iterable<String> i)
    //   KeyMap<V> findOrAdd(String path)
    //   KeyMap<V> findOrAdd(NameIterator path)
    //   KeyMap<V> findOrAdd(Iterator<String> iter)
    //   KeyMap<V> findOrAdd(Iterable<String> i)
    //   KeyMap<V> findOrAdd(String... keys)
    //   KeyMap<V> findOrAdd(String[] keys, int off, int len)
    //   V findRootValue(String path)
    //   V findRootValue(NameIterator ni)
    //   boolean hasRootValue(String path)
    //   boolean hasRootValue(NameIterator ni)
    //   boolean hasRootValue(Iterable<String> i)
    //   <P,V2> KeyMap<V2> map(P param, BiFunction<P,V,V2> conversion)
    //   <V2> KeyMap<V2> map(Function<V,V2> conversion)
    //   void putAll(KeyMap<V> m)
    //   void putAll(Map<? extends String,? extends KeyMap<V>> m)
    //   Set<String> keySet()
    //   StringBuilder toString(StringBuilder b)
    //   String toString()


    /* --------------------------------------------------------------
     *  2. Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> km = new KeyMap<>();
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());

        km.putRootValue("root");
        assertTrue(km.hasRootValue());
        assertEquals("root", km.getRootValue());

        String removed = km.removeRootValue();
        assertEquals("root", removed);
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
    }

    @Test
    public void testGetOrComputeRootValue() {
        KeyMap<Integer> km = new KeyMap<>();
        Supplier<Integer> supplier = new Supplier<Integer>() {
            int count = 0;
            @Override
            public Integer get() {
                return ++count;
            }
        };
        Integer first = km.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(1), first);
        // second call must not invoke supplier again
        Integer second = km.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(1), second);
    }

    @Test
    public void testGetAnyAndPutAny() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.getAny());

        KeyMap<String> anyMap = new KeyMap<>();
        anyMap.putRootValue("anyRoot");
        km.putAny(anyMap);
        assertSame(anyMap, km.getAny());

        KeyMap<String> old = km.putAnyIfAbsent(new KeyMap<>());
        assertSame(anyMap, old);
        assertSame(anyMap, km.getAny());

        KeyMap<String> replaced = km.putAny(new KeyMap<>());
        assertSame(anyMap, replaced);
        assertNotSame(anyMap, km.getAny());
    }

    @Test
    public void testGetWithOffsets() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("value");
        // retrieve the same map using substring offsets
        KeyMap<String> sub = km.get("abcde", 1, 3); // substring "bcd"
        // Since "bcd" does not exist, result should be null
        assertNull(sub);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testGetWithInvalidOffsetsThrows() {
        KeyMap<String> km = new KeyMap<>();
        km.get("abc", 2, 5); // offs+len > length
    }

    @Test
    public void testFindAndFindOrAddWithSimplePath() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a.b.c").putRootValue("leaf");
        KeyMap<String> found = km.find("a.b.c");
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // wildcard any node
        km.findOrAdd("x.*.y").putRootValue("wild");
        KeyMap<String> anyNode = km.find("x.*.y");
        assertNotNull(anyNode);
        assertEquals("wild", anyNode.getRootValue());
    }

    @Test
    public void testFindWithBracketNotation() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("list[0]").putRootValue("zero");
        km.findOrAdd("list[1]").putRootValue("one");
        km.findOrAdd("list[*]").putRootValue("any");

        assertEquals("zero", km.find("list[0]").getRootValue());
        assertEquals("one", km.find("list[1]").getRootValue());
        assertEquals("any", km.find("list[2]").getRootValue()); // falls back to any
    }

    @Test
    public void testFindRootValueAndHasRootValue() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("config.prop").putRootValue("value");
        assertTrue(km.hasRootValue("config.prop"));
        assertEquals("value", km.findRootValue("config.prop"));
        assertFalse(km.hasRootValue("config.missing"));
        assertNull(km.findRootValue("config.missing"));
    }

    @Test
    public void testMapConversion() {
        // Build a map with a few root values
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("root");
        km.findOrAdd("a").putRootValue("alpha");
        km.findOrAdd("b.c").putRootValue("beta");

        // Convert each String root value to its length (Integer)
        BiFunction<Object, String, Integer> conversion = (p, v) -> v.length();
        KeyMap<Integer> mapped = km.map(new Object(), conversion);

        assertEquals(Integer.valueOf(4), mapped.getRootValue()); // "root".length()
        assertEquals(Integer.valueOf(5), mapped.find("a").getRootValue()); // "alpha".length()
        assertEquals(Integer.valueOf(4), mapped.find("b.c").getRootValue()); // "beta".length()
    }

    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> src = new KeyMap<>();
        src.putRootValue("srcRoot");
        src.findOrAdd("x.y").putRootValue("srcLeaf");
        src.getOrCreateAny().putRootValue("srcAny");

        KeyMap<String> dst = new KeyMap<>();
        dst.putRootValue("dstRoot");
        dst.findOrAdd("x").putRootValue("dstX");
        dst.getOrCreateAny().putRootValue("dstAny");

        dst.putAll(src);

        // root values
        assertEquals("dstRoot", dst.getRootValue()); // original dst root unchanged
        assertEquals("srcRoot", dst.find("x.y").getRootValue()); // merged leaf
        // any node should be merged (srcAny overrides if dst any already exists)
        assertEquals("srcAny", dst.getAny().getRootValue());
    }

    @Test
    public void testKeySetGeneratesFullPaths() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a.b").putRootValue("leaf1");
        km.findOrAdd("list[0]").putRootValue("zero");
        km.findOrAdd("list[1]").putRootValue("one");
        km.findOrAdd("list[*]").putRootValue("any");

        Set<String> keys = km.keySet();
        // Expected full paths
        assertTrue(keys.contains("a.b"));
        assertTrue(keys.contains("list[0]"));
        assertTrue(keys.contains("list[1]"));
        assertTrue(keys.contains("list[*]"));
    }

    @Test
    public void testToStringContainsStructure() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("root");
        km.findOrAdd("child").putRootValue("cval");
        km.getOrCreateAny().putRootValue("anyVal");

        String s = km.toString();
        assertTrue(s.contains("value=root"));
        assertTrue(s.contains("child=>"));
        assertTrue(s.contains("(any)=>"));
        assertTrue(s.contains("anyVal"));
    }

    /* --------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testPutAnyIfAbsentWhenAlreadySet() {
        KeyMap<String> km = new KeyMap<>();
        KeyMap<String> first = new KeyMap<>();
        km.putAny(first);
        KeyMap<String> second = new KeyMap<>();
        KeyMap<String> returned = km.putAnyIfAbsent(second);
        assertSame(first, returned);
        assertSame(first, km.getAny());
    }

    @Test
    public void testFindWithEmptySegmentReturnsNull() {
        KeyMap<String> km = new KeyMap<>();
        // Path containing two dots produces an empty segment
        assertNull(km.find("a..b"));
    }

    @Test
    public void testFindOrAddWithMalformedIndexTreatsAsLiteralKey() {
        KeyMap<String> km = new KeyMap<>();
        // "[abc]" is not a valid integer index, should be stored as a literal key
        km.findOrAdd("bad[abc]").putRootValue("malformed");
        KeyMap<String> found = km.find("bad[abc]");
        assertNotNull(found);
        assertEquals("malformed", found.getRootValue());
    }

    @Test
    public void testMapWithNullConversionFunctionThrowsNPE() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("value");
        try {
            km.map((Function<String, String>) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetOrCreateAnyCreatesOnlyWhenNeeded() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.getAny());
        km.getOrCreateAny(); // creates any
        assertNotNull(km.getAny());
        // subsequent calls return the same instance
        assertSame(km.getAny(), km.getOrCreateAny());
    }

    @Test
    public void testFindOrAddWithIteratorAndArrayVariants() {
        KeyMap<String> km = new KeyMap<>();
        List<String> parts = Arrays.asList("arr", "[0]", "leaf");
        km.findOrAdd(parts).putRootValue("val");
        assertEquals("val", km.find("arr[0].leaf").getRootValue());

        String[] arr = new String[]{"a", "b", "c"};
        km.findOrAdd(arr).putRootValue("abc");
        assertEquals("abc", km.find("a.b.c").getRootValue());
    }

    @Test
    public void testFindOrAddWithArraySlice() {
        KeyMap<String> km = new KeyMap<>();
        String[] keys = {"x", "y", "z", "w"};
        km.findOrAdd(keys, 1, 3).putRootValue("slice");
        // slice is ["y","z"]
        assertEquals("slice", km.find("y.z").getRootValue());
    }

    @Test
    public void testKeySetDoesNotIncludeIntermediateNodesWithoutRootValue() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("parent.child");
        Set<String> keys = km.keySet();
        // No root values set, so only leaf with a root value would appear; none expected
        assertTrue(keys.isEmpty());
    }
}

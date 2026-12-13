package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class KeyMapTest {

    /* ---------- Basic construction & root value handling ---------- */

    @Test
    public void testRootValueMethods() {
        KeyMap<String> km = new KeyMap<>();

        // initially no root value
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
        assertNull(km.getRootValueOrDefault("def"));
        assertEquals("def", km.getRootValueOrDefault("def"));

        // put a root value
        String old = km.putRootValue("root");
        assertNull(old);
        assertTrue(km.hasRootValue());
        assertEquals("root", km.getRootValue());

        // replace root value
        old = km.putRootValue("newRoot");
        assertEquals("root", old);
        assertEquals("newRoot", km.getRootValue());

        // remove root value
        String removed = km.removeRootValue();
        assertEquals("newRoot", removed);
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
    }

    @Test
    public void testGetOrCreateAnyAndPutAny() {
        KeyMap<String> km = new KeyMap<>();

        // any map is initially null
        assertNull(km.getAny());

        // getOrCreateAny creates it lazily
        KeyMap<String> any1 = km.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, km.getAny());

        // putAny replaces the any map
        KeyMap<String> newAny = new KeyMap<>();
        newAny.putRootValue("anyRoot");
        KeyMap<String> oldAny = km.putAny(newAny);
        assertSame(any1, oldAny);
        assertSame(newAny, km.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<String> anotherAny = new KeyMap<>();
        anotherAny.putRootValue("another");
        assertSame(newAny, km.putAnyIfAbsent(anotherAny));
        assertEquals("anyRoot", km.getAny().getRootValue());

        // putAnyIfAbsent on a map without any creates it
        KeyMap<String> km2 = new KeyMap<>();
        assertNull(km2.getAny());
        assertNull(km2.putAnyIfAbsent(null));
        assertNull(km2.getAny());
        KeyMap<String> created = km2.putAnyIfAbsent(new KeyMap<>());
        assertNull(created);
        assertNotNull(km2.getAny());
    }

    /* ---------- find / findOrAdd with simple paths ---------- */

    @Test
    public void testFindAndFindOrAddSimple() {
        KeyMap<String> km = new KeyMap<>();

        // build a hierarchy using findOrAdd
        km.findOrAdd("a").putRootValue("A");
        km.findOrAdd("a.b").putRootValue("AB");
        km.findOrAdd("c").putRootValue("C");

        // find existing nodes
        assertEquals("A", km.find("a").getRootValue());
        assertEquals("AB", km.find("a.b").getRootValue());
        assertEquals("C", km.find("c").getRootValue());

        // find non‑existing returns null
        assertNull(km.find("a.x"));
        assertNull(km.find("nonexistent"));
    }

    @Test
    public void testFindWithIndexAndWildcard() {
        KeyMap<String> km = new KeyMap<>();

        // index handling
        km.findOrAdd("list[0]").putRootValue("zero");
        km.findOrAdd("list[1]").putRootValue("one");
        km.findOrAdd("list[*]").putRootValue("anyIndex");

        assertEquals("zero", km.find("list[0]").getRootValue());
        assertEquals("one", km.find("list[1]").getRootValue());
        assertEquals("anyIndex", km.find("list[*]").getRootValue());

        // wildcard any map
        km.getOrCreateAny().putRootValue("anyRoot");
        assertEquals("anyRoot", km.find("*").getRootValue());

        // wildcard inside a path
        km.findOrAdd("map.*.value").putRootValue("wildcardValue");
        assertEquals("wildcardValue", km.find("map.foo.value").getRootValue());
    }

    @Test
    public void testHasRootValueWithPath() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("x").putRootValue("X");
        km.findOrAdd("y.z").putRootValue("YZ");

        assertTrue(km.hasRootValue("x"));
        assertTrue(km.hasRootValue("y.z"));
        assertFalse(km.hasRootValue("y"));
        assertFalse(km.hasRootValue("non.existent"));
    }

    /* ---------- findRootValue ---------- */

    @Test
    public void testFindRootValue() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a").putRootValue("A");
        km.findOrAdd("a.b").putRootValue("AB");
        km.findOrAdd("list[0]").putRootValue("ZERO");
        km.getOrCreateAny().putRootValue("ANY");

        assertEquals("A", km.findRootValue("a"));
        assertEquals("AB", km.findRootValue("a.b"));
        assertEquals("ZERO", km.findRootValue("list[0]"));
        assertEquals("ANY", km.findRootValue("*"));
        assertNull(km.findRootValue("missing"));
    }

    /* ---------- map (transformation) ---------- */

    @Test
    public void testMapTransformation() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("one").putRootValue("hello");
        km.findOrAdd("two").putRootValue("world");
        km.getOrCreateAny().putRootValue("any");

        // Convert string values to their lengths
        KeyMap<Integer> mapped = km.map(s -> s.length());

        assertEquals(Integer.valueOf(5), mapped.find("one").getRootValue());
        assertEquals(Integer.valueOf(5), mapped.find("two").getRootValue());
        assertEquals(Integer.valueOf(3), mapped.getAny().getRootValue());

        // Ensure structure is preserved (nested maps)
        km.findOrAdd("nested[0].leaf").putRootValue("leaf");
        KeyMap<Integer> mapped2 = km.map(s -> s.length());
        assertEquals(Integer.valueOf(4), mapped2.find("nested[0].leaf").getRootValue());
    }

    /* ---------- putAll merging ---------- */

    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("a").putRootValue("A");
        src.findOrAdd("b.c").putRootValue("BC");
        src.getOrCreateAny().putRootValue("SRC_ANY");

        KeyMap<String> dest = new KeyMap<>();
        dest.findOrAdd("a").putRootValue("OLD_A");
        dest.findOrAdd("b").putRootValue("B_OLD");
        dest.getOrCreateAny().putRootValue("DEST_ANY");

        dest.putAll(src);

        // child 'a' should keep its original root value (old) because putAll does not overwrite existing root values
        assertEquals("OLD_A", dest.find("a").getRootValue());

        // child 'b.c' should be added under existing 'b'
        assertEquals("BC", dest.find("b.c").getRootValue());

        // any map should be merged – root value from src replaces dest's any root value
        assertEquals("SRC_ANY", dest.getAny().getRootValue());
    }

    /* ---------- keySet composition ---------- */

    @Test
    public void testKeySetProducesFullyQualifiedKeys() {
        KeyMap<String> km = new KeyMap<>();
        km.findOrAdd("a").putRootValue("A");
        km.findOrAdd("a.b").putRootValue("AB");
        km.findOrAdd("list[0]").putRootValue("ZERO");
        km.findOrAdd("map[*].value").putRootValue("WILDCARD");
        km.getOrCreateAny().putRootValue("ANY");

        Set<String> keys = km.keySet();

        // verify presence of fully qualified keys
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("a.b"));
        assertTrue(keys.contains("list[0]"));
        assertTrue(keys.contains("map[*].value"));
        assertTrue(keys.contains("*")); // any map root value

        // there should be no empty string entries
        assertFalse(keys.contains(""));
    }

    /* ---------- toString representation ---------- */

    @Test
    public void testToStringRepresentation() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("root");
        km.findOrAdd("child").putRootValue("cval");
        km.findOrAdd("child.grand").putRootValue("gval");
        km.getOrCreateAny().putRootValue("anyVal");

        String s = km.toString();

        // basic structure checks
        assertTrue(s.startsWith("KeyMap("));
        assertTrue(s.contains("value=root"));
        assertTrue(s.contains("child=>"));
        assertTrue(s.contains("grand=>"));
        assertTrue(s.contains("(any)=>"));
        assertTrue(s.endsWith("}"));
    }

    /* ---------- getNext private behaviour exercised via public API ---------- */

    @Test
    public void testGetNextCreatesIntermediateMaps() {
        KeyMap<String> km = new KeyMap<>();

        // using findOrAdd with a complex path should create all intermediate nodes
        km.findOrAdd("x[0].y.*.z").putRootValue("deep");

        // verify each segment exists
        assertNotNull(km.find("x"));
        assertNotNull(km.find("x[0]"));
        assertNotNull(km.find("x[0].y"));
        assertNotNull(km.find("x[0].y.*"));
        assertEquals("deep", km.find("x[0].y.*.z").getRootValue());
    }

    /* ---------- getOrCreateAny returns same instance ---------- */

    @Test
    public void testGetOrCreateAnySingleton() {
        KeyMap<String> km = new KeyMap<>();
        KeyMap<String> first = km.getOrCreateAny();
        KeyMap<String> second = km.getOrCreateAny();
        assertSame(first, second);
    }
}

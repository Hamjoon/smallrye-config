package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class KeyMapTest {

    /* --------------------------------------------------------------------- */
    /*  Root value handling                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // put a root value
        assertNull(map.putRootValue("root"));
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());
        assertEquals("root", map.getRootValueOrDefault("other"));

        // replace root value
        assertEquals("root", map.putRootValue("newRoot"));
        assertEquals("newRoot", map.getRootValue());

        // remove root value
        assertEquals("newRoot", map.removeRootValue());
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Any‑node handling                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAnyNodeOperations() {
        KeyMap<String> map = new KeyMap<>();

        // initially no any node
        assertNull(map.getAny());

        // putAny returns previous (null) and stores the node
        KeyMap<String> anyNode = new KeyMap<>();
        assertNull(map.putAny(anyNode));
        assertSame(anyNode, map.getAny());

        // putAnyIfAbsent does not replace existing any node
        KeyMap<String> anotherAny = new KeyMap<>();
        assertSame(anyNode, map.putAnyIfAbsent(anotherAny));
        assertSame(anyNode, map.getAny());

        // getOrCreateAny creates lazily
        KeyMap<String> fresh = new KeyMap<>();
        fresh.putAny(null); // clear any
        assertNull(fresh.getAny());
        assertNotNull(fresh.getOrCreateAny());
        assertSame(fresh.getAny(), fresh.getOrCreateAny());
    }

    /* --------------------------------------------------------------------- */
    /*  Simple find / findOrAdd with NameIterator                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindAndFindOrAddSimplePath() {
        KeyMap<String> map = new KeyMap<>();

        // Build a hierarchy a.b.c with root value "leaf"
        KeyMap<String> leaf = map.findOrAdd("a.b.c");
        leaf.putRootValue("leaf");

        // Find using NameIterator
        NameIterator it = new NameIterator("a.b.c");
        KeyMap<String> found = map.find(it);
        assertNotNull(found);
        assertEquals("leaf", found.getRootValue());

        // Find a non‑existing path returns null
        assertNull(map.find(new NameIterator("a.b.x")));
    }

    /* --------------------------------------------------------------------- */
    /*  Find with array index syntax                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindWithArrayIndex() {
        KeyMap<String> map = new KeyMap<>();

        // Create path list[0] and list[1]
        KeyMap<String> first = map.findOrAdd("list[0]");
        first.putRootValue("zero");
        KeyMap<String> second = map.findOrAdd("list[1]");
        second.putRootValue("one");

        // Verify lookup
        assertEquals("zero", map.find(new NameIterator("list[0]")).getRootValue());
        assertEquals("one", map.find(new NameIterator("list[1]")).getRootValue());

        // Wildcard index
        KeyMap<String> anyIndex = map.find(new NameIterator("list[*]"));
        assertNotNull(anyIndex);
        // the wildcard any node should contain the two children
        assertTrue(anyIndex.hasRootValue()); // the any node itself has no root value, but we can still traverse
        assertEquals("zero", anyIndex.find(new NameIterator("[0]")).getRootValue());
        assertEquals("one", anyIndex.find(new NameIterator("[1]")).getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /*  Find using the any‑node (wildcard)                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindViaAnyWildcard() {
        KeyMap<String> map = new KeyMap<>();

        // Create a wildcard child under root
        KeyMap<String> any = map.getOrCreateAny();
        any.putRootValue("anyRoot");

        // Find using "*"
        KeyMap<String> found = map.find(new NameIterator("*"));
        assertNotNull(found);
        assertEquals("anyRoot", found.getRootValue());

        // Deeper wildcard: a.*.c
        KeyMap<String> a = map.findOrAdd("a");
        KeyMap<String> aAny = a.getOrCreateAny();
        aAny.putRootValue("aAny");
        KeyMap<String> c = aAny.findOrAdd("c");
        c.putRootValue("deep");

        assertEquals("deep", map.find(new NameIterator("a.*.c")).getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /*  map() conversion preserving structure                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapConversionPreservesStructure() {
        KeyMap<String> src = new KeyMap<>();

        // Build a structure with root values at different levels
        src.putRootValue("root");
        src.findOrAdd("level1").putRootValue("lvl1");
        src.findOrAdd("level1.level2").putRootValue("lvl2");
        src.getOrCreateAny().putRootValue("anyRoot");

        // Convert to uppercase strings
        Function<String, String> toUpper = String::toUpperCase;
        KeyMap<String> dst = src.map(toUpper);

        // Verify root values transformed
        assertEquals("ROOT", dst.getRootValue());
        assertEquals("LVL1", dst.find(new NameIterator("level1")).getRootValue());
        assertEquals("LVL2", dst.find(new NameIterator("level1.level2")).getRootValue());

        // Verify any‑node conversion
        assertEquals("ANYROOT", dst.getAny().getRootValue());

        // Structure (keys) must be identical
        assertEquals(src.keySet(), dst.keySet());
    }

    /* --------------------------------------------------------------------- */
    /*  putAll merging including any‑node                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPutAllMergesMaps() {
        // First map with some values
        KeyMap<String> first = new KeyMap<>();
        first.findOrAdd("a.b").putRootValue("ab");
        first.getOrCreateAny().putRootValue("anyFirst");

        // Second map with overlapping and new keys
        KeyMap<String> second = new KeyMap<>();
        second.findOrAdd("a.c").putRootValue("ac");
        second.getOrCreateAny().putRootValue("anySecond");

        // Merge second into first
        first.putAll(second);

        // Existing key unchanged
        assertEquals("ab", first.find(new NameIterator("a.b")).getRootValue());

        // New key added
        assertEquals("ac", first.find(new NameIterator("a.c")).getRootValue());

        // Any‑node: value from first should stay (original any not overwritten)
        assertEquals("anyFirst", first.getAny().getRootValue());

        // The any‑node of second should be merged recursively (no extra keys here)
        assertNotNull(first.getAny());
        assertEquals("anyFirst", first.getAny().getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /*  keySet produces flattened dot‑notation keys                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testKeySetProducesFlattenedKeys() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("server.host").putRootValue("localhost");
        map.findOrAdd("server.port").putRootValue("8080");
        map.findOrAdd("list[0]").putRootValue("zero");
        map.findOrAdd("list[1]").putRootValue("one");
        map.findOrAdd("config.*.value").putRootValue("wild");

        Set<String> keys = map.keySet();

        // Direct leaf keys
        assertTrue(keys.contains("server.host"));
        assertTrue(keys.contains("server.port"));
        // Array index keys should be flattened as "list[0]" etc.
        assertTrue(keys.contains("list[0]"));
        assertTrue(keys.contains("list[1]"));
        // Wildcard path produces "config.*.value"
        assertTrue(keys.contains("config.*.value"));
    }

    /* --------------------------------------------------------------------- */
    /*  toString representation sanity check                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringRepresentation() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        map.findOrAdd("alpha").putRootValue("A");
        map.findOrAdd("beta[2]").putRootValue("B2");
        map.getOrCreateAny().putRootValue("ANY");

        String s = map.toString();

        // Basic checks – should contain class name, root value and keys
        assertThat(s, containsString("KeyMap"));
        assertThat(s, containsString("value=root"));
        assertThat(s, containsString("alpha=>"));
        assertThat(s, containsString("beta[2]=>"));
        assertThat(s, containsString("(any)=>"));
        assertThat(s, containsString("value=ANY"));
    }

    /* --------------------------------------------------------------------- */
    /*  findRootValue / hasRootValue helpers                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindRootValueAndHasRootValueHelpers() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("x.y").putRootValue("val");

        assertTrue(map.hasRootValue("x.y"));
        assertEquals("val", map.findRootValue("x.y"));

        // Non‑existent path
        assertFalse(map.hasRootValue("x.z"));
        assertNull(map.findRootValue("x.z"));
    }

    /* --------------------------------------------------------------------- */
    /*  findOrAdd with varargs and array slice                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindOrAddVarargsAndArraySlice() {
        KeyMap<String> map = new KeyMap<>();

        // Using varargs
        map.findOrAdd("p", "q", "r").putRootValue("pqr");
        assertEquals("pqr", map.findRootValue("p.q.r"));

        // Using array slice
        String[] keys = new String[] {"a", "b", "c", "d"};
        map.findOrAdd(keys, 1, 3).putRootValue("bcd");
        assertEquals("bcd", map.findRootValue("b.c"));
    }
}

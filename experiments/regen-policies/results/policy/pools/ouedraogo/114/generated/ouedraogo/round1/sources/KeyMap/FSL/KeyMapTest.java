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

    /* -------------------------------------------------
     *  Basic constructor & root‑value behaviour tests
     * ------------------------------------------------- */

    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // put a root value – old value should be null
        String old = map.putRootValue("root");
        assertNull(old);
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // replace root value – old value should be returned
        old = map.putRootValue("newRoot");
        assertEquals("root", old);
        assertEquals("newRoot", map.getRootValue());

        // remove root value – should return previous value and reset state
        String removed = map.removeRootValue();
        assertEquals("newRoot", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void testGetOrComputeRootValue() {
        KeyMap<Integer> map = new KeyMap<>();

        Supplier<Integer> supplier = () -> 42;
        Integer val = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(42), val);
        // second call must not invoke supplier again
        Supplier<Integer> failingSupplier = () -> { throw new IllegalStateException("Should not be called"); };
        Integer same = map.getOrComputeRootValue(failingSupplier);
        assertEquals(Integer.valueOf(42), same);
    }

    /* -------------------------------------------------
     *  Any‑node handling tests
     * ------------------------------------------------- */

    @Test
    public void testAnyNodeCreationAndReplacement() {
        KeyMap<String> map = new KeyMap<>();

        assertNull(map.getAny());

        // create lazily
        KeyMap<String> any1 = map.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, map.getAny());

        // replace with a new any node
        KeyMap<String> any2 = new KeyMap<>();
        any2.putRootValue("anyValue");
        KeyMap<String> oldAny = map.putAny(any2);
        assertSame(any1, oldAny);
        assertSame(any2, map.getAny());
        assertEquals("anyValue", map.getAny().getRootValue());

        // putAnyIfAbsent must not overwrite existing any
        KeyMap<String> any3 = new KeyMap<>();
        any3.putRootValue("newAny");
        KeyMap<String> result = map.putAnyIfAbsent(any3);
        assertSame(any2, result); // old any returned
        assertEquals("anyValue", map.getAny().getRootValue()); // unchanged
    }

    /* -------------------------------------------------
     *  find() – navigation tests (including brackets & wildcards)
     * ------------------------------------------------- */

    @Test
    public void testFindSimplePath() {
        KeyMap<String> root = new KeyMap<>();
        root.getOrCreateAny().putRootValue("anyRoot");
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("valueAB");

        // absolute path "a.b"
        NameIterator it = new NameIterator("a.b");
        KeyMap<String> found = root.find(it);
        assertNotNull(found);
        assertEquals("valueAB", found.getRootValue());

        // wildcard path "*"
        it = new NameIterator("*");
        found = root.find(it);
        assertNotNull(found);
        assertEquals("anyRoot", found.getRootValue());
    }

    @Test
    public void testFindWithArrayIndexAndWildcard() {
        KeyMap<String> root = new KeyMap<>();

        // construct a structure that mimics: servers[0].host = "localhost"
        KeyMap<String> servers = root.computeIfAbsent("servers", k -> new KeyMap<>());
        KeyMap<String> idx0 = servers.computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>());
        idx0.putRootValue("localhost");

        // find using full path
        NameIterator it = new NameIterator("servers[0]");
        KeyMap<String> found = root.find(it);
        assertNotNull(found);
        assertEquals("localhost", found.getRootValue());

        // find using wildcard index
        it = new NameIterator("servers[*]");
        found = root.find(it);
        assertNotNull(found);
        // wildcard returns the node representing the "*"-any child under the index level
        // we did not set a root value for that any node, so getRootValue should be null
        assertNull(found.getRootValue());
    }

    @Test
    public void testFindReturnsNullForInvalidSegments() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("valid", k -> new KeyMap<>()).putRootValue("ok");

        // empty segment
        NameIterator it = new NameIterator(".invalid");
        assertNull(root.find(it));

        // non‑existent segment
        it = new NameIterator("missing");
        assertNull(root.find(it));

        // malformed index – should be treated as a plain key
        it = new NameIterator("valid[notNumber]");
        assertNull(root.find(it));
    }

    /* -------------------------------------------------
     *  findOrAdd() – creation tests
     * ------------------------------------------------- */

    @Test
    public void testFindOrAddCreatesMissingStructure() {
        KeyMap<String> root = new KeyMap<>();

        // path does not exist yet
        KeyMap<String> added = root.findOrAdd("level1.level2[3].leaf");
        assertNotNull(added);
        // after creation we can put a value
        added.putRootValue("final");

        // verify that the same node is reachable via find()
        NameIterator it = new NameIterator("level1.level2[3].leaf");
        KeyMap<String> found = root.find(it);
        assertSame(added, found);
        assertEquals("final", found.getRootValue());
    }

    @Test
    public void testFindOrAddWithWildcardCreatesAnyNode() {
        KeyMap<String> root = new KeyMap<>();

        // use wildcard segment
        KeyMap<String> anyLeaf = root.findOrAdd("*");
        assertNotNull(anyLeaf);
        anyLeaf.putRootValue("anyValue");

        // verify that the any node is returned for wildcard search
        NameIterator it = new NameIterator("*");
        KeyMap<String> found = root.find(it);
        assertSame(anyLeaf, found);
        assertEquals("anyValue", found.getRootValue());
    }

    /* -------------------------------------------------
     *  map() – transformation tests
     * ------------------------------------------------- */

    @Test
    public void testMapTransformsAllValuesIncludingAny() {
        KeyMap<Integer> source = new KeyMap<>();

        // build a small tree with values
        source.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue(1);
        source.computeIfAbsent("b", k -> new KeyMap<>()).putRootValue(2);
        source.getOrCreateAny().putRootValue(99);

        // conversion: multiply by 10
        BiFunction<Object, Integer, Integer> conv = (p, v) -> v * 10;
        KeyMap<Integer> target = source.map(new Object(), conv);

        // original keys should be present with transformed values
        assertEquals(Integer.valueOf(10), target.computeIfAbsent("a", k -> new KeyMap<>()).getRootValue());
        assertEquals(Integer.valueOf(20), target.computeIfAbsent("b", k -> new KeyMap<>()).getRootValue());

        // any node also transformed
        assertEquals(Integer.valueOf(990), target.getAny().getRootValue());
    }

    @Test
    public void testMapHandlesRecursiveStructureWithoutStackOverflow() {
        // Create a cyclic structure using the any node (any->any->any ...)
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> any1 = root.getOrCreateAny();
        any1.putRootValue("first");
        // create a second level any node
        any1.getOrCreateAny().putRootValue("second");

        // map to upper‑case strings
        Function<String, String> upper = String::toUpperCase;
        KeyMap<String> mapped = root.map(upper);

        // both any levels should be transformed
        assertEquals("FIRST", mapped.getAny().getRootValue());
        assertEquals("SECOND", mapped.getAny().getAny().getRootValue());
    }

    /* -------------------------------------------------
     *  putAll() – merging tests
     * ------------------------------------------------- */

    @Test
    public void testPutAllMergesNestedMapsAndAnyNode() {
        KeyMap<String> dst = new KeyMap<>();
        dst.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("dstCommon");
        dst.getOrCreateAny().putRootValue("dstAny");

        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("srcCommon");
        src.computeIfAbsent("newKey", k -> new KeyMap<>()).putRootValue("srcNew");
        src.getOrCreateAny().putRootValue("srcAny");

        dst.putAll(src);

        // existing key should keep its original value (dst wins)
        assertEquals("dstCommon", dst.computeIfAbsent("common", k -> new KeyMap<>()).getRootValue());

        // new key should be added
        assertEquals("srcNew", dst.computeIfAbsent("newKey", k -> new KeyMap<>()).getRootValue());

        // any node root value should be overwritten by src's any value
        assertEquals("srcAny", dst.getAny().getRootValue());
    }

    /* -------------------------------------------------
     *  keySet() – flat representation tests
     * ------------------------------------------------- */

    @Test
    public void testKeySetFlattensNestedStructureCorrectly() {
        KeyMap<String> root = new KeyMap<>();

        // simple leaf
        root.computeIfAbsent("simple", k -> new KeyMap<>()).putRootValue("val");

        // nested with dot concatenation
        root.computeIfAbsent("parent", k -> new KeyMap<>())
                .computeIfAbsent("child", kk -> new KeyMap<>())
                .putRootValue("nested");

        // array‑like segment that should be concatenated without dot
        KeyMap<String> arr = root.computeIfAbsent("list", k -> new KeyMap<>());
        arr.computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("zero");

        Set<String> keys = root.keySet();

        // verify presence of flattened keys
        assertThat(keys, hasItems(
                "simple",
                "parent.child",
                "list[0]"
        ));
        // ensure no spurious dot before brackets
        assertThat(keys, not(hasItem("list.[0]")));
    }

    /* -------------------------------------------------
     *  toString() – representation tests
     * ------------------------------------------------- */

    @Test
    public void testToStringIncludesRootAndChildren() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");

        KeyMap<String> child = root.computeIfAbsent("child", k -> new KeyMap<>());
        child.putRootValue("childVal");

        String s = root.toString();
        // basic sanity checks – must contain class name, root value and child entry
        assertThat(s, startsWith("KeyMap("));
        assertThat(s, containsString("value=rootVal"));
        assertThat(s, containsString("child=>"));
        assertThat(s, containsString("value=childVal"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringHandlesAnyNode() {
        KeyMap<String> root = new KeyMap<>();
        root.getOrCreateAny().putRootValue("anyVal");

        String s = root.toString();
        assertThat(s, containsString("(any)=>"));
        assertThat(s, containsString("value=anyVal"));
    }

    /* -------------------------------------------------
     *  Additional edge cases
     * ------------------------------------------------- */

    @Test
    public void testFindOrDefaultWithInvalidIndexDoesNotThrow() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("list[abc]", k -> new KeyMap<>()).putRootValue("bad");

        // The segment is malformed – find should return null rather than throwing
        NameIterator it = new NameIterator("list[abc]");
        assertNull(root.find(it));
    }

    @Test
    public void testIsValidIndexBehaviour() throws Exception {
        // Use reflection to access the private method for direct unit testing
        java.lang.reflect.Method m = KeyMap.class.getDeclaredMethod("isValidIndex", String.class, int.class);
        m.setAccessible(true);
        KeyMap<String> map = new KeyMap<>();

        assertTrue((Boolean) m.invoke(map, "arr[0]", 3));
        assertTrue((Boolean) m.invoke(map, "arr[*]", 3));
        assertFalse((Boolean) m.invoke(map, "arr[xyz]", 3));
        assertFalse((Boolean) m.invoke(map, "arr[", 3));
    }
}

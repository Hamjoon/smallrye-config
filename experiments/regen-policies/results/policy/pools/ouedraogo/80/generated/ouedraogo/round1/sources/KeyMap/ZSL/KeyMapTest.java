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

    /* ---------- Constructor and basic map behavior ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        KeyMap<String> km = new KeyMap<>();
        assertTrue(km.isEmpty());
        assertFalse(km.hasRootValue());
    }

    @Test
    public void testCapacityConstructorDoesNotAffectLogic() {
        KeyMap<Integer> km = new KeyMap<>(10, 0.75f);
        assertTrue(km.isEmpty());
        assertFalse(km.hasRootValue());
    }

    /* ---------- Root value handling ---------- */

    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> km = new KeyMap<>();

        // initially no root value
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
        assertEquals("default", km.getRootValueOrDefault("default"));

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

        // compute root value lazily
        Supplier<String> supplier = new Supplier<String>() {
            private int count = 0;
            @Override
            public String get() {
                count++;
                return "computed-" + count;
            }
        };
        String val1 = km.getOrComputeRootValue(supplier);
        String val2 = km.getOrComputeRootValue(supplier);
        assertEquals("computed-1", val1);
        assertEquals("computed-1", val2); // supplier called only once
    }

    /* ---------- Any handling ---------- */

    @Test
    public void testAnyManagement() {
        KeyMap<String> km = new KeyMap<>();

        assertNull(km.getAny());

        // getOrCreateAny creates a new any map
        KeyMap<String> any1 = km.getOrCreateAny();
        assertNotNull(any1);
        assertSame(any1, km.getAny());

        // subsequent calls return the same instance
        KeyMap<String> any2 = km.getOrCreateAny();
        assertSame(any1, any2);

        // putAny replaces the any map
        KeyMap<String> replacement = new KeyMap<>();
        replacement.putRootValue("repl");
        KeyMap<String> oldAny = km.putAny(replacement);
        assertSame(any1, oldAny);
        assertSame(replacement, km.getAny());

        // putAnyIfAbsent does not replace existing any
        KeyMap<String> another = new KeyMap<>();
        another.putRootValue("another");
        KeyMap<String> returned = km.putAnyIfAbsent(another);
        assertSame(replacement, returned);
        assertSame(replacement, km.getAny());

        // putAnyIfAbsent on a map without any creates it
        KeyMap<String> empty = new KeyMap<>();
        empty.putAnyIfAbsent(null); // ensure method works when any is null
        assertNull(empty.getAny());
        KeyMap<String> created = empty.putAnyIfAbsent(new KeyMap<>());
        assertNotNull(created);
        assertSame(created, empty.getAny());
    }

    /* ---------- Find and FindOrAdd (including indexed and wildcard segments) ---------- */

    @Test
    public void testFindSimplePath() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("A");
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("AB");

        // direct find
        KeyMap<String> aMap = root.find("a");
        assertNotNull(aMap);
        assertEquals("A", aMap.getRootValue());

        KeyMap<String> abMap = root.find("a.b");
        assertNotNull(abMap);
        assertEquals("AB", abMap.getRootValue());

        // non‑existent path returns null
        assertNull(root.find("a.c"));
        assertNull(root.find("nonexistent"));
    }

    @Test
    public void testFindWithWildcardAny() {
        KeyMap<String> root = new KeyMap<>();
        // create an any map under root
        root.getOrCreateAny().putRootValue("ANY_ROOT");

        // create a concrete child with its own any
        KeyMap<String> child = root.computeIfAbsent("child", k -> new KeyMap<>());
        child.getOrCreateAny().putRootValue("CHILD_ANY");

        // wildcard find should resolve to the any map
        KeyMap<String> anyFromRoot = root.find("*");
        assertNotNull(anyFromRoot);
        assertEquals("ANY_ROOT", anyFromRoot.getRootValue());

        // wildcard under a concrete child
        KeyMap<String> anyFromChild = root.find("child.*");
        assertNotNull(anyFromChild);
        assertEquals("CHILD_ANY", anyFromChild.getRootValue());
    }

    @Test
    public void testFindWithIndexedSegments() {
        KeyMap<String> root = new KeyMap<>();

        // create list[0] and list[1] using findOrAdd
        root.findOrAdd("list[0]").putRootValue("zero");
        root.findOrAdd("list[1]").putRootValue("one");

        // verify direct find
        assertEquals("zero", root.find("list[0]").getRootValue());
        assertEquals("one", root.find("list[1]").getRootValue());

        // wildcard index "*"
        KeyMap<String> anyIndex = root.find("list[*]");
        assertNotNull(anyIndex);
        // the any map under list is created lazily when we accessed via findOrAdd earlier
        // It should have no root value but should exist
        assertFalse(anyIndex.hasRootValue());
    }

    @Test
    public void testFindOrAddCreatesMissingStructure() {
        KeyMap<String> root = new KeyMap<>();

        // path does not exist yet
        KeyMap<String> created = root.findOrAdd("x.y.z");
        assertNotNull(created);
        // after creation, the intermediate maps should be present
        assertNotNull(root.find("x"));
        assertNotNull(root.find("x.y"));
        assertNotNull(root.find("x.y.z"));
        // none of them have a root value yet
        assertFalse(root.find("x").hasRootValue());
        assertFalse(root.find("x.y").hasRootValue());
        assertFalse(root.find("x.y.z").hasRootValue());

        // assign a value at the deepest node
        root.find("x.y.z").putRootValue("deep");
        assertEquals("deep", root.findRootValue("x.y.z"));
    }

    @Test
    public void testFindRootValueAndHasRootValueMethods() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("config[0].value").putRootValue("v0");
        root.findOrAdd("config[*].default").putRootValue("def");

        // direct root value retrieval
        assertEquals("v0", root.findRootValue("config[0].value"));
        assertEquals("def", root.findRootValue("config[*].default"));

        // hasRootValue checks
        assertTrue(root.hasRootValue("config[0].value"));
        assertTrue(root.hasRootValue("config[*].default"));
        assertFalse(root.hasRootValue("config[1].value")); // does not exist
    }

    /* ---------- Map transformation ---------- */

    @Test
    public void testMapFunctionTransformation() {
        KeyMap<Integer> original = new KeyMap<>();
        original.putRootValue(10);
        original.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue(20);
        original.computeIfAbsent("b", k -> new KeyMap<>()).putRootValue(30);
        original.getOrCreateAny().putRootValue(99);

        // Transform Integer to String using a simple Function
        Function<Integer, String> intToString = Object::toString;
        KeyMap<String> mapped = original.map(intToString);

        // root value transformed
        assertEquals("10", mapped.getRootValue());

        // child values transformed
        assertEquals("20", mapped.find("a").getRootValue());
        assertEquals("30", mapped.find("b").getRootValue());

        // any map transformed
        assertEquals("99", mapped.getAny().getRootValue());
    }

    @Test
    public void testMapBiFunctionTransformationWithParameter() {
        KeyMap<Integer> original = new KeyMap<>();
        original.putRootValue(5);
        original.computeIfAbsent("node", k -> new KeyMap<>()).putRootValue(7);

        // Parameter will be a prefix string
        String prefix = "val-";
        BiFunction<String, Integer, String> biFn = (p, v) -> p + v;

        KeyMap<String> mapped = original.map(prefix, biFn);

        assertEquals("val-5", mapped.getRootValue());
        assertEquals("val-7", mapped.find("node").getRootValue());
    }

    /* ---------- putAll merging behavior ---------- */

    @Test
    public void testPutAllMergesNestedMapsAndAny() {
        // destination map
        KeyMap<String> dest = new KeyMap<>();
        dest.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("destCommon");
        dest.getOrCreateAny().putRootValue("destAny");

        // source map
        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("common", k -> new KeyMap<>()).putRootValue("srcCommon");
        src.computeIfAbsent("extra", k -> new KeyMap<>()).putRootValue("srcExtra");
        src.getOrCreateAny().putRootValue("srcAny");

        // merge
        dest.putAll(src);

        // 'common' should keep dest's value because putAll does not overwrite existing root value
        assertEquals("destCommon", dest.find("common").getRootValue());

        // 'extra' should be added
        assertEquals("srcExtra", dest.find("extra").getRootValue());

        // any map should be merged (src's any should not replace dest's any)
        assertEquals("destAny", dest.getAny().getRootValue());
        // but src's any entries (if any) would be merged – here we only have root value, so unchanged
    }

    /* ---------- keySet flattening ---------- */

    @Test
    public void testKeySetProducesFlattenedKeys() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("root");

        // simple nested keys
        root.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue("A");
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("AB");

        // indexed keys
        root.findOrAdd("list[0]").putRootValue("zero");
        root.findOrAdd("list[1]").putRootValue("one");

        Set<String> keys = root.keySet();

        // expected flattened keys
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a",          // because a has a root value
                "a.b",        // b under a has root value
                "list[0]",
                "list[1]"
        ));
        assertEquals(expected, keys);
    }

    /* ---------- toString representation ---------- */

    @Test
    public void testToStringContainsStructureAndValues() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");
        root.computeIfAbsent("child", k -> new KeyMap<>()).putRootValue("childVal");
        root.getOrCreateAny().putRootValue("anyVal");

        String s = root.toString();

        // Basic checks – not an exhaustive format validation
        assertTrue(s.contains("KeyMap"));
        assertTrue(s.contains("value=rootVal"));
        assertTrue(s.contains("child=>"));
        assertTrue(s.contains("value=childVal"));
        assertTrue(s.contains("(any)=>"));
        assertTrue(s.contains("value=anyVal"));
    }

    /* ---------- Additional edge cases for findOrAdd with brackets ---------- */

    @Test
    public void testFindOrAddHandlesComplexBracketedPaths() {
        KeyMap<String> root = new KeyMap<>();

        // Path with name and index
        root.findOrAdd("servers[2].host").putRootValue("host2");
        // Path with wildcard index
        root.findOrAdd("servers[*].port").putRootValue("defaultPort");

        // Verify concrete index
        assertEquals("host2", root.findRootValue("servers[2].host"));
        // Verify wildcard index resolves to the any map under "servers"
        KeyMap<String> anyPort = root.find("servers[*].port");
        assertNotNull(anyPort);
        assertEquals("defaultPort", anyPort.getRootValue());
    }

    /* ---------- Verify that find with NameIterator works correctly ---------- */

    @Test
    public void testFindUsingNameIteratorDirectly() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("x", k -> new KeyMap<>()).putRootValue("X");
        root.computeIfAbsent("x", k -> new KeyMap<>())
                .computeIfAbsent("y", k -> new KeyMap<>())
                .putRootValue("XY");

        NameIterator ni = new NameIterator("x.y");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result);
        assertEquals("XY", result.getRootValue());
    }
}

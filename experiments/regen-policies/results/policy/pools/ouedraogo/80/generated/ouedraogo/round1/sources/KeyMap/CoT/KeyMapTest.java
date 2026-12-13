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

    /* --------------------------------------------------------------------- */
    /* 1.  Public constructors (basic sanity)                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        KeyMap<String> map = new KeyMap<>();
        assertTrue(map.isEmpty());
        assertFalse(map.hasRootValue());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyMap() {
        KeyMap<String> map = new KeyMap<>(10);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testCapacityAndLoadFactorConstructorCreatesEmptyMap() {
        KeyMap<String> map = new KeyMap<>(10, 0.75f);
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  get(String, int, int) – normal and edge cases                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetWithValidOffsets() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("foo", k -> new KeyMap<>()).putRootValue("bar");
        KeyMap<String> result = root.get("foo", 0, 3);
        assertNotNull(result);
        assertEquals("bar", result.getRootValue());
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testGetWithInvalidOffsetsThrowsException() {
        KeyMap<String> root = new KeyMap<>();
        root.get("abc", 5, 2); // invalid substring
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Any‑related methods                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAnyCreationAndRetrieval() {
        KeyMap<String> map = new KeyMap<>();
        assertNull(map.getAny());

        KeyMap<String> any = map.getOrCreateAny();
        assertNotNull(any);
        assertSame(any, map.getAny());

        // putAny replaces the existing any and returns the old one
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> oldAny = map.putAny(newAny);
        assertSame(any, oldAny);
        assertSame(newAny, map.getAny());

        // putAnyIfAbsent does not replace when already present
        KeyMap<String> anotherAny = new KeyMap<>();
        KeyMap<String> returned = map.putAnyIfAbsent(anotherAny);
        assertSame(newAny, returned); // old any returned
        assertSame(newAny, map.getAny()); // unchanged
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Root value handling                                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRootValueLifecycle() {
        KeyMap<String> map = new KeyMap<>();

        // initially no root value
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
        assertEquals("default", map.getRootValueOrDefault("default"));

        // putRootValue
        String old = map.putRootValue("root");
        assertNull(old);
        assertTrue(map.hasRootValue());
        assertEquals("root", map.getRootValue());

        // getOrComputeRootValue does not recompute when already set
        Supplier<String> supplier = () -> {
            fail("Supplier should not be called when root value exists");
            return "new";
        };
        assertEquals("root", map.getOrComputeRootValue(supplier));

        // removeRootValue
        String removed = map.removeRootValue();
        assertEquals("root", removed);
        assertFalse(map.hasRootValue());
        assertNull(map.getRootValue());
    }

    @Test
    public void testGetOrComputeRootValueWhenAbsent() {
        KeyMap<Integer> map = new KeyMap<>();
        Supplier<Integer> supplier = () -> 42;
        Integer value = map.getOrComputeRootValue(supplier);
        assertEquals(Integer.valueOf(42), value);
        assertTrue(map.hasRootValue());
        assertEquals(Integer.valueOf(42), map.getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /* 5.  find() – simple paths, wildcard, indexed segments                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindSimplePath() {
        KeyMap<String> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("value");

        KeyMap<String> found = root.find("a.b");
        assertNotNull(found);
        assertEquals("value", found.getRootValue());
    }

    @Test
    public void testFindWildcardAny() {
        KeyMap<String> root = new KeyMap<>();
        root.getOrCreateAny().putRootValue("anyValue");

        KeyMap<String> found = root.find("*");
        assertNotNull(found);
        assertEquals("anyValue", found.getRootValue());
    }

    @Test
    public void testFindIndexedSegment() {
        KeyMap<String> root = new KeyMap<>();
        // create structure list[0]
        root.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("zero");

        KeyMap<String> found = root.find("list[0]");
        assertNotNull(found);
        assertEquals("zero", found.getRootValue());
    }

    @Test
    public void testFindInvalidIndexReturnsNull() {
        KeyMap<String> root = new KeyMap<>();
        // create a normal key "list[abc]" (invalid index) should be treated as a literal key
        root.computeIfAbsent("list[abc]", k -> new KeyMap<>()).putRootValue("literal");
        assertNull(root.find("list[abc]")); // because find treats it as indexed and fails validation
    }

    @Test
    public void testFindEmptySegmentReturnsNull() {
        KeyMap<String> root = new KeyMap<>();
        assertNull(root.find(""));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  findOrAdd() – building nested maps                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindOrAddCreatesNestedStructure() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> created = root.findOrAdd("x.y.z");
        assertNotNull(created);
        // after creation, we should be able to find the same node and set a value
        created.putRootValue("deep");
        KeyMap<String> found = root.find("x.y.z");
        assertNotNull(found);
        assertEquals("deep", found.getRootValue());
    }

    @Test
    public void testFindOrAddWithWildcardAndIndex() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> created = root.findOrAdd("list[*][*]");
        assertNotNull(created);
        // the leaf should be reachable via a concrete path
        KeyMap<String> leaf = root.find("list[1][2]");
        assertNotNull(leaf);
    }

    /* --------------------------------------------------------------------- */
    /* 7.  map() – conversion of values                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapConversionSimple() {
        KeyMap<Integer> root = new KeyMap<>();
        root.computeIfAbsent("a", k -> new KeyMap<>()).putRootValue(10);
        root.computeIfAbsent("b", k -> new KeyMap<>()).putRootValue(20);
        root.getOrCreateAny().putRootValue(99);

        // conversion: Integer -> String with prefix
        BiFunction<String, Integer, String> conv = (prefix, val) -> prefix + ":" + val;
        KeyMap<String> mapped = root.map("prefix", conv);

        assertEquals("prefix:10", mapped.find("a").getRootValue());
        assertEquals("prefix:20", mapped.find("b").getRootValue());
        assertEquals("prefix:99", mapped.getAny().getRootValue());
    }

    @Test
    public void testMapConversionUsingFunctionOnly() {
        KeyMap<Integer> root = new KeyMap<>();
        root.putRootValue(5);
        Function<Integer, String> conv = i -> "num-" + i;
        KeyMap<String> mapped = root.map(conv);
        assertEquals("num-5", mapped.getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /* 8.  putAll() – merging two maps                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPutAllMergesChildrenAndAny() {
        KeyMap<String> src = new KeyMap<>();
        src.computeIfAbsent("c1", k -> new KeyMap<>()).putRootValue("v1");
        src.computeIfAbsent("c2", k -> new KeyMap<>()).putRootValue("v2");
        src.getOrCreateAny().putRootValue("anySrc");

        KeyMap<String> dest = new KeyMap<>();
        dest.computeIfAbsent("c2", k -> new KeyMap<>()).putRootValue("oldV2");
        dest.computeIfAbsent("c3", k -> new KeyMap<>()).putRootValue("v3");
        dest.getOrCreateAny().putRootValue("anyDest");

        dest.putAll(src);

        // c1 should be added
        assertEquals("v1", dest.find("c1").getRootValue());
        // c2 should keep its original root value (oldV2) because putAll merges recursively
        assertEquals("oldV2", dest.find("c2").getRootValue());
        // c3 should stay untouched
        assertEquals("v3", dest.find("c3").getRootValue());
        // any should have been merged – src's any root value overwrites dest's any root value
        assertEquals("anySrc", dest.getAny().getRootValue());
    }

    /* --------------------------------------------------------------------- */
    /* 9.  keySet() – composite key generation                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testKeySetGeneratesCompositeKeys() {
        KeyMap<String> root = new KeyMap<>();
        // simple nested keys
        root.computeIfAbsent("a", k -> new KeyMap<>())
                .computeIfAbsent("b", k -> new KeyMap<>())
                .putRootValue("val");

        // indexed keys
        root.computeIfAbsent("list", k -> new KeyMap<>())
                .computeIfAbsent("[", k -> new KeyMap<>())
                .computeIfAbsent("0", k -> new KeyMap<>())
                .computeIfAbsent("]", k -> new KeyMap<>())
                .putRootValue("idx0");

        Set<String> keys = root.keySet();

        // expect composite keys "a.b" and "list[0]"
        assertTrue(keys.contains("a.b"));
        assertTrue(keys.contains("list[0]"));
    }

    /* --------------------------------------------------------------------- */
    /* 10. toString() – basic format verification                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringContainsRootAndChildren() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");
        root.computeIfAbsent("child", k -> new KeyMap<>()).putRootValue("childVal");
        String s = root.toString();

        assertTrue(s.startsWith("KeyMap("));
        assertTrue(s.contains("value=rootVal"));
        assertTrue(s.contains("child=>"));
        assertTrue(s.contains("value=childVal"));
        assertTrue(s.endsWith("}"));
    }
}

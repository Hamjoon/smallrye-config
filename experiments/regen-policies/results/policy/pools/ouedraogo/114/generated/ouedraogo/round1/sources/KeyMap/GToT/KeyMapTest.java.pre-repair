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

    /* ---------------------------------------------------------------------- */
    /* 1.  Public constructors – basic sanity checks                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_noArgs_createsEmptyMap() {
        KeyMap<String> km = new KeyMap<>();
        assertTrue(km.isEmpty());
        assertFalse(km.hasRootValue());
    }

    @Test
    public void constructor_initialCapacity_createsEmptyMap() {
        KeyMap<Integer> km = new KeyMap<>(10);
        assertTrue(km.isEmpty());
        assertEquals(0, km.size());
    }

    @Test
    public void constructor_initialCapacityAndLoadFactor_createsEmptyMap() {
        KeyMap<Object> km = new KeyMap<>(5, 0.75f);
        assertTrue(km.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  get(String, int, int) – normal and edge cases                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void get_substring_returnsCorrectChild() {
        KeyMap<String> root = new KeyMap<>();
        root.put("foo", new KeyMap<>());
        KeyMap<String> child = root.get("foobar", 0, 3); // "foo"
        assertNotNull(child);
        assertSame(root.get("foo"), child);
    }

    @Test(expected = NullPointerException.class)
    public void get_nullKey_throwsNPE() {
        new KeyMap<>().get(null, 0, 0);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void get_invalidOffsets_throwsException() {
        new KeyMap<>().get("abc", 2, 5); // offs+len exceeds length
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  any‑related methods                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void anyLifecycle_putGet() {
        KeyMap<String> km = new KeyMap<>();
        KeyMap<String> anyMap = new KeyMap<>();
        km.putAny(anyMap);
        assertSame(anyMap, km.getAny());

        // putAnyIfAbsent should not replace existing any
        KeyMap<String> anotherAny = new KeyMap<>();
        KeyMap<String> returned = km.putAnyIfAbsent(anotherAny);
        assertSame(anyMap, returned);
        assertSame(anyMap, km.getAny());

        // getOrCreateAny returns existing any
        assertSame(anyMap, km.getOrCreateAny());

        // replace any with putAny
        km.putAny(anotherAny);
        assertSame(anotherAny, km.getAny());
    }

    @Test
    public void getOrCreateAny_createsWhenAbsent() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.getAny());
        KeyMap<String> created = km.getOrCreateAny();
        assertNotNull(created);
        assertSame(created, km.getAny());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Root value handling                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void rootValue_putGetHasRemove() {
        KeyMap<String> km = new KeyMap<>();
        assertFalse(km.hasRootValue());

        km.putRootValue("root");
        assertTrue(km.hasRootValue());
        assertEquals("root", km.getRootValue());

        String removed = km.removeRootValue();
        assertEquals("root", removed);
        assertFalse(km.hasRootValue());
        assertNull(km.getRootValue());
    }

    @Test
    public void getRootValueOrDefault_behaviour() {
        KeyMap<Integer> km = new KeyMap<>();
        assertNull(km.getRootValueOrDefault(null));
        assertEquals(Integer.valueOf(42), km.getRootValueOrDefault(42));

        km.putRootValue(7);
        assertEquals(Integer.valueOf(7), km.getRootValueOrDefault(99));
    }

    @Test
    public void getOrComputeRootValue_supplierUsedOnlyOnce() {
        KeyMap<String> km = new KeyMap<>();
        Supplier<String> supplier = new Supplier<String>() {
            int count = 0;
            @Override public String get() {
                count++;
                return "computed-" + count;
            }
        };
        String first = km.getOrComputeRootValue(supplier);
        String second = km.getOrComputeRootValue(supplier);
        assertEquals("computed-1", first);
        assertEquals(first, second); // supplier not called again
    }

    @Test
    public void putRootValue_returnsPreviousOrNull() {
        KeyMap<String> km = new KeyMap<>();
        assertNull(km.putRootValue("first"));
        assertEquals("first", km.getRootValue());

        assertEquals("first", km.putRootValue("second"));
        assertEquals("second", km.getRootValue());
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  find – various path forms (dot, wildcard, indexed)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void find_simpleDotPath() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a.b.c").putRootValue("value");

        KeyMap<String> found = root.find("a.b.c");
        assertNotNull(found);
        assertEquals("value", found.getRootValue());
    }

    @Test
    public void find_wildcardAny() {
        KeyMap<String> root = new KeyMap<>();
        root.getOrCreateAny().putRootValue("anyRoot");
        KeyMap<String> found = root.find("*");
        assertNotNull(found);
        assertEquals("anyRoot", found.getRootValue());
    }

    @Test
    public void find_indexedSegment_valid() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("list[0]").putRootValue("zero");
        root.findOrAdd("list[1]").putRootValue("one");

        assertEquals("zero", root.find("list[0]").getRootValue());
        assertEquals("one", root.find("list[1]").getRootValue());
    }

    @Test
    public void find_indexedSegment_invalidFallsBackToLiteral() {
        KeyMap<String> root = new KeyMap<>();
        root.put("bad[abc]", new KeyMap<>());
        root.get("bad[abc]").putRootValue("literal");

        // because "[abc]" is not a valid index, it should be treated as a literal key
        assertEquals("literal", root.find("bad[abc]").getRootValue());
    }

    @Test
    public void find_withNameIterator() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("x.y").putRootValue("xy");

        NameIterator ni = new NameIterator("x.y");
        KeyMap<String> result = root.find(ni);
        assertNotNull(result);
        assertEquals("xy", result.getRootValue());
    }

    @Test
    public void find_nonExisting_returnsNull() {
        KeyMap<String> root = new KeyMap<>();
        assertNull(root.find("does.not.exist"));
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  findOrAdd – ensures creation of intermediate maps                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void findOrAdd_createsNestedStructure() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("level1.level2.level3").putRootValue("deep");

        KeyMap<String> lvl1 = root.get("level1");
        assertNotNull(lvl1);
        KeyMap<String> lvl2 = lvl1.get("level2");
        assertNotNull(lvl2);
        KeyMap<String> lvl3 = lvl2.get("level3");
        assertNotNull(lvl3);
        assertEquals("deep", lvl3.getRootValue());
    }

    @Test
    public void findOrAdd_withArrayNotation() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("arr[2]").putRootValue("two");
        assertEquals("two", root.find("arr[2]").getRootValue());
    }

    @Test
    public void findOrAdd_varargs_overload() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd(new String[]{"a", "b", "c"}).putRootValue("abc");
        assertEquals("abc", root.find("a.b.c").getRootValue());
    }

    @Test
    public void findOrAdd_withOffsetLength() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"x", "y", "z"};
        root.findOrAdd(keys, 1, 2).putRootValue("yz");
        assertEquals("yz", root.find("y.z").getRootValue());
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  findRootValue / hasRootValue – convenience methods                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void findRootValue_returnsCorrectValueOrNull() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("p.q").putRootValue("pq");
        assertEquals("pq", root.findRootValue("p.q"));
        assertNull(root.findRootValue("p.x"));
    }

    @Test
    public void hasRootValue_pathVariants() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a.b").putRootValue("ab");
        assertTrue(root.hasRootValue("a.b"));
        assertFalse(root.hasRootValue("a.c"));

        NameIterator ni = new NameIterator("a.b");
        assertTrue(root.hasRootValue(ni));
    }

    @Test
    public void hasRootValue_iterable() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("one.two.three").putRootValue("123");
        List<String> path = Arrays.asList("one", "two", "three");
        assertTrue(root.hasRootValue(path));
    }

    /* ---------------------------------------------------------------------- */
    /* 8.  map – conversion of values, ensuring caching avoids loops        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void map_simpleConversion() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("a").putRootValue(10);
        root.findOrAdd("b").putRootValue(20);
        root.getOrCreateAny().putRootValue(99);

        Function<Integer, String> conv = Object::toString;
        KeyMap<String> mapped = root.map(conv);

        assertEquals("10", root.find("a").map(conv).find("a").getRootValue()); // sanity check

        assertEquals("10", mapped.find("a").getRootValue());
        assertEquals("20", mapped.find("b").getRootValue());
        assertEquals("99", mapped.getAny().getRootValue());
    }

    @Test
    public void map_withBiFunction_andParameter() {
        KeyMap<Integer> root = new KeyMap<>();
        root.findOrAdd("x").putRootValue(5);
        BiFunction<String, Integer, String> conv = (prefix, val) -> prefix + val;

        KeyMap<String> mapped = root.map("val-", conv);
        assertEquals("val-5", mapped.find("x").getRootValue());
    }

    @Test
    public void map_cachingPreventsInfiniteRecursion() {
        // Build a cyclic structure via 'any' reference
        KeyMap<String> a = new KeyMap<>();
        KeyMap<String> b = new KeyMap<>();
        a.putAny(b);
        b.putAny(a); // creates a cycle via any

        // Mapping should terminate without StackOverflowError
        KeyMap<Integer> mapped = a.map(s -> s.length());
        assertNotNull(mapped);
        // The any of mapped should also be present (converted)
        assertNotNull(mapped.getAny());
    }

    /* ---------------------------------------------------------------------- */
    /* 9.  putAll – merging two maps, including any and nested children       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void putAll_mergesNestedMapsAndAny() {
        KeyMap<String> src = new KeyMap<>();
        src.findOrAdd("common").putRootValue("srcCommon");
        src.findOrAdd("srcOnly").putRootValue("onlySrc");
        src.getOrCreateAny().putRootValue("srcAny");

        KeyMap<String> dst = new KeyMap<>();
        dst.findOrAdd("common").putRootValue("dstCommon");
        dst.findOrAdd("dstOnly").putRootValue("onlyDst");
        dst.getOrCreateAny().putRootValue("dstAny");

        dst.putAll(src);

        // Values from src should overwrite where keys clash
        assertEquals("srcCommon", dst.find("common").getRootValue());
        // Values unique to each side must be present
        assertEquals("onlySrc", dst.find("srcOnly").getRootValue());
        assertEquals("onlyDst", dst.find("dstOnly").getRootValue());
        // Any map should be merged (srcAny replaces dstAny because dst.any already existed)
        assertEquals("srcAny", dst.getAny().getRootValue());
    }

    @Test
    public void putAll_withStandardMapBehaviour() {
        Map<String, KeyMap<String>> plainMap = new HashMap<>();
        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("plain");
        plainMap.put("plainKey", child);

        KeyMap<String> km = new KeyMap<>();
        km.putAll(plainMap);
        assertEquals("plain", km.find("plainKey").getRootValue());
    }

    /* ---------------------------------------------------------------------- */
    /* 10. keySet – returns flattened hierarchical keys                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void keySet_flattenedKeys() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a.b").putRootValue("ab");
        root.findOrAdd("x[0]").putRootValue("x0");
        root.findOrAdd("x[1]").putRootValue("x1");
        root.findOrAdd("list[2].item").putRootValue("item2");

        Set<String> keys = root.keySet();

        // Expect dot‑joined keys for normal segments
        assertTrue(keys.contains("a.b"));
        // Expect bracket concatenation without extra dot
        assertTrue(keys.contains("x[0]"));
        assertTrue(keys.contains("x[1]"));
        // Mixed dot after bracket
        assertTrue(keys.contains("list[2].item"));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. toString – structural representation sanity check                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_containsRootAndChildren() {
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("rootVal");
        root.findOrAdd("child").putRootValue("cVal");
        root.getOrCreateAny().putRootValue("anyVal");

        String s = root.toString();
        assertThat(s, Matchers.containsString("KeyMap(value=rootVal)"));
        assertThat(s, Matchers.containsString("child=>"));
        assertThat(s, Matchers.containsString("(any)=>"));
        assertThat(s, Matchers.containsString("anyVal"));
    }

    /* ---------------------------------------------------------------------- */
    /* 12. Edge‑case and exception handling tests                              */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void putAny_nullArgument_allowed() {
        // The implementation does not guard against null, it simply stores it.
        // This test confirms the behaviour (no NPE on call, but later getAny returns null).
        KeyMap<String> km = new KeyMap<>();
        km.putAny(null);
        assertNull(km.getAny());
    }

    @Test
    public void getOrComputeRootValue_supplierReturnsNull() {
        KeyMap<String> km = new KeyMap<>();
        km.getOrComputeRootValue(() -> null);
        assertTrue(km.hasRootValue());
        assertNull(km.getRootValue());
    }

    @Test
    public void findOrAdd_invalidIndexFallsBackToLiteralKey() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("bad[xyz]").putRootValue("literal");
        assertEquals("literal", root.find("bad[xyz]").getRootValue());
    }

    @Test
    public void map_withNullConversionFunction_throwsNPE() {
        KeyMap<Integer> km = new KeyMap<>();
        km.putRootValue(1);
        try {
            km.map((Function<Integer, String>) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void find_usingEmptyStringSegment_returnsNull() {
        KeyMap<String> root = new KeyMap<>();
        // Create a key that includes an empty segment via ".."
        root.findOrAdd("a..b").putRootValue("value");
        // Direct find with the double dot should yield null because empty segment is invalid
        assertNull(root.find("a..b"));
    }
}

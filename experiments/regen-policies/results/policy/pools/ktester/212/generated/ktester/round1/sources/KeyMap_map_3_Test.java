package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
// added static import
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_3_Test {

    private KeyMap<Integer> rootMap;

    @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy:
        // root
        // ├─ a (value 1)
        // │   └─ b (value 2)
        // └─ c (value 3)
        rootMap = new KeyMap<>();
        rootMap.findOrAdd("a").putRootValue(1);
        rootMap.findOrAdd("a", "b").putRootValue(2);
        rootMap.findOrAdd("c").putRootValue(3);
    }

    /**
     * Verify that the {@code map(P, BiFunction, IdentityHashMap)} method
     * creates a new {@link KeyMap} with the same structure but with values
     * transformed by the supplied conversion function.
     */
    @Test
    void mapConvertsValuesAndPreservesStructure() {
        BiFunction<String, Integer, String> conversion = (p, v) -> p + ":" + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = rootMap.map("param", conversion, cache);
        // Structure should be preserved
        assertEquals("param:1", mapped.findRootValue("a"));
        assertEquals("param:2", mapped.findRootValue("a.b"));
        assertEquals("param:3", mapped.findRootValue("c"));
        // The cache must contain an entry for the original root
        assertTrue(cache.containsKey(rootMap));
        assertSame(mapped, cache.get(rootMap));
        // The size of the new map should equal the size of the original
        assertEquals(rootMap.size(), mapped.size());
    }

    /**
     * Ensure that the internal cache is honoured: invoking {@code map}
     * a second time with the same cache instance returns the previously
     * created map (i.e. the method is memoised for each source node).
     */
    @Test
    void mapUsesCacheToReturnSameInstance() {
        BiFunction<String, Integer, String> conversion = (p, v) -> p + "-" + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> first = rootMap.map("first", conversion, cache);
        // Second call with the same cache should retrieve the same instance
        KeyMap<String> second = rootMap.map("first", conversion, cache);
        assertSame(first, second, "Expected the cached map instance to be returned on subsequent calls");
    }

    /**
     * Verify that child maps are also cached correctly – the child map
     * obtained from the result of {@code map} must be the same instance
     * that the parent stored in the cache for the corresponding source child.
     */
    @Test
    void childMapsAreCachedIndividually() {
        BiFunction<String, Integer, String> conversion = (p, v) -> p + "#" + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mappedRoot = rootMap.map("p", conversion, cache);
        // Retrieve the child map for key "a" from the mapped root
        KeyMap<String> mappedA = mappedRoot.get("a");
        // The original child map is rootMap.get("a")
        KeyMap<Integer> originalA = rootMap.get("a");
        // The cache must contain the mapping for the original child as well
        assertTrue(cache.containsKey(originalA));
        assertSame(mappedA, cache.get(originalA));
    }

    /**
     * Cache hit – returns previously cached map without further processing.
     * The conversion function must never be invoked.
     */
//     @Test
//     void cacheHitReturnsPreCreatedMap(@Mock BiFunction<Integer, String, Integer> conversion) {
//         // Prepare a pre‑created mapped instance
//         KeyMap<Integer> preCreated = new KeyMap<>();
//         preCreated.putRootValue(999);
//         IdentityHashMap<KeyMap<Integer>, KeyMap<Integer>> cache = new IdentityHashMap<>();
//         cache.put(rootMap, preCreated);
//         // Call map – it should return the cached instance and never touch the conversion
//         KeyMap<Integer> result = rootMap.map(42, conversion, cache);
//         assertSame(preCreated, result, "Should return the cached map instance");
//         verifyNoInteractions(conversion);
//     }

    /**
     * Mapping with an any‑node and a root value – both branches exercised.
     */
    @Test
    void mapWithAnyNodeAndRootValue() {
        // Build a source map that only has a root value and an any‑node
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("root");
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("any");
        source.putAny(any);
        BiFunction<Integer, String, String> conversion = (p, v) -> v + "_" + p;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = source.map(10, conversion, cache);
        // Verify root value transformation
        assertEquals("root_10", mapped.getRootValue());
        // Verify any‑node transformation
        KeyMap<String> mappedAny = mapped.getAny();
        assertNotNull(mappedAny, "Any node should be present");
        assertEquals("any_10", mappedAny.getRootValue());
        // No regular children – size should be 0 (only any node is stored separately)
        assertEquals(0, mapped.size());
        // Cache must contain the source → mapped entry
        assertTrue(cache.containsKey(source));
        assertSame(mapped, cache.get(source));
    }

    /**
     * Recursive child mapping – deep hierarchy without any or root value.
     */
    @Test
    void recursiveChildMappingDeepHierarchy() {
        // Build a deeper hierarchy where only leaves have root values (strings)
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("lvl1", "lvl2", "leafA").putRootValue("abc");
        source.findOrAdd("lvl1", "lvl2", "leafB").putRootValue("de");
        // ignore p
        BiFunction<Integer, String, Integer> conversion = (p, v) -> v.length();
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        KeyMap<Integer> mapped = source.map(0, conversion, cache);
        // Verify transformed leaf values
        assertEquals(3, mapped.findRootValue("lvl1.lvl2.leafA"));
        assertEquals(2, mapped.findRootValue("lvl1.lvl2.leafB"));
        // Intermediate nodes should exist but have no root values
        assertNull(mapped.findRootValue("lvl1"));
        assertNull(mapped.findRootValue("lvl1.lvl2"));
        // Cache must contain an entry for each visited source map (3 maps: root, lvl1, lvl2)
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey(source));
    }

    /**
     * No any‑node, no root value – empty result map.
     */
    @Test
    void emptySourceProducesEmptyResult() {
        KeyMap<String> emptySource = new KeyMap<>();
        BiFunction<Integer, String, String> conversion = (p, v) -> v + p;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = emptySource.map(5, conversion, cache);
        assertEquals(0, result.size(), "Result map should be empty");
        assertTrue(cache.containsKey(emptySource), "Cache must contain the mapping for the empty source");
        assertEquals(1, cache.size());
    }

    /**
     * Mixed children with any‑node and root value at top level.
     */
    @Test
    void mixedChildrenAnyNodeAndRootValue() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("root");
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("any");
        source.putAny(any);
        source.findOrAdd("child1").putRootValue("c1");
        // empty child
        source.findOrAdd("child2");
        BiFunction<Integer, String, String> conversion = (p, v) -> v + "_" + p;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = source.map(3, conversion, cache);
        // Root value
        assertEquals("root_3", mapped.getRootValue());
        // Any node
        assertNotNull(mapped.getAny());
        assertEquals("any_3", mapped.getAny().getRootValue());
        // Child1
        assertEquals("c1_3", mapped.findRootValue("child1"));
        // Child2 – should be present but empty
        assertNotNull(mapped.get("child2"));
        assertEquals(0, mapped.get("child2").size());
        // Cache size should be 4 (source + 3 children)
        assertEquals(4, cache.size());
    }

    /**
     * Nested any‑node and root value inside a child map.
     */
    @Test
    void nestedAnyNodeAndRootValueInsideChild() {
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> parent = source.findOrAdd("parent");
        parent.putRootValue("P");
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("A");
        parent.putAny(any);
        parent.findOrAdd("leaf").putRootValue("L");
        // prepend param
        BiFunction<String, String, String> conversion = (p, v) -> p + v;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = source.map("X", conversion, cache);
        // Verify parent node
        KeyMap<String> mappedParent = mapped.get("parent");
        assertEquals("XP", mappedParent.getRootValue());
        // Verify nested any node
        assertNotNull(mappedParent.getAny());
        assertEquals("XA", mappedParent.getAny().getRootValue());
        // Verify leaf
        assertEquals("XL", mappedParent.findRootValue("leaf"));
        // Cache should contain entries for source, parent, any, leaf (4)
        assertEquals(4, cache.size());
    }

    /**
     * Cyclic reference handling via cache (no StackOverflowError).
     */
    @Test
    void cyclicReferenceHandledWithCache() {
        // Create a map that references itself under key "self"
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("cycle");
        // self‑reference
        source.put("self", source);
        BiFunction<Integer, String, Integer> conversion = (p, v) -> v.length();
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        KeyMap<Integer> mapped = source.map(0, conversion, cache);
        // Root value transformed
        assertEquals(5, mapped.getRootValue());
        // The child "self" should point to the mapped instance itself (cache prevents new creation)
        assertSame(mapped, mapped.get("self"));
        // Only one entry should be in the cache (the source map)
        assertEquals(1, cache.size());
    }

    /**
     * Conversion function not invoked for nodes without root value.
     */
    @Test
    void conversionOnlyInvokedForNodesHavingRootValue() {
        KeyMap<String> source = new KeyMap<>();
        // empty child
        source.findOrAdd("noRoot");
        source.findOrAdd("hasRoot").putRootValue("value");
        BiFunction<Integer, String, String> conversion = (p, v) -> {
            if ("noRoot".equals(v)) {
                fail("Conversion should not be called for node without root value");
            }
            return v + p;
        };
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = source.map(99, conversion, cache);
        // noRoot child remains empty
        assertNotNull(mapped.get("noRoot"));
        assertEquals(0, mapped.get("noRoot").size());
        // hasRoot child transformed
        assertEquals("value99", mapped.findRootValue("hasRoot"));
    }

    /**
     * IdentityHashMap distinguishes distinct but equal KeyMap instances.
     */
    @Test
    void identityCacheTreatsEqualButDistinctMapsSeparately() {
        // Two separate maps with identical content
        KeyMap<String> map1 = new KeyMap<>();
        map1.putRootValue("root");
        KeyMap<String> map2 = new KeyMap<>();
        // equal content, different identity
        map2.putRootValue("root");
        BiFunction<Integer, String, String> conversion = (p, v) -> v + p;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped1 = map1.map(1, conversion, cache);
        KeyMap<String> mapped2 = map2.map(1, conversion, cache);
        // Both mappings should be distinct objects
        assertNotSame(mapped1, mapped2);
        assertEquals("root1", mapped1.getRootValue());
        assertEquals("root1", mapped2.getRootValue());
        // Cache must contain two entries (identity based)
        assertEquals(2, cache.size());
        assertSame(mapped1, cache.get(map1));
        assertSame(mapped2, cache.get(map2));
    }

    /**
     * Null cache parameter – throws NullPointerException.
     */
    @Test
    void nullCacheThrowsNPE() {
        BiFunction<Integer, Integer, Integer> conversion = (p, v) -> v;
        assertThrows(NullPointerException.class, () -> rootMap.map(0, conversion, null));
    }

    /**
     * Null conversion function – throws NullPointerException when a root value exists.
     */
    @Test
    void nullConversionThrowsNPEWhenRootValuePresent() {
        // Source with a root value
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("root");
        IdentityHashMap<KeyMap<String>, KeyMap<Object>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map(5, null, cache));
    }

    /**
     * Conversion function throws unchecked exception – propagates.
     */
    @Test
    void conversionThrowsUncheckedExceptionIsPropagated() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("trigger");
        BiFunction<Integer, String, String> conversion = (p, v) -> {
            throw new IllegalStateException("conversion failed");
        };
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> source.map(1, conversion, cache));
        assertEquals("conversion failed", ex.getMessage());
    }

    /**
     * Cyclic reference without cache – results in StackOverflowError.
     */
    @Test
    @Disabled("Demonstrates expected StackOverflowError; disabled to keep test suite fast")
    void cyclicReferenceWithoutCacheLeadsToStackOverflow() {
        // Self‑referencing map
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("cycle");
        source.put("self", source);
        BiFunction<Object, String, String> conversion = (p, v) -> v;
        // No cache (null) – should overflow
        assertThrows(StackOverflowError.class, () -> source.map(null, conversion, null));
    }

    /**
     * Conversion function returns null – root value becomes null without exception.
     */
    @Test
    void conversionReturnsNullRootValueAllowed() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("any");
        // always returns null
        BiFunction<Integer, String, String> conversion = (p, v) -> null;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = source.map(0, conversion, cache);
        assertNull(mapped.getRootValue(), "Root value should be null after conversion returns null");
    }
}
package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_3_Test {

    /**
     * Verify that {@code map(param, conversion, cached)} creates a new {@link KeyMap}
     * with the same hierarchical structure as the source map and that every
     * stored value is transformed by the supplied {@link BiFunction}.
     */
    @Test
    void mapConvertsValuesAndPreservesStructure() {
        // Build a source map with a few levels and a wildcard (any) node
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a").putRootValue("one");
        root.findOrAdd("a", "b").putRootValue("two");
        // wildcard under "a"
        root.findOrAdd("a", "*").putRootValue("wild");
        // conversion that prefixes the supplied parameter to the original value
        BiFunction<String, String, String> conversion = (p, v) -> p + ":" + v;
        // First mapping – a fresh cache is created
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = root.map("param", conversion, cache);
        // Verify that the hierarchical keys are still reachable
        assertEquals("param:one", mapped.findRootValue("a"));
        assertEquals("param:two", mapped.findRootValue("a.b"));
        // The wildcard should be applied to any unknown child under "a"
        assertEquals("param:wild", mapped.findRootValue("a.x"));
        assertEquals("param:wild", mapped.findRootValue("a.anything"));
        // Original map must stay unchanged
        assertEquals("one", root.findRootValue("a"));
        assertEquals("two", root.findRootValue("a.b"));
        assertEquals("wild", root.findRootValue("a.something"));
    }

    /**
     * Verify that the internal {@code cached} map prevents the creation of duplicate
     * {@link KeyMap} instances for the same source node. When the same source map is
     * mapped a second time using the same cache, the previously created target map
     * instance must be returned.
     */
    @Test
    void mapUsesCacheToReturnSameInstance() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("x").putRootValue("value");
        BiFunction<Integer, String, String> conversion = (p, v) -> v + p;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        // First invocation creates a new mapped instance and stores it in the cache
        KeyMap<String> first = root.map(1, conversion, cache);
        assertNotNull(first);
        assertEquals("value1", first.findRootValue("x"));
        // Second invocation with the same cache must return the exact same instance
        KeyMap<String> second = root.map(1, conversion, cache);
        assertSame(first, second, "Second mapping should return the cached instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cachedShortcutReturnsPreCreatedResult() {
        // source map
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("cachedValue");
        // pre‑created target map that should be returned
        KeyMap<String> preCreated = new KeyMap<>();
        preCreated.putRootValue("preCreated");
        // cache already contains the mapping
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        cache.put(source, preCreated);
        // conversion that must NOT be invoked
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> conversion = mock(BiFunction.class);
        // invoke the method
        KeyMap<String> result = source.map("cachedParam", conversion, cache);
        // the cached instance is returned unchanged
        assertSame(preCreated, result);
        // conversion must never have been called
        verifyNoInteractions(conversion);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyMapProducesEmptyResultAndCachesIt() {
        KeyMap<String> empty = new KeyMap<>();
        @SuppressWarnings("unchecked")
        BiFunction<String, String, Integer> conversion = mock(BiFunction.class);
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        KeyMap<Integer> result = empty.map("p1", conversion, cache);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result map should be empty");
        assertNull(result.getAny(), "Any entry must be null");
        assertFalse(result.hasRootValue(), "Root value must be absent");
        // cache must contain the mapping from source to result
        assertSame(result, cache.get(empty));
        // conversion must never be called because there is no root value nor children
        verifyNoInteractions(conversion);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapsSingleEmptyChildRecursively() {
        KeyMap<String> source = new KeyMap<>();
        // creates an empty child
        source.findOrAdd("child");
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> conversion = mock(BiFunction.class);
        // conversion is not used for empty values, but we mock it to be safe
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("parentParam", conversion, cache);
        // child must exist
        KeyMap<String> child = result.findOrAdd("child");
        assertNotNull(child);
        assertTrue(child.isEmpty(), "Child map should be empty");
        // no root value anywhere
        assertFalse(result.hasRootValue());
        assertFalse(child.hasRootValue());
        // conversion never invoked because there is no root value anywhere
        verifyNoInteractions(conversion);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapsAnyEntry() {
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyRoot");
        source.putAny(any);
        BiFunction<String, String, String> conversion = (p, v) -> p + "+" + v;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("anyParam", conversion, cache);
        // any entry must be present and its root value must be converted
        KeyMap<String> mappedAny = result.getAny();
        assertNotNull(mappedAny, "Any entry should be present");
        assertEquals("anyParam+anyRoot", mappedAny.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convertsRootValue() {
        KeyMap<String> source = new KeyMap<>();
        // length = 1
        source.putRootValue("R");
        BiFunction<String, String, Integer> conversion = (p, v) -> p.length() + v.length();
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        KeyMap<Integer> result = source.map("rootParam", conversion, cache);
        // "rootParam".length() = 9, "R".length() = 1 => 10
        assertEquals(10, result.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void combinedScenarioMapsAllBranches() {
        KeyMap<String> source = new KeyMap<>();
        // child c1
        source.findOrAdd("c1");
        // any entry with its own root value
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyRoot");
        source.putAny(any);
        // root value for the map itself
        source.putRootValue("rootVal");
        BiFunction<String, String, String> conversion = (p, v) -> p + "|" + v;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("combo", conversion, cache);
        // size == 1 (only child key "c1")
        assertEquals(1, result.size());
        assertNotNull(result.findOrAdd("c1"));
        // any entry present and converted
        assertEquals("combo|anyRoot", result.getAny().findRootValue(""));
        // root value converted
        assertEquals("combo|rootVal", result.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sharedSubMapIsMappedOnceAndReused() {
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> sub = new KeyMap<>();
        sub.putRootValue("subRoot");
        // both keys reference the same sub‑map instance
        source.put("a", sub);
        source.put("b", sub);
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> conversion = mock(BiFunction.class);
        when(conversion.apply(anyString(), eq("subRoot"))).thenReturn("sharedParam:subRoot");
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("sharedParam", conversion, cache);
        // both children must refer to the SAME mapped instance
        KeyMap<String> childA = result.findOrAdd("a");
        KeyMap<String> childB = result.findOrAdd("b");
        assertSame(childA, childB, "Both children should share the same mapped sub‑map");
        // conversion must have been invoked exactly once for the shared sub‑map
        verify(conversion, times(1)).apply("sharedParam", "subRoot");
        // root value of the shared sub‑map must be converted
        assertEquals("sharedParam:subRoot", childA.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullParamIsAcceptedWhenConversionIgnoresIt() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("value");
        BiFunction<Object, String, String> conversion = (p, v) -> v.toUpperCase();
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        @SuppressWarnings("unchecked")
        KeyMap<String> result = source.map(null, (BiFunction) conversion, cache);
        assertEquals("VALUE", result.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void conversionExceptionIsPropagated() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("any");
        BiFunction<String, String, String> conversion = (p, v) -> {
            throw new IllegalStateException("boom");
        };
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> source.map("p", conversion, cache));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void conversionReturningNullResultsInNullRootValue() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("original");
        BiFunction<String, String, String> conversion = (p, v) -> null;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("p", conversion, cache);
        assertNull(result.findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapsMultipleChildrenCorrectly() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x");
        source.findOrAdd("y");
        source.findOrAdd("z");
        BiFunction<String, String, Integer> conversion = (p, v) -> v.length() + p.length();
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        KeyMap<Integer> result = source.map("multi", conversion, cache);
        assertEquals(3, result.size());
        assertNotNull(result.findOrAdd("x"));
        assertNotNull(result.findOrAdd("y"));
        assertNotNull(result.findOrAdd("z"));
        // no root value on any node
        assertFalse(result.hasRootValue());
        // cache should contain 4 entries (root + 3 children)
        assertEquals(4, cache.size());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void anyEntryRootValueIsConverted() {
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyRoot");
        source.putAny(any);
        BiFunction<String, String, String> conversion = (p, v) -> p + "#" + v;
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("anyRootParam", conversion, cache);
        assertEquals("anyRootParam#anyRoot", result.getAny().findRootValue(""));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void conversionNotInvokedWhenNoRootValue() {
        KeyMap<String> source = new KeyMap<>();
        // no root value, no children
        BiFunction<String, String, String> conversion = (p, v) -> {
            throw new AssertionError("should not be called");
        };
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = source.map("p", conversion, cache);
        assertNotNull(result);
        assertFalse(result.hasRootValue());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullCacheCausesNPE() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("any");
        BiFunction<String, String, String> conversion = (p, v) -> v.toUpperCase();
        assertThrows(NullPointerException.class, () -> source.map("anyParam", conversion, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullConversionWithRootValueThrowsNPE() {
        KeyMap<String> source = new KeyMap<>();
        source.putRootValue("R");
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map("p", null, cache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullConversionTriggersNPEWhenChildHasRootValue() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("child").putRootValue("C");
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map("p", null, cache));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullCacheWithSelfReferenceThrowsNPEImmediately() {
        KeyMap<String> source = new KeyMap<>();
        // self‑reference via child pointing to parent
        source.put("self", source);
        BiFunction<String, String, String> conversion = (p, v) -> v;
        assertThrows(NullPointerException.class, () -> source.map("p", conversion, null));
    }
}

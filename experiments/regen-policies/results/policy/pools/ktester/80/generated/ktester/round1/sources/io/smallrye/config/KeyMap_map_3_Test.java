package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_3_Test {

    /**
     * Verify that {@code map(param, conversion, cached)} creates a new {@link KeyMap}
     * with the same hierarchy and that the conversion function is applied to every
     * stored root value (including the {@code any} node).
     */
    @Test
    void mapShouldConvertAllRootValuesAndPreserveStructure() {
        // Build a source map:
        // root
        // ├─ a (root value = 1)
        // │   └─ b (root value = 2)
        // └─ any (root value = 5) – this is the wildcard/any node
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue(1);
        source.findOrAdd("a", "b").putRootValue(2);
        KeyMap<Integer> anyNode = new KeyMap<>();
        anyNode.putRootValue(5);
        source.putAny(anyNode);
        // Conversion: concatenate the param string with the integer value
        BiFunction<String, Integer, String> conversion = (p, v) -> p + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        // Execute the method under test
        KeyMap<String> result = source.map("X", conversion, cache);
        // --------------------------------------------------------------------
        // Verify structure
        // --------------------------------------------------------------------
        // The result must contain the same keys as the source (a and a.b)
        assertNotNull(result.find("a"));
        KeyMap<String> aNode = result.find("a");
        assertNotNull(aNode);
        KeyMap<String> abNode = aNode.find("b");
        assertNotNull(abNode);
        // The any node must also be present
        assertNotNull(result.getAny());
        // --------------------------------------------------------------------
        // Verify conversion of root values
        // --------------------------------------------------------------------
        assertEquals("X1", result.find("a").getRootValue());
        assertEquals("X2", abNode.getRootValue());
        assertEquals("X5", result.getAny().getRootValue());
        // --------------------------------------------------------------------
        // Verify that the cache contains an entry for the original root map
        // --------------------------------------------------------------------
        assertSame(result, cache.get(source), "Result should be cached for the source instance");
    }

    /**
     * Verify that repeated calls with the same {@code cached} map return the already
     * cached {@link KeyMap} instance, i.e. the method does not create a new map when
     * the source instance is already present in the cache.
     */
    @Test
    void mapShouldReturnCachedInstanceOnSubsequentCalls() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue(10);
        BiFunction<String, Integer, String> conversion = (p, v) -> p + ":" + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        // First invocation creates and caches the new map
        KeyMap<String> first = source.map("P", conversion, cache);
        assertNotNull(first);
        assertEquals("P:10", first.find("x").getRootValue());
        // Second invocation should retrieve the same instance from the cache
        KeyMap<String> second = source.map("P", conversion, cache);
        assertSame(first, second, "Subsequent call must return the cached instance");
    }

    /**
     * Verify that the method correctly handles an empty source map (no children,
     * no root value, no any node) – it should return an empty {@link KeyMap}
     * without throwing any exception.
     */
    @Test
    void mapOnEmptyKeyMapReturnsEmptyResult() {
        KeyMap<Integer> empty = new KeyMap<>();
        // never used
        BiFunction<String, Integer, String> conversion = (p, v) -> p + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = empty.map("any", conversion, cache);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Resulting map should be empty");
        assertTrue(result.keySet().isEmpty(), "Key set of the result should be empty");
        assertNull(result.getRootValue(), "Root value of an empty map should be null");
        assertNull(result.getAny(), "Any node of an empty map should be null");
    }

    /**
     * Cache‑hit scenario – the source {@link KeyMap} is already present in the
     * {@code cached} map. The method must return the cached instance without
     * invoking the conversion function or recursing into children.
     */
    @Test
    void mapShouldReturnCachedInstanceWithoutInvokingConversion() {
        // Prepare source map with a root value (to make conversion observable)
        KeyMap<Integer> source = new KeyMap<>();
        source.putRootValue(99);
        // Prepare a pre‑mapped instance that will be stored in the cache
        KeyMap<String> preMapped = new KeyMap<>();
        preMapped.putRootValue("cached");
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        cache.put(source, preMapped);
        // Mock conversion – we expect it *never* to be called
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, String> conversion = Mockito.mock(BiFunction.class);
        // Call the method under test
        KeyMap<String> result = source.map("ignored", conversion, cache);
        // Verify that the cached instance is returned
        assertSame(preMapped, result, "Should return the cached map instance");
        // Verify conversion was never invoked
        Mockito.verifyNoInteractions(conversion);
    }

    /**
     * Simple leaf mapping – a {@link KeyMap} without children, any node or root
     * value should produce an empty map and must not call the conversion
     * function.
     */
    @Test
    void mapOnLeafWithoutDataReturnsEmptyMapAndDoesNotInvokeConversion() {
        // completely empty
        KeyMap<Integer> leaf = new KeyMap<>();
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, String> conversion = Mockito.mock(BiFunction.class);
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> result = leaf.map("test", conversion, cache);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result of mapping an empty leaf should be empty");
        assertNull(result.getRootValue(), "No root value should be present");
        assertNull(result.getAny(), "No any node should be present");
        // Conversion must not have been called at all
        Mockito.verifyNoInteractions(conversion);
    }

    /**
     * Passing a {@code null} {@code cached} map should cause a
     * {@link NullPointerException} at the very first line of the method.
     */
    @Test
    void mapWithNullCacheThrowsNullPointerException() {
        KeyMap<Integer> source = new KeyMap<>();
        source.putRootValue(1);
        BiFunction<String, Integer, String> conversion = (p, v) -> p + v;
        assertThrows(NullPointerException.class, () -> source.map("anyParam", conversion, null), "Calling map with a null cache must throw NPE");
    }

    /**
     * When the supplied {@code conversion} function is {@code null} and the
     * source map has a root value, the method should throw a
     * {@link NullPointerException} because it tries to invoke
     * {@code conversion.apply(...)}.
     */
    @Test
    void mapWithNullConversionAndRootValueThrowsNullPointerException() {
        KeyMap<Integer> source = new KeyMap<>();
        // ensure a root value exists
        source.putRootValue(42);
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map("p", null, cache), "Null conversion should cause NPE when a root value is present");
    }

    /**
     * If the conversion function throws a checked runtime exception (e.g.
     * {@link IllegalArgumentException}), the exception must propagate unchanged.
     */
    @Test
    void mapPropagationOfExceptionThrownByConversion() {
        KeyMap<Integer> source = new KeyMap<>();
        source.putRootValue(7);
        BiFunction<String, Integer, String> conversion = (p, v) -> {
            throw new IllegalArgumentException("conversion failed");
        };
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> source.map("p", conversion, cache));
        assertEquals("conversion failed", thrown.getMessage());
    }

    /**
     * When {@code param} is {@code null} and the conversion function dereferences
     * it, a {@link NullPointerException} should be propagated.
     */
    @Test
    void mapConversionDereferencingNullParamThrowsNullPointerException() {
        KeyMap<Integer> source = new KeyMap<>();
        source.putRootValue(5);
        BiFunction<String, Integer, String> conversion = (p, v) -> p.toString() + ":" + v;
        IdentityHashMap<KeyMap<Integer>, KeyMap<String>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map(null, conversion, cache), "Conversion should throw NPE when param is null");
    }

    /**
     * When the stored root value is {@code null} and the conversion function
     * accesses the value, a {@link NullPointerException} must be propagated.
     */
    @Test
    void mapConversionDereferencingNullValueThrowsNullPointerException() {
        KeyMap<Integer> source = new KeyMap<>();
        // explicit null root value
        source.putRootValue(null);
        // will NPE on v
        BiFunction<String, Integer, Integer> conversion = (p, v) -> v.intValue();
        IdentityHashMap<KeyMap<Integer>, KeyMap<Integer>> cache = new IdentityHashMap<>();
        assertThrows(NullPointerException.class, () -> source.map("p", conversion, cache), "Conversion should throw NPE when the stored value is null");
    }
}

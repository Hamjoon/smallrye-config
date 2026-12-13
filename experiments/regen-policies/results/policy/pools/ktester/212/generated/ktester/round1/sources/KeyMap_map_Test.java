package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_Test {

    /**
     * The source map that will be used as the basis for all tests.
     */
    private KeyMap<Integer> source;

    /**
     * A simple parameter that will be passed to the conversion function.
     */
    private static final String PREFIX = "val-";

    @BeforeEach
    void setupBeforeEach() {
        /**
         * Build a small hierarchical map:
         *
         * root (no value)
         * ├─ foo          -> 1
         * │   └─ bar     -> 2
         * └─ list[0]     -> 3
         */
        source = new KeyMap<>();
        source.findOrAdd("root", "foo").putRootValue(1);
        source.findOrAdd("root", "foo", "bar").putRootValue(2);
        source.findOrAdd("list[0]").putRootValue(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference so that each test gets a fresh instance.
        source = null;
    }

    private static Stream<Arguments> emptyMapProvider() {
        BiFunction<String, Object, String> conv = (p, v) -> p + ":" + v;
        return Stream.of(Arguments.of(new KeyMap<>(), "any", conv));
    }

    /**
     * Verify that {@code map(P, BiFunction)} creates a new {@link KeyMap}
     * with the same hierarchical structure but with the root values transformed
     * by the supplied conversion function.
     */
    @Test
    void mapShouldConvertRootValuesPreservingStructure() {
        // Convert an Integer value into a String by prefixing it with a constant.
        BiFunction<String, Integer, String> conversion = (p, v) -> p + v;
        KeyMap<String> mapped = source.map(PREFIX, conversion);
        // The original map must stay unchanged.
        assertEquals(1, source.findRootValue("root.foo"));
        assertEquals(2, source.findRootValue("root.foo.bar"));
        assertEquals(3, source.findRootValue("list[0]"));
        // The new map must contain the converted values.
        assertEquals(PREFIX + 1, mapped.findRootValue("root.foo"));
        assertEquals(PREFIX + 2, mapped.findRootValue("root.foo.bar"));
        assertEquals(PREFIX + 3, mapped.findRootValue("list[0]"));
        // Nodes that did not have a root value in the source should also be absent
        // in the mapped instance.
        assertNull(mapped.findRootValue("root"));
        assertNull(mapped.findRootValue("non.existent"));
    }

    /**
     * When the conversion function returns {@code null} the resulting map must
     * contain a {@code null} root value for that node (the node itself is still present).
     */
    @Test
    void mapWithNullResultKeepsNodeStructure() {
        // always null
        BiFunction<String, Integer, String> conversion = (p, v) -> null;
        KeyMap<String> mapped = source.map(PREFIX, conversion);
        // All previously existing root values become null.
        assertNull(mapped.findRootValue("root.foo"));
        assertNull(mapped.findRootValue("root.foo.bar"));
        assertNull(mapped.findRootValue("list[0]"));
        // The keys themselves must still be reachable.
        assertTrue(mapped.keySet().contains("root.foo"));
        assertTrue(mapped.keySet().contains("root.foo.bar"));
        assertTrue(mapped.keySet().contains("list[0]"));
    }

    /**
     * Mapping with an identity conversion (i.e. the value is returned unchanged) should
     * produce a map that is equal in terms of root values, but it must be a distinct
     * instance.
     */
    @Test
    void mapWithIdentityConversionCreatesDistinctInstance() {
        BiFunction<String, Integer, Integer> identity = (p, v) -> v;
        KeyMap<Integer> mapped = source.map(PREFIX, identity);
        // Values are identical to the source.
        assertEquals(1, mapped.findRootValue("root.foo"));
        assertEquals(2, mapped.findRootValue("root.foo.bar"));
        assertEquals(3, mapped.findRootValue("list[0]"));
        // Ensure the returned map is not the same object as the source.
        assertNotSame(source, mapped);
    }

    /**
     * Empty map mapping – the result must be an empty KeyMap and the source must stay unchanged.
     */
    @Test
    void emptyMapMappingReturnsEmptyResult() {
        KeyMap<Object> empty = new KeyMap<>();
        BiFunction<String, Object, String> conversion = (p, v) -> p + ":" + v;
        KeyMap<String> mapped = empty.map("any", conversion);
        assertTrue(mapped.isEmpty(), "Mapped map should be empty");
        assertEquals(0, mapped.size(), "Mapped map size should be 0");
        assertNull(mapped.getRootValue(), "Root value of empty map must be null");
        assertTrue(empty.isEmpty(), "Original empty map must stay unchanged");
    }

    /**
     * Mapping a non‑empty map with root value and children – verifies that
     * every stored value is transformed and the hierarchy is preserved.
     */
    @Test
    void mappingNonEmptyMapTransformsAllValues() {
        // Build a map with a root value and two children.
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(10);
        map.findOrAdd("child1").putRootValue(20);
        map.findOrAdd("child2").putRootValue(30);
        BiFunction<String, Integer, String> conversion = (p, v) -> p + "-" + v;
        KeyMap<String> mapped = map.map("prefix", conversion);
        // Verify hierarchy size
        assertEquals(map.size(), mapped.size(), "Mapped map should have same size as source");
        // Verify transformed values
        assertEquals("prefix-10", mapped.getRootValue());
        assertEquals("prefix-20", mapped.findRootValue("child1"));
        assertEquals("prefix-30", mapped.findRootValue("child2"));
        // Original map unchanged
        assertEquals(10, map.getRootValue());
        assertEquals(20, map.findRootValue("child1"));
        assertEquals(30, map.findRootValue("child2"));
    }

    /**
     * Mapping with a {@code null} parameter – the conversion function must be able
     * to handle the null without throwing NPE.
     */
    @Test
    void mappingWithNullParamIsHandledByConversion() {
        BiFunction<Object, Integer, String> conversion = (p, v) -> (p == null ? "null" : p.toString()) + ":" + v;
        KeyMap<String> mapped = source.map(null, conversion);
        assertEquals("null:1", mapped.findRootValue("root.foo"));
        assertEquals("null:2", mapped.findRootValue("root.foo.bar"));
        assertEquals("null:3", mapped.findRootValue("list[0]"));
    }

    /**
     * Conversion function throws a runtime exception – the exception must propagate
     * and the original map must stay untouched.
     */
    @Test
    void conversionFunctionExceptionIsPropagated() {
        // Add a node with value 5 to trigger the exception.
        source.findOrAdd("trigger").putRootValue(5);
        BiFunction<String, Integer, Integer> conversion = (p, v) -> {
            if (v == 5) {
                throw new IllegalArgumentException("bad value");
            }
            return v * 2;
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> source.map("any", conversion));
        assertEquals("bad value", ex.getMessage());
        // Ensure original map is unchanged.
        assertEquals(5, source.findRootValue("trigger"));
        assertEquals(1, source.findRootValue("root.foo"));
    }

    /**
     * Conversion returns {@code null} for every entry – the resulting map must store
     * {@code null} root values while preserving the key hierarchy.
     */
    @Test
    void conversionReturningNullProducesNullRootValues() {
        BiFunction<String, Integer, String> conversion = (p, v) -> null;
        KeyMap<String> mapped = source.map("ignored", conversion);
        assertNull(mapped.findRootValue("root.foo"));
        assertNull(mapped.findRootValue("root.foo.bar"));
        assertNull(mapped.findRootValue("list[0]"));
        // The hierarchy must still be present.
        assertTrue(mapped.keySet().contains("root.foo"));
        assertTrue(mapped.keySet().contains("root.foo.bar"));
        assertTrue(mapped.keySet().contains("list[0]"));
    }

    /**
     * Shared subtree caching – the same child instance referenced by two different keys
     * must be mapped only once and the resulting map must keep reference equality.
     */
    @Test
    void sharedSubtreeIsReusedViaIdentityCache() {
        // Build a shared child.
        KeyMap<Integer> shared = new KeyMap<>();
        shared.putRootValue(99);
        // Create a source map with two keys pointing to the same child.
        KeyMap<Integer> map = new KeyMap<>();
        map.put("a", shared);
        map.put("b", shared);
        BiFunction<Integer, Integer, String> conversion = (p, v) -> v + p.toString();
        KeyMap<String> mapped = map.map(42, conversion);
        // Both keys must point to the same mapped child instance.
        KeyMap<String> aMapped = mapped.get("a");
        KeyMap<String> bMapped = mapped.get("b");
        assertSame(aMapped, bMapped, "Shared subtree should be reused in the result");
        // Verify conversion was applied only once (value 99 -> "9942").
        assertEquals("9942", aMapped.getRootValue());
    }

    /**
     * Mapping with different generic types – param is {@link Integer}, values are {@link Boolean}.
     */
    @Test
    void mappingWithDifferentGenericTypesWorks() {
        KeyMap<Boolean> boolMap = new KeyMap<>();
        boolMap.putRootValue(true);
        boolMap.findOrAdd("child").putRootValue(false);
        BiFunction<Integer, Boolean, String> conversion = (p, v) -> "P" + p + ":" + v;
        KeyMap<String> mapped = boolMap.map(7, conversion);
        assertEquals("P7:true", mapped.getRootValue());
        assertEquals("P7:false", mapped.findRootValue("child"));
    }

    /**
     * Identity conversion (parameter ignored) – the result map must be a distinct instance
     * but contain the same values.
     */
    @Test
    void identityConversionWithIgnoredParamCreatesDistinctMap() {
        KeyMap<Double> doubleMap = new KeyMap<>();
        doubleMap.putRootValue(1.5);
        doubleMap.findOrAdd("c1").putRootValue(2.5);
        BiFunction<String, Double, Double> identity = (p, v) -> v;
        KeyMap<Double> mapped = doubleMap.map("unused", identity);
        assertEquals(1.5, mapped.getRootValue());
        assertEquals(2.5, mapped.findRootValue("c1"));
        assertNotSame(doubleMap, mapped, "Result must be a different instance");
    }

    /**
     * Passing a {@code null} conversion function must throw {@link NullPointerException}
     * before any traversal occurs.
     */
    @Test
    void nullConversionFunctionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> source.map("any", null));
    }

    /**
     * If a child entry is {@code null}, the map operation should fail with
     * {@link NullPointerException} when it attempts to recurse into it.
     */
    @Test
    void nullChildEntryCausesNPE() {
        // Directly put a null child into the source map.
        source.put("nullKey", null);
        BiFunction<String, Integer, String> conversion = (p, v) -> p + ":" + v;
        assertThrows(NullPointerException.class, () -> source.map("test", conversion));
    }

    /**
     * Self‑referential map (cycle) handling – the current implementation does not detect cycles,
     * therefore a {@link StackOverflowError} is expected.
     */
    @Test
    @Disabled("Demonstrates current limitation – uncomment to see StackOverflowError")
    void selfReferentialMapLeadsToStackOverflow() {
        // Create a cycle: map contains itself as a child.
        source.put("self", source);
        BiFunction<String, Integer, String> conversion = (p, v) -> p + ":" + v;
        assertThrows(StackOverflowError.class, () -> source.map("cycle", conversion));
    }

    @ParameterizedTest(name = "[{index}] Empty map mapping")
    @MethodSource("emptyMapProvider")
    void parameterizedEmptyMapMapping(KeyMap<Object> map, String param, BiFunction<String, Object, String> conversion) {
        KeyMap<String> result = map.map(param, conversion);
        assertTrue(result.isEmpty(), "Result should be empty");
        assertEquals(0, result.size());
    }
}
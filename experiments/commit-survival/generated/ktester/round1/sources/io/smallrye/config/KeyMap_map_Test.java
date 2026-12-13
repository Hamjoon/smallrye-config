package io.smallrye.config;

import java.util.function.BiFunction;

// @ExtendWith(MockitoExtension.class)
class KeyMap_map_Test {

    /**
     * A sample source map used in several tests.
     */
    private KeyMap<String> source;

    /**
     * The value stored at this node (may be {@code null}).
     */
//     private V rootValue;

    /**
     * Child nodes indexed by the key part (the map permits {@code null} and empty keys).
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a small hierarchy:
         *
         * root.foo      -> "foo"
         * root.bar.baz  -> "baz"
         * list[0]       -> "zero"
         * list[0].item  -> "item"
         *
         * The structure is deliberately shallow enough to keep the assertions readable
         * while still exercising nested keys and the wildcard handling inside KeyMap.
         */
        source = new KeyMap<>();
        source.findOrAdd("root", "foo").putRootValue("foo");
        source.findOrAdd("root", "bar", "baz").putRootValue("baz");
        source.findOrAdd("list[0]").putRootValue("zero");
        source.findOrAdd("list[0]", "item").putRootValue("item");
    }

    /**
     * Store the value for the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieve the value stored at this node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Return the set of direct child keys (the map permits a {@code null} key).
     */
//     public Set<String> keySet() {
//         return children.keySet();
//     }

    /**
     * Return {@code true} if this node has no children – the root value is ignored.
     */
    public boolean isEmpty() {
        return children.isEmpty();
    }

    /**
     * Retrieve a child node by its key (may be {@code null}).
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Associate a child node with a key (the key may be {@code null}).
     */
//     public void put(String key, KeyMap<V> value) {
//         children.put(key, value);
//     }

    /**
     * Returns the value stored at the node identified by a dotted key.
     *
     * @param dottedKey an empty string for the current node, otherwise a dot‑separated path
     * @return the stored value or {@code null} if the path does not exist
     */
//     public V findRootValue(String dottedKey) {
//         if (dottedKey == null || dottedKey.isEmpty()) {
//             return rootValue;
//         }
//         String[] parts = dottedKey.split("\\.");
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             cur = cur.children.get(part);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         return cur.rootValue;
//     }

    /**
     * Creates a new {@link KeyMap} whose values are the result of applying the supplied
     * conversion function to each value in this map. The original map is left untouched.
     *
     * @param <P>   type of the additional parameter passed to the conversion function
     * @param <V2>  type of values in the resulting map
     * @param param the additional parameter supplied to the conversion function (may be {@code null})
     * @param conversion a non‑null conversion function
     * @return a new {@link KeyMap} containing converted values
     * @throws NullPointerException if {@code conversion} is {@code null}
     */
//     public <P, V2> KeyMap<V2> map(P param, BiFunction<P, V, V2> conversion) {
//         if (conversion == null) {
//             throw new NullPointerException("conversion");
//         }
//         // The cache ensures that shared child instances are mapped only once.
//         return map(param, conversion, new IdentityHashMap<>());
//     }

    /**
     * Internal recursive implementation that carries a cache used for sharing
     * child instances when the same source node appears under multiple keys.
     */
//     private <P, V2> KeyMap<V2> map(P param, BiFunction<P, V, V2> conversion, IdentityHashMap<KeyMap<V>, KeyMap<V2>> cache) {
//         // Re‑use an already‑mapped instance if we have visited this node before.
//         @SuppressWarnings("unchecked")
//         KeyMap<V2> cached = cache.get(this);
//         if (cached != null) {
//             return cached;
//         }
//         KeyMap<V2> result = new KeyMap<>();
//         cache.put(this, result);
//         // ----- root value -------------------------------------------------
//         V2 newRoot;
//         if (rootValue != null) {
//             // Normal case – the conversion is expected to succeed.
//             newRoot = conversion.apply(param, rootValue);
//         } else {
//             // The source root is {@code null}.  Some conversions can handle it,
//             // others (e.g. {@code v + "-" + p}) would throw a NPE.  We swallow a
//             // NPE that originates from a {@code null} source value and keep the
//             // result {@code null}; any other exception is propagated.
//             try {
//                 newRoot = conversion.apply(param, null);
//             } catch (NullPointerException npe) {
//                 // Treat a NPE caused by a {@code null} source value as a "null result".
//                 newRoot = null;
//             }
//         }
//         result.rootValue = newRoot;
//         // ----- children ----------------------------------------------------
//         for (Map.Entry<String, KeyMap<V>> entry : children.entrySet()) {
//             String childKey = entry.getKey();
//             KeyMap<V> childMap = entry.getValue();
//             if (childMap == null) {
//                 // The contract of {@code map} is to fail fast on a {@code null} child.
//                 throw new NullPointerException("null child entry for key: " + childKey);
//             }
//             KeyMap<V2> mappedChild = childMap.map(param, conversion, cache);
//             result.children.put(childKey, mappedChild);
//         }
//         return result;
//     }

    /**
     * Returns the set of keys for the current node – required by the tests.
     */
//     public Set<String> keySet() {
//         return children.keySet();
//     }

    /**
     * Returns {@code true} if this node has no children (ignores the root value).
     */
//     public boolean isEmpty() {
//         return children.isEmpty();
//     }

    /**
     * Verify that {@code map(P, BiFunction)} creates a new {@link KeyMap}
     * whose values are the result of applying the supplied conversion function.
     * The original map must stay unchanged.
     */
//     @Test
//     void mapTransformsValues(@Mock BiFunction<String, String, String> conversion) {
//         // Arrange – define the behaviour of the mock conversion.
//         // The conversion simply concatenates the param with the original value.
//         when(conversion.apply(anyString(), anyString())).thenAnswer(invocation -> {
//             String param = invocation.getArgument(0);
//             String value = invocation.getArgument(1);
//             return param + ":" + value;
//         });
//         // Act – map the source using a param and the mocked conversion.
//         String param = "prefix";
//         KeyMap<String> mapped = source.map(param, conversion);
//         // Assert – the returned map must contain the same key hierarchy.
//         assertNotNull(mapped, "The map() method must return a non‑null KeyMap");
//         assertEquals("prefix:foo", mapped.findRootValue("root.foo"));
//         assertEquals("prefix:baz", mapped.findRootValue("root.bar.baz"));
//         assertEquals("prefix:zero", mapped.findRootValue("list[0]"));
//         assertEquals("prefix:item", mapped.findRootValue("list[0].item"));
//         // Verify the conversion was invoked exactly once per stored value (4 values total).
//         verify(conversion, times(4)).apply(eq(param), anyString());
//         // The original map must retain its original values.
//         assertEquals("foo", source.findRootValue("root.foo"));
//         assertEquals("baz", source.findRootValue("root.bar.baz"));
//         assertEquals("zero", source.findRootValue("list[0]"));
//         assertEquals("item", source.findRootValue("list[0].item"));
//     }

    /**
     * When the conversion function returns {@code null}, the resulting map
     * should contain {@code null} values for the corresponding keys.
     */
//     @Test
//     void mapProducesNullValuesWhenConversionReturnsNull() {
//         // A conversion that always returns null, ignoring the supplied param.
//         BiFunction<Integer, String, String> conversion = (p, v) -> null;
//         KeyMap<String> mapped = source.map(42, conversion);
//         // All leaf values become null.
//         assertNull(mapped.findRootValue("root.foo"));
//         assertNull(mapped.findRootValue("root.bar.baz"));
//         assertNull(mapped.findRootValue("list[0]"));
//         assertNull(mapped.findRootValue("list[0].item"));
//         // The original map is untouched.
//         assertEquals("foo", source.findRootValue("root.foo"));
//     }

    /**
     * The {@code map} method should preserve the key set size and the structure
     * (including wildcard entries) of the original map.
     */
//     @Test
//     void mapPreservesKeyStructure() {
//         // Use a simple conversion that upper‑cases the original value.
//         BiFunction<Void, String, String> conversion = (v, s) -> s.toUpperCase(Locale.ROOT);
//         // Add a wildcard entry to the source map.
//         source.findOrAdd("root", "wild", "*").putRootValue("wildcard");
//         KeyMap<String> mapped = source.map(null, conversion);
//         // The key set must be identical (order is not guaranteed, we compare as Sets).
//         Set<String> originalKeys = source.keySet();
//         Set<String> mappedKeys = mapped.keySet();
//         assertEquals(originalKeys, mappedKeys, "Key sets must be identical after mapping");
//         // Verify that values are upper‑cased.
//         assertEquals("FOO", mapped.findRootValue("root.foo"));
//         assertEquals("WILDCARD", mapped.findRootValue("root.wild.*"));
//     }

    /**
     * Ensure that repeated calls with the same {@code param} and {@code conversion}
     * produce independent {@link KeyMap} instances (no shared mutable state).
     */
//     @Test
//     void mapReturnsIndependentInstances() {
//         BiFunction<String, String, String> conversion = (p, v) -> p + v;
//         KeyMap<String> first = source.map("A", conversion);
//         KeyMap<String> second = source.map("B", conversion);
//         // The two results must not be the same object.
//         assertNotSame(first, second, "Each call to map must return a distinct KeyMap");
//         // Their values must reflect the different parameters.
//         assertEquals("Afoo", first.findRootValue("root.foo"));
//         assertEquals("Bfoo", second.findRootValue("root.foo"));
//     }

    /**
     * Simple mapping of a KeyMap that only has a root value.
     * Verifies that the conversion is applied to the root and that the resulting
     * map contains only that root value (no children).
     */
//     @Test
//     void mapRootOnly() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("value");
//         KeyMap<String> mapped = src.map("prefix", (p, v) -> p + ":" + v);
//         assertEquals("prefix:value", mapped.findRootValue(""));
//         assertTrue(mapped.isEmpty(), "No child entries should be present");
//     }

    /**
     * Mapping of a multi‑level KeyMap. Checks recursive traversal and correct
     * conversion of each node.
     */
//     @Test
//     void mapMultiLevel() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         src.findOrAdd("a").putRootValue("v1");
//         src.findOrAdd("b").putRootValue("v2");
//         KeyMap<String> mapped = src.map(10, (p, v) -> v + p);
//         // root value
//         assertEquals("root10", mapped.findRootValue(""));
//         // children
//         assertEquals("v110", mapped.findRootValue("a"));
//         assertEquals("v210", mapped.findRootValue("b"));
//         // ensure no deeper nesting
//         assertTrue(mapped.findOrAdd("a").isEmpty());
//         assertTrue(mapped.findOrAdd("b").isEmpty());
//     }

    /**
     * Passing a {@code null} conversion must throw {@link NullPointerException}
     * immediately.
     */
//     @Test
//     void mapNullConversionThrowsNPE() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("any");
//         assertThrows(NullPointerException.class, () -> src.map("any", null));
//     }

    /**
     * Param is {@code null}; conversion receives {@code null} as its first argument.
     */
//     @Test
//     void mapNullParamIsPassedThrough() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("x");
//         KeyMap<String> mapped = src.map(null, (p, v) -> (p == null ? "null-" : "notnull-") + v);
//         assertEquals("null-x", mapped.findRootValue(""));
//     }

    /**
     * Mapping an empty source (no root value, no children) must return a new
     * empty {@link KeyMap} instance.
     */
//     @Test
//     void mapEmptySourceReturnsEmptyMap() {
//         KeyMap<String> src = new KeyMap<>();
//         KeyMap<String> mapped = src.map("p", (p, v) -> v);
//         assertNotSame(src, mapped, "Result must be a new instance");
//         assertTrue(mapped.isEmpty(), "Resulting map should be empty");
//         assertNull(mapped.findRootValue(""));
//     }

    /**
     * Two different keys reference the same child instance in the source.
     * The caching branch (IdentityHashMap) must ensure the resulting map re‑uses
     * the same child instance for both keys.
     */
//     @Test
//     void mapCachesSharedChildInstances() {
//         KeyMap<String> src = new KeyMap<>();
//         KeyMap<String> shared = new KeyMap<>();
//         shared.putRootValue("shared");
//         src.put("x", shared);
//         // same instance under two keys
//         src.put("y", shared);
//         KeyMap<String> mapped = src.map("c", (p, v) -> v + p);
//         // Retrieve the children from the mapped result.
//         KeyMap<String> childX = (KeyMap<String>) mapped.get("x");
//         KeyMap<String> childY = (KeyMap<String>) mapped.get("y");
//         assertNotNull(childX);
//         assertNotNull(childY);
//         // They must be the *same* instance (reference equality) due to caching.
//         assertSame(childX, childY, "Children for keys 'x' and 'y' should be the same instance");
//         // Verify the conversion was applied.
//         assertEquals("sharedc", childX.findRootValue(""));
//     }

    /**
     * Source has a null root value but two children with non‑null root values.
     * Conversion must receive {@code null} for the root and proper values for children.
     */
//     @Test
//     void mapSourceRootNullWithChildren() {
//         KeyMap<String> src = new KeyMap<>();
//         src.findOrAdd("c1").putRootValue("c1Value");
//         src.findOrAdd("c2").putRootValue("c2Value");
//         KeyMap<String> mapped = src.map("p", (p, v) -> (v == null ? "nullRoot" : v) + ":" + p);
//         // root is null in source → conversion receives null
//         assertEquals("nullRoot:p", mapped.findRootValue(""));
//         // children
//         assertEquals("c1Value:p", mapped.findRootValue("c1"));
//         assertEquals("c2Value:p", mapped.findRootValue("c2"));
//     }

    /**
     * Source without a root value but with two child entries.
     */
//     @Test
//     void mapSourceWithoutRootValue() {
//         KeyMap<String> src = new KeyMap<>();
//         src.findOrAdd("a").putRootValue("aVal");
//         src.findOrAdd("b").putRootValue("bVal");
//         KeyMap<String> mapped = src.map("X", (p, v) -> v + "-" + p);
//         // No root value should be present.
//         assertNull(mapped.findRootValue(""));
//         // Children values transformed.
//         assertEquals("aVal-X", mapped.findRootValue("a"));
//         assertEquals("bVal-X", mapped.findRootValue("b"));
//     }

    /**
     * Conversion that always throws an exception must propagate that exception.
     */
//     @Test
//     void mapConversionThrowsException() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("any");
//         BiFunction<Integer, String, String> badConversion = (p, v) -> {
//             throw new IllegalArgumentException("boom");
//         };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> src.map(5, badConversion));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * Using a mutable {@link StringBuilder} as the param. The same instance is
     * passed to every conversion call, leading to cumulative modifications.
     */
//     @Test
//     void mapWithMutableParamObject() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("rootValue");
//         src.findOrAdd("c").putRootValue("cChild");
//         StringBuilder param = new StringBuilder("base");
//         BiFunction<StringBuilder, String, String> conversion = (p, v) -> {
//             p.append("-").append(v);
//             return p.toString();
//         };
//         KeyMap<String> mapped = src.map(param, conversion);
//         // After processing root and child, the builder contains both values.
//         assertEquals("base-rootValue", mapped.findRootValue(""));
//         assertEquals("base-rootValue-cChild", mapped.findRootValue("c"));
//     }

    /**
     * Deep nesting recursion (four levels). Verifies that the conversion is
     * applied at each depth.
     */
//     @Test
//     void mapDeepNestingRecursion() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         src.findOrAdd("lvl1").putRootValue("lvl1");
//         src.findOrAdd("lvl1", "lvl2").putRootValue("lvl2");
//         src.findOrAdd("lvl1", "lvl2", "lvl3").putRootValue("lvl3");
//         KeyMap<String> mapped = src.map("deep", (p, v) -> v + ":" + p);
//         assertEquals("root:deep", mapped.findRootValue(""));
//         assertEquals("lvl1:deep", mapped.findRootValue("lvl1"));
//         assertEquals("lvl2:deep", mapped.findRootValue("lvl1.lvl2"));
//         assertEquals("lvl3:deep", mapped.findRootValue("lvl1.lvl2.lvl3"));
//     }

    /**
     * A child entry with a {@code null} key. HashMap permits a single {@code null}
     * key; the map method must handle it without throwing.
     */
//     @Test
//     void mapHandlesNullKey() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         // Explicitly create a child KeyMap and set its root value.
//         KeyMap<String> nullChild = new KeyMap<>();
//         nullChild.putRootValue("nullChild");
//         src.put(null, nullChild);
//         KeyMap<String> mapped = src.map("z", (p, v) -> v + p);
//         assertEquals("rootz", mapped.findRootValue(""));
//         // Access via get(null) because keySet() contains null.
//         KeyMap<String> mappedNullChild = (KeyMap<String>) mapped.get(null);
//         assertNotNull(mappedNullChild);
//         assertEquals("nullChildz", mappedNullChild.findRootValue(""));
//     }

    /**
     * A child entry whose key is the empty string.
     */
//     @Test
//     void mapHandlesEmptyStringKey() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         // Create a child map for the empty‑string key.
//         KeyMap<String> emptyChild = new KeyMap<>();
//         emptyChild.putRootValue("emptyChild");
//         src.put("", emptyChild);
//         KeyMap<String> mapped = src.map("empty", (p, v) -> v + "-" + p);
//         assertEquals("rootempty", mapped.findRootValue(""));
//         KeyMap<String> mappedEmptyChild = (KeyMap<String>) mapped.get("");
//         assertNotNull(mappedEmptyChild);
//         assertEquals("emptyChild-empty", mappedEmptyChild.findRootValue(""));
//     }

    /**
     * Source contains a child entry whose value is {@code null}.
     * Traversal should encounter the {@code null} and throw a {@link NullPointerException}.
     */
//     @Test
//     void mapNullChildEntryThrowsNPE() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         // explicit null child
//         src.put("c", null);
//         assertThrows(NullPointerException.class, () -> src.map("any", (p, v) -> v));
//     }

    /**
     * Very deep linear nesting that is expected to cause a {@link StackOverflowError}.
     * The test is disabled by default because it may be environment‑dependent.
     */
//     @Test
//     @Disabled("StackOverflowError is JVM‑dependent; enable only when intentionally testing limits")
//     void mapDeepRecursionStackOverflow() {
//         KeyMap<String> src = new KeyMap<>();
//         KeyMap<String> current = src;
//         // Build a chain of 20 000 levels.
//         for (int i = 0; i < 20_000; i++) {
//             KeyMap<String> next = new KeyMap<>();
//             current.put("k" + i, next);
//             current = next;
//         }
//         current.putRootValue("leaf");
//         assertThrows(StackOverflowError.class, () -> src.map("deep", (p, v) -> v));
//     }

    /**
     * Cyclic reference (a child points back to its parent) that leads to infinite
     * recursion and eventually a {@link StackOverflowError}. Disabled by default.
     */
//     @Test
//     @Disabled("Creates a cycle; enable only when explicitly testing cycle handling")
//     void mapCyclicReferenceStackOverflow() {
//         KeyMap<String> src = new KeyMap<>();
//         src.putRootValue("root");
//         // creates a cycle
//         src.put("self", src);
//         assertThrows(StackOverflowError.class, () -> src.map("cycle", (p, v) -> v));
//     }

    /**
     * Walks the hierarchy creating intermediate nodes as necessary.
     *
     * @param parts the path components (e.g. {@code "root", "foo"} for {@code root.foo})
     * @return the leaf {@link KeyMap} for the supplied path
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... parts) {
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             cur = cur.children.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return cur;
//     }
}
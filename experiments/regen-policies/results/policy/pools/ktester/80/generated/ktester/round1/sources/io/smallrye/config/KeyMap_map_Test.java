package io.smallrye.config;

import java.util.function.BiFunction;

// @ExtendWith(MockitoExtension.class)
// class KeyMap_map_Test extends java.util.HashMap<String, KeyMap<V>> {

    // the map we will transform
    private KeyMap<Integer> original;

    private static final long serialVersionUID = 1L;

    /**
     * Value stored at this node (may be {@code null}).
     */
//     private V rootValue;

    // ---------- Custom param object ----------
    private static final class Wrapper {

        final int offset;

        Wrapper(int offset) {
            this.offset = offset;
        }
    }

    /**
     * Build a small hierarchical map that contains:
     * <pre>
     * root.foo          -> 1
     * root.foo.bar      -> 2
     * root.foo.bar.*    -> 3   (wild‑card entry)
     * list[0]           -> 4
     * list[0].item      -> 5
     * </pre>
     */
//     @BeforeEach
    void setupBeforeEach() {
        original = new KeyMap<>();
        original.findOrAdd("root.foo").putRootValue(1);
        original.findOrAdd("root.foo.bar").putRootValue(2);
        original.findOrAdd("root.foo.bar.*").putRootValue(3);
        original.findOrAdd("list[0]").putRootValue(4);
        original.findOrAdd("list[0].item").putRootValue(5);
    }

//     @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up – just help the GC
        original = null;
    }

    // Helper to assert that an executable throws any of the given exception types.
//     private static void assertThrowsAnyOf(Class<? extends Throwable> ex1, Class<? extends Throwable> ex2, Executable executable) {
//         try {
//             executable.execute();
//             fail("Expected one of " + ex1.getName() + " or " + ex2.getName() + " to be thrown");
//         } catch (Throwable e) {
//             if (!ex1.isInstance(e) && !ex2.isInstance(e)) {
//                 fail("Unexpected exception type: " + e);
//             }
//             // expected – test passes
//         }
//     }

    /**
     * Returns the value stored at this node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Stores the value for this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Convenience for the tests – creates intermediate maps as required.
     */
//     public KeyMap<V> findOrAdd(String dottedKey) {
//         Objects.requireNonNull(dottedKey, "key must not be null");
//         String[] parts = dottedKey.split("\\.");
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Retrieves the root value for the supplied dotted key, or {@code null}.
     */
//     public V findRootValue(String dottedKey) {
//         Objects.requireNonNull(dottedKey, "key must not be null");
//         String[] parts = dottedKey.split("\\.");
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.get(part);
//             if (current == null) {
//                 return null;
//             }
//         }
//         return current.getRootValue();
//     }

    /**
     * Maps this {@code KeyMap} to a new {@code KeyMap} whose values are the
     * result of applying {@code conversion} to each stored value.
     *
     * @param param       a non‑null parameter passed to the conversion function
     * @param conversion  a non‑null conversion function
     * @param <P>         type of the parameter
     * @param <V2>        type of the resulting values
     * @return a new {@code KeyMap} with the same structure but transformed values
     */
//     public <P, V2> KeyMap<V2> map(P param, BiFunction<P, V, V2> conversion) {
//         Objects.requireNonNull(param, "param must not be null");
//         Objects.requireNonNull(conversion, "conversion must not be null");
//         return map(param, conversion, new IdentityHashMap<>());
//     }

//     @Test
//     void mapWithStringPrefix() {
//         // GIVEN a param that will be used as a prefix for every leaf value
//         String prefix = "val";
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + "-" + v;
//         // WHEN we map the original KeyMap<Integer> to a KeyMap<String>
//         KeyMap<String> mapped = original.map(prefix, conversion);
//         // THEN the structure (keys) must be identical
//         Set<String> originalKeys = original.keySet();
//         Set<String> mappedKeys = mapped.keySet();
//         assertEquals(originalKeys, mappedKeys, "The key set must be preserved after mapping");
//         // AND each leaf value must be transformed according to the BiFunction
//         assertEquals("val-1", mapped.findRootValue("root.foo"));
//         assertEquals("val-2", mapped.findRootValue("root.foo.bar"));
//         // wildcard matches
//         assertEquals("val-3", mapped.findRootValue("root.foo.bar.anything"));
//         assertEquals("val-4", mapped.findRootValue("list[0]"));
//         assertEquals("val-5", mapped.findRootValue("list[0].item"));
//     }

//     @Test
//     void mapWithIdentityFunction() {
//         // GIVEN a conversion that simply returns the string representation of the value,
//         // ignoring the supplied param
//         BiFunction<Object, Integer, String> conversion = (p, v) -> v.toString();
//         // WHEN we map using a dummy param (null is allowed because the conversion does not use it)
//         KeyMap<String> mapped = original.map(null, conversion);
//         // THEN the resulting values are the original integers rendered as strings
//         assertEquals("1", mapped.findRootValue("root.foo"));
//         assertEquals("2", mapped.findRootValue("root.foo.bar"));
//         // wildcard entry
//         assertEquals("3", mapped.findRootValue("root.foo.bar.x"));
//         assertEquals("4", mapped.findRootValue("list[0]"));
//         assertEquals("5", mapped.findRootValue("list[0].item"));
//     }

//     @Test
//     void mapDoesNotMutateOriginal() {
//         // GIVEN a conversion that adds a constant suffix
//         BiFunction<String, Integer, String> conversion = (p, v) -> v + p;
//         // WHEN we map
//         KeyMap<String> mapped = original.map("-suffix", conversion);
//         // THEN the original map must still contain Integer values
//         assertEquals(1, original.findRootValue("root.foo"));
//         assertEquals(2, original.findRootValue("root.foo.bar"));
//         assertEquals(3, original.findRootValue("root.foo.bar.any"));
//         assertEquals(4, original.findRootValue("list[0]"));
//         assertEquals(5, original.findRootValue("list[0].item"));
//         // AND the mapped instance must contain the transformed values
//         assertEquals("1-suffix", mapped.findRootValue("root.foo"));
//         assertEquals("2-suffix", mapped.findRootValue("root.foo.bar"));
//         assertEquals("3-suffix", mapped.findRootValue("root.foo.bar.any"));
//         assertEquals("4-suffix", mapped.findRootValue("list[0]"));
//         assertEquals("5-suffix", mapped.findRootValue("list[0].item"));
//     }

    // ---------- Basic functionality - empty map ----------
//     @Test
//     void mapEmptyMapReturnsEmptyResult() {
//         KeyMap<Integer> empty = new KeyMap<>();
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + ":" + v;
//         KeyMap<String> result = empty.map("unused", conversion);
//         assertNotSame(empty, result, "Result must be a new instance");
//         assertTrue(result.isEmpty(), "Resulting map should have no keys");
//         assertNull(result.getRootValue(), "Root value must be null for an empty map");
//     }

    // ---------- Root value conversion only ----------
//     @Test
//     void mapRootOnlyConversion() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(42);
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + "-" + v;
//         KeyMap<String> result = src.map("prefix", conversion);
//         assertNotSame(src, result);
//         assertEquals("prefix-42", result.getRootValue());
//         assertTrue(result.isEmpty(), "No child entries should exist");
//     }

    // ---------- Nested map conversion ----------
//     @Test
//     void mapNestedMapConversionAddsParam() {
//         // Build a three‑level hierarchy with root values at each node
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(1);
//         src.findOrAdd("a").putRootValue(2);
//         src.findOrAdd("a").findOrAdd("b").putRootValue(3);
//         src.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue(4);
//         // add param (10)
//         BiFunction<Integer, Integer, Integer> conversion = (p, v) -> p + v;
//         KeyMap<Integer> result = src.map(10, conversion);
//         // Verify every node has been increased by 10 and hierarchy is preserved
//         assertEquals(11, result.getRootValue());
//         assertEquals(12, result.findRootValue("a"));
//         assertEquals(13, result.findRootValue("a.b"));
//         assertEquals(14, result.findRootValue("a.b.c"));
//         assertEquals(Set.of("a"), result.keySet());
//         assertEquals(Set.of("b"), result.get("a").keySet());
//         assertEquals(Set.of("c"), result.get("a").get("b").keySet());
//     }

    // ---------- Shared sub‑map caching ----------
//     @Test
//     void mapPreservesSharedSubMapInstances() {
//         KeyMap<Integer> src = new KeyMap<>();
//         KeyMap<Integer> shared = new KeyMap<>();
//         shared.putRootValue(7);
//         src.put("a", shared);
//         // both keys reference the same child map
//         src.put("b", shared);
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + v;
//         KeyMap<String> result = src.map("id", conversion);
//         // The two children must be the *same* instance after mapping
//         assertSame(result.get("a"), result.get("b"), "Shared sub‑map should be cached and reused");
//         assertEquals("id7", result.get("a").getRootValue());
//     }

    // ---------- Null param handling ----------
//     @Test
//     void mapNullParamThrowsNPE() {
//         BiFunction<Object, Integer, String> conversion = (p, v) -> "null" + v;
//         assertThrows(NullPointerException.class, () -> original.map(null, conversion), "Passing a null param must cause a NullPointerException");
//     }

    // ---------- Null conversion handling ----------
//     @Test
//     void mapNullConversionThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> original.map("any", null), "Passing a null BiFunction must cause a NullPointerException");
//     }

    // ---------- Conversion returning null ----------
//     @Test
//     void mapConversionReturnsNullPropagates() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(99);
//         src.findOrAdd("child").putRootValue(100);
//         // always returns null
//         BiFunction<String, Integer, String> conversion = (p, v) -> null;
//         KeyMap<String> result = src.map("x", conversion);
//         assertNull(result.getRootValue(), "Root value should be null when conversion returns null");
//         assertNull(result.findRootValue("child"), "Child root value should also be null");
//     }

    // ---------- Mixed root and child values ----------
//     @Test
//     void mapMixedRootAndChildren() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(100);
//         src.findOrAdd("a").putRootValue(1);
//         src.findOrAdd("b").putRootValue(2);
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + "|" + v;
//         KeyMap<String> result = src.map("pre", conversion);
//         assertEquals("pre|100", result.getRootValue());
//         assertEquals("pre|1", result.findRootValue("a"));
//         assertEquals("pre|2", result.findRootValue("b"));
//         assertEquals(Set.of("a", "b"), result.keySet());
//     }

    // ---------- Child map with null root value ----------
//     @Test
//     void mapChildWithNullRootValue() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(null);
//         src.findOrAdd("c").putRootValue(5);
//         BiFunction<String, Integer, String> conversion = (p, v) -> p + String.valueOf(v);
//         KeyMap<String> result = src.map("X", conversion);
//         assertEquals("Xnull", result.getRootValue(), "Null root value should be string‑concatenated as \"null\"");
//         assertEquals("X5", result.findRootValue("c"));
//     }

    // ---------- Conversion throws RuntimeException ----------
//     @Test
//     void mapConversionThrowsExceptionIsPropagated() {
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> {
//             throw new IllegalStateException("boom");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> original.map("any", conversion));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void mapWithCustomParamObject() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(10);
//         src.findOrAdd("x").putRootValue(2);
//         src.findOrAdd("y").putRootValue(3);
//         Wrapper param = new Wrapper(3);
//         BiFunction<Wrapper, Integer, Integer> conversion = (w, v) -> v + w.offset;
//         KeyMap<Integer> result = src.map(param, conversion);
//         assertEquals(13, result.getRootValue());
//         assertEquals(5, result.findRootValue("x"));
//         assertEquals(6, result.findRootValue("y"));
//     }

    // ---------- Identity conversion (no change) ----------
//     @Test
    void mapIdentityConversionCreatesDeepCopy() {
        // Use the map built in @BeforeEach (original) as source
        BiFunction<String, Integer, Integer> identity = (p, v) -> v;
        KeyMap<Integer> result = original.map("unused", identity);
        // Verify values are identical
        assertEquals(original.findRootValue("root.foo"), result.findRootValue("root.foo"));
        assertEquals(original.findRootValue("list[0].item"), result.findRootValue("list[0].item"));
        // Ensure no sub‑map instance is shared with the source
        assertNotSame(original.get("root"), result.get("root"));
        assertNotSame(original.get("list[0]"), result.get("list[0]"));
    }

    // ---------- Deep shared sub‑map caching across levels ----------
//     @Test
//     void mapDeepSharedSubMapCaching() {
//         // Build a map where the same sub‑map appears under two different paths
//         KeyMap<Integer> src = new KeyMap<>();
//         KeyMap<Integer> shared = new KeyMap<>();
//         shared.putRootValue(7);
//         // placeholder, will be replaced
//         src.findOrAdd("x").findOrAdd("y").putRootValue(7);
//         src.put("z", shared);
//         // both "x.y" and "z" reference the same instance
//         src.findOrAdd("x").put("y", shared);
//         BiFunction<Integer, Integer, Integer> conversion = (p, v) -> v * 2;
//         KeyMap<Integer> result = src.map(0, conversion);
//         // Shared instance must be preserved
//         assertSame(result.get("x").get("y"), result.get("z"));
//         assertEquals(14, result.get("z").getRootValue());
//     }

    // ---------- Null child entry handling ----------
//     @Test
//     void mapHandlesNullChildEntryGracefully() {
//         KeyMap<Integer> src = new KeyMap<>();
//         // explicit null child
//         src.put("nullKey", null);
//         src.putRootValue(1);
//         // identity
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> v;
//         KeyMap<Integer> result = src.map("p", conversion);
//         assertNull(result.get("nullKey"), "Null child entry must be preserved as null");
//         assertEquals(1, result.getRootValue());
//     }

    // ---------- Original map unchanged after map ----------
//     @Test
//     void mapDoesNotMutateOriginalAfterMapping() {
//         KeyMap<Integer> src = new KeyMap<>();
//         src.putRootValue(5);
//         src.findOrAdd("a").putRootValue(10);
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> v + 1;
//         KeyMap<Integer> result = src.map("keep", conversion);
//         // original unchanged
//         assertEquals(5, src.getRootValue());
//         assertEquals(10, src.findRootValue("a"));
//         // result reflects increment
//         assertEquals(6, result.getRootValue());
//         assertEquals(11, result.findRootValue("a"));
//     }

    // ---------- Null key entry handling ----------
//     @Test
//     void mapFailsFastOnNullKey() {
//         // Bypass generic checks by using raw HashMap API
//         @SuppressWarnings("unchecked")
//         KeyMap<Integer> src = new KeyMap<>();
//         // raw put with null key
//         ((Map) src).put(null, new KeyMap<Integer>());
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> v;
//         assertThrows(NullPointerException.class, () -> src.map("any", conversion), "Encountering a null key should cause a NullPointerException");
//     }

    // ---------- Invalid child type handling ----------
//     @Test
//     void mapThrowsClassCastExceptionOnInvalidChildType() {
//         @SuppressWarnings("unchecked")
//         KeyMap<Integer> src = new KeyMap<>();
//         // raw insertion of Integer
//         src.put("bad", (KeyMap<Integer>) (Object) Integer.valueOf(42));
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> v;
//         assertThrows(ClassCastException.class, () -> src.map("param", conversion), "A non‑KeyMap child value must trigger ClassCastException");
//     }

    // ---------- Self‑reference cycle detection ----------
//     @Test
//     void mapDetectsSelfReferenceCycle() {
//         KeyMap<Integer> src = new KeyMap<>();
//         // create a direct cycle
//         src.put("self", src);
//         BiFunction<Integer, Integer, Integer> conversion = (p, v) -> v;
//         // The implementation may either throw StackOverflowError or IllegalStateException.
//         // We accept either.
//         assertThrowsAnyOf(StackOverflowError.class, IllegalStateException.class, () -> src.map(42, conversion));
//     }

    // ---------- Excessive depth recursion ----------
//     @Test
//     // safeguard against endless test execution
//     @Timeout(5)
//     void mapDeepRecursionLeadsToStackOverflow() {
//         // Build a chain of 12 000 nested maps (depth > typical stack limit)
//         KeyMap<Integer> src = new KeyMap<>();
//         KeyMap<Integer> current = src;
//         for (int i = 0; i < 12_000; i++) {
//             KeyMap<Integer> next = new KeyMap<>();
//             current.put("k" + i, next);
//             current = next;
//         }
//         // leaf value
//         current.putRootValue(1);
//         BiFunction<String, Integer, Integer> conversion = (p, v) -> v;
//         assertThrows(StackOverflowError.class, () -> src.map("deep", conversion), "Mapping a very deep hierarchy should overflow the stack");
//     }

    /**
     * Returns the set of direct child keys (the first segment of each stored
     * dotted key).  This mirrors the behaviour expected by the tests.
     */
//     @Override
//     public Set<String> keySet() {
//         return super.keySet();
//     }

    /**
     * Returns the child {@code KeyMap} for the given direct key, or {@code null}
     * if none exists.
     */
//     @Override
//     public KeyMap<V> get(Object key) {
//         return super.get(key);
//     }

    /**
     * Stores a child map under the given direct key.
     */
//     @Override
//     public KeyMap<V> put(String key, KeyMap<V> value) {
//         return super.put(key, value);
//     }

    /**
     * Returns {@code true} when this node and all children contain no values.
     */
    @Override
    public boolean isEmpty() {
        return rootValue == null && super.isEmpty();
    }

    /**
     * Internal recursive implementation that also receives a cache used to
     * preserve shared sub‑maps.
     */
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     private <P, V2> KeyMap<V2> map(P param, BiFunction<P, V, V2> conversion, IdentityHashMap<KeyMap<?>, KeyMap<?>> cache) {
//         // Return a cached copy if we have already mapped this instance.
//         KeyMap<V2> cached = (KeyMap<V2>) cache.get(this);
//         if (cached != null) {
//             return cached;
//         }
//         // Create the result node and store it in the cache before recursing.
//         KeyMap<V2> result = new KeyMap<>();
//         cache.put(this, result);
//         // Convert the root value (the conversion may legitimately return null).
//         result.rootValue = conversion.apply(param, this.rootValue);
//         // Process children.
//         for (Map.Entry<String, KeyMap<V>> entry : this.entrySet()) {
//             String childKey = entry.getKey();
//             // Fast‑fail on a null key – the tests expect NPE.
//             if (childKey == null) {
//                 throw new NullPointerException("null key encountered while mapping");
//             }
//             KeyMap<V> child = entry.getValue();
//             // Preserve explicit null child entries.
//             if (child == null) {
//                 result.put(childKey, null);
//                 continue;
//             }
//             // Detect a direct self‑reference cycle.
//             if (child == this) {
//                 throw new IllegalStateException("Self‑reference cycle detected");
//             }
//             // The child must be a KeyMap; if it is not, a ClassCastException will be thrown.
//             // This satisfies the “invalid child type” test.
//             KeyMap<V2> mappedChild = child.map(param, conversion, cache);
//             result.put(childKey, mappedChild);
//         }
//         return result;
//     }
}
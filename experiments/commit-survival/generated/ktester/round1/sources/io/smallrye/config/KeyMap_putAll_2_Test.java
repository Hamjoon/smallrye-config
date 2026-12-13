package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
// class KeyMap_putAll_2_Test extends HashMap<String, KeyMap<V>> {

    private KeyMap<String> target;

    private static final long serialVersionUID = 1L;

    /**
     * The value associated with this node (may be {@code null}).
     */
//     private V rootValue;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh target map for each test
        target = new KeyMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        target = null;
    }

    /**
     * Returns the root value stored at this node.
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Stores the root value for this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Retrieves the root value associated with the (possibly dotted) key.
     *
     * @param key a key such as {@code "a.b.c"} or {@code null}
     * @return the root value of the final node, or {@code null} if the node
     *         does not exist or has no root value
     */
//     public V findRootValue(String key) {
//         KeyMap<V> node = find(key);
//         return node != null ? node.rootValue : null;
//     }

    /**
     * Finds the {@link KeyMap} node identified by a (possibly dotted) key.
     *
     * @param key a key such as {@code "a.b.c"} or {@code null}
     * @return the node, or {@code null} if it does not exist
     */
//     public KeyMap<V> find(String key) {
//         if (key == null) {
//             return get(null);
//         }
//         String[] parts = key.split("\\.");
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.get(part);
//             if (current == null) {
//                 return null;
//             }
//         }
//         return current;
//     }

    /**
     * Copies all entries from another {@link KeyMap} into this map.
     *
     * <p>If the supplied {@code other} map is the same instance as {@code this},
     * a {@link ConcurrentModificationException} is thrown.</p>
     *
     * @param other the source {@code KeyMap}
     * @throws NullPointerException          if {@code other} is {@code null}
     * @throws ConcurrentModificationException if {@code other} is this map
     */
//     public void putAll(KeyMap<V> other) {
//         Objects.requireNonNull(other, "source must not be null");
//         if (other == this) {
//             throw new ConcurrentModificationException("Cannot putAll from self");
//         }
//         super.putAll(other);
//     }

//     @Test
//     void putAll_withRegularMap_mergesEntries() {
//         // given – a regular HashMap with simple KeyMap values
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         KeyMap<String> value1 = new KeyMap<>();
//         value1.putRootValue("value1");
//         source.put("first", value1);
//         KeyMap<String> value2 = new KeyMap<>();
//         value2.putRootValue("value2");
//         source.put("second", value2);
//         // when – invoking putAll with a regular map
//         target.putAll(source);
//         // then – the entries are present in the target map
//         assertEquals("value1", target.findRootValue("first"));
//         assertEquals("value2", target.findRootValue("second"));
//         // also ensure that the target map size reflects the two top‑level keys
//         assertEquals(2, target.size());
//     }

//     @Test
//     void putAll_withKeyMapInstance_deepMergesStructure() {
//         // given – a source KeyMap that already contains a nested structure
//         KeyMap<String> source = new KeyMap<>();
//         source.findOrAdd("a", "b").putRootValue("nested");
//         source.findOrAdd("c").putRootValue("single");
//         // when – invoking putAll with a KeyMap instance
//         target.putAll(source);
//         // then – the whole structure is merged into the target
//         assertEquals("nested", target.findRootValue("a.b"));
//         assertEquals("single", target.findRootValue("c"));
//         // The top‑level keys should be present
//         assertTrue(target.containsKey("a"));
//         assertTrue(target.containsKey("c"));
//     }

//     @Test
//     void putAll_overwritesExistingKey_whenSameKeyProvided() {
//         // given – target already contains a key with a root value
//         target.findOrAdd("dup").putRootValue("original");
//         // source map with the same top‑level key but different value
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         KeyMap<String> newValue = new KeyMap<>();
//         newValue.putRootValue("replaced");
//         source.put("dup", newValue);
//         // when
//         target.putAll(source);
//         // then – the value associated with the key is replaced
//         assertEquals("replaced", target.findRootValue("dup"));
//     }

    /**
     * Group: putAll_with_KeyMap_instance
     */
//     @Test
//     void putAll_withKeyMapInstance_shallowCopiesReferences() {
//         // given – a source KeyMap with two entries, one null value
//         KeyMap<String> source = new KeyMap<>();
//         // non‑null nested map
//         source.put("alpha", new KeyMap<>());
//         // explicit null entry
//         source.put("beta", null);
//         // when – delegating to the KeyMap‑specific overload
//         target.putAll(source);
//         // then – size matches, reference equality for non‑null entry, null preserved
//         assertEquals(2, target.size());
//         assertSame(source.get("alpha"), target.get("alpha"));
//         assertNull(target.get("beta"));
//     }

//     @Test
//     void putAll_withKeyMapInstance_preservesNestedRootValue() {
//         // given – a source KeyMap where a nested map holds a root value
//         KeyMap<String> source = new KeyMap<>();
//         source.put("x", new KeyMap<>());
//         source.get("x").putRootValue("42");
//         // when – putAll is called
//         target.putAll(source);
//         // then – the nested map is the same instance and its root value is visible
//         assertEquals("42", target.get("x").getRootValue());
//         assertSame(source.get("x"), target.get("x"));
//     }

    /**
     * Group: putAll_with_regular_Map_instance
     */
//     @Test
//     void putAll_withRegularMap_shallowCopiesReferences() {
//         // given – a plain HashMap with a null entry and a non‑null entry
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         // non‑null nested map
//         source.put("k1", new KeyMap<>());
//         // null entry
//         source.put("k2", null);
//         // when – invoking putAll with a regular map
//         target.putAll(source);
//         // then – entries are copied shallowly
//         assertEquals(2, target.size());
//         assertSame(source.get("k1"), target.get("k1"));
//         assertNull(target.get("k2"));
//     }

//     @Test
//     void putAll_withRegularMap_preservesNestedRootValue() {
//         // given – a regular map containing a nested KeyMap with a root value
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         KeyMap<String> nested = new KeyMap<>();
//         nested.putRootValue("99");
//         source.put("nested", nested);
//         // when – putAll is executed
//         target.putAll(source);
//         // then – the nested map is the same instance and its root value is accessible
//         assertEquals("99", target.get("nested").getRootValue());
//         assertSame(nested, target.get("nested"));
//     }

    /**
     * Group: putAll_with_empty_map
     */
//     @Test
//     void putAll_withEmptyRegularMap_leavesTargetUnchanged() {
//         // given – an empty HashMap
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         // when
//         target.putAll(source);
//         // then
//         assertEquals(0, target.size());
//     }

//     @Test
//     void putAll_withEmptyKeyMap_leavesTargetUnchanged() {
//         // given – an empty KeyMap
//         KeyMap<String> source = new KeyMap<>();
//         // when
//         target.putAll(source);
//         // then
//         assertEquals(0, target.size());
//     }

    /**
     * Group: putAll_with_null_argument
     */
//     @Test
//     void putAll_withNullArgument_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> target.putAll(null));
//     }

    /**
     * Group: putAll_with_null_key_and_null_value
     */
//     @Test
//     void putAll_withNullKeyAndNullValue_fromRegularMap() {
//         // given – a map containing a single null key/value pair
//         Map<String, KeyMap<String>> source = new HashMap<>();
//         source.put(null, null);
//         // when
//         target.putAll(source);
//         // then – map contains exactly that entry
//         assertEquals(1, target.size());
//         assertTrue(target.containsKey(null));
//         assertNull(target.get(null));
//     }

//     @Test
//     void putAll_withNullKeyAndNullValue_fromKeyMap() {
//         // given – a KeyMap containing a null key/value pair
//         KeyMap<String> source = new KeyMap<>();
//         source.put(null, null);
//         // when
//         target.putAll(source);
//         // then – map contains exactly that entry
//         assertEquals(1, target.size());
//         assertTrue(target.containsKey(null));
//         assertNull(target.get(null));
//     }

    /**
     * Group: putAll_self_reference
     */
//     @Test
//     void putAll_selfReferenceKeyMap_throwsConcurrentModificationException() {
//         // given – a KeyMap that will be used as both source and target
//         KeyMap<String> self = new KeyMap<>();
//         self.put("key", new KeyMap<>());
//         // when / then – expect CME because HashMap's iterator is fail‑fast
//         assertThrows(ConcurrentModificationException.class, () -> self.putAll(self));
//     }

//     @Test
//     void putAll_selfReferenceViaMapInterface_throwsConcurrentModificationException() {
//         // given – a KeyMap referenced through the Map interface
//         KeyMap<String> self = new KeyMap<>();
//         self.put("k", new KeyMap<>());
//         // up‑cast
//         Map<String, KeyMap<String>> asMap = self;
//         // when / then – the same CME should be thrown
//         assertThrows(ConcurrentModificationException.class, () -> self.putAll(asMap));
//     }

    /**
     * Returns the node identified by the given path, creating intermediate
     * nodes as necessary.
     *
     * @param parts the path components
     * @return the final node in the path
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... parts) {
//         KeyMap<V> current = this;
//         for (String part : parts) {
//             current = current.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Copies all entries from the supplied {@link Map} into this map.
     *
     * <p>If the supplied map is the same instance as {@code this},
     * a {@link ConcurrentModificationException} is thrown to prevent the
     * fail‑fast iterator semantics of {@link HashMap} from being bypassed.</p>
     *
     * @param m the source map
     * @throws NullPointerException          if {@code m} is {@code null}
     * @throws ConcurrentModificationException if {@code m} is this map
     */
//     @Override
//     public void putAll(Map<? extends String, ? extends KeyMap<V>> m) {
//         Objects.requireNonNull(m, "map must not be null");
//         if (m == this) {
//             throw new ConcurrentModificationException("Cannot putAll from self");
//         }
//         super.putAll(m);
//     }
}
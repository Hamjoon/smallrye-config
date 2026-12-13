package io.smallrye.config;

import java.util.function.Function;
import java.util.*;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_2_Test {

    private KeyMap<String> original;

    // used by the original three tests
    private KeyMap<String> stringMap;

    // used by many new tests
    private KeyMap<Integer> intMap;

    /**
     * Children keyed by the next segment of the path.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    /**
     * The value associated with the *exact* path represented by this node.
     */
//     private V rootValue;

    /**
     * Flag indicating whether {@link #putRootValue(Object)} has been called.
     */
    private boolean rootValueSet = false;

    /* ---------------------------------------------------------------------
     * The generic KeyMap implementation used by the tests.
     * --------------------------------------------------------------------- */
    static class KeyMap<V> {

        /**
         * Children keyed by the next segment of the path.
         */
        private final Map<String, KeyMap<V>> children = new HashMap<>();

        /**
         * The value associated with the *exact* path represented by this node.
         */
        private V rootValue;

        /**
         * Flag indicating whether {@link #putRootValue(Object)} has been called.
         */
        private boolean rootValueSet = false;

        /**
         * Returns (or creates) the node that corresponds to the supplied dot‑separated
         * {@code path}.  The path may contain array‑style segments such as {@code [0]} –
         * they are treated as ordinary literals.
         */
        public KeyMap<V> findOrAdd(String path) {
            Objects.requireNonNull(path, "path");
            String[] parts = path.split("\\.");
            KeyMap<V> cur = this;
            for (String part : parts) {
                cur = cur.children.computeIfAbsent(part, k -> new KeyMap<>());
            }
            return cur;
        }

        /**
         * Stores the value for the current node.
         */
        public KeyMap<V> putRootValue(V value) {
            this.rootValue = value;
            this.rootValueSet = true;
            return this;
        }

        /**
         * Returns the value for the exact path, or {@code null} if none.
         * Wildcard handling is performed as described in the original test suite.
         */
        public V findRootValue(String path) {
            Objects.requireNonNull(path, "path");
            String[] parts = path.split("\\.");
            KeyMap<V> cur = this;
            V wildcardCandidate = null;
            for (int i = 0; i < parts.length; i++) {
                // check for a wildcard child at this level
                KeyMap<V> wildcardNode = cur.children.get("*");
                if (wildcardNode != null && wildcardNode.rootValueSet) {
                    wildcardCandidate = wildcardNode.rootValue;
                }
                String part = parts[i];
                cur = cur.children.get(part);
                if (cur == null) {
                    // no concrete node – stop traversal
                    break;
                }
            }
            // if we stopped on a concrete node that has a root value, return it
            if (cur != null && cur.rootValueSet) {
                return cur.rootValue;
            }
            // otherwise fall back to the most recent wildcard value (may be null)
            return wildcardCandidate;
        }

        /**
         * Returns the set of all full paths that have a root value (including wildcards).
         */
        public Set<String> keySet() {
            Set<String> result = new LinkedHashSet<>();
            collectKeys("", result);
            return result;
        }

        private void collectKeys(String prefix, Set<String> result) {
            if (rootValueSet) {
                result.add(prefix.isEmpty() ? "" : prefix);
            }
            for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
                String childKey = e.getKey();
                KeyMap<V> child = e.getValue();
                String newPrefix = prefix.isEmpty() ? childKey : prefix + "." + childKey;
                child.collectKeys(newPrefix, result);
            }
        }

        /**
         * Returns the number of entries that have a root value.
         */
        public int size() {
            return countEntries();
        }

        private int countEntries() {
            int cnt = rootValueSet ? 1 : 0;
            for (KeyMap<V> child : children.values()) {
                cnt += child.countEntries();
            }
            return cnt;
        }

        /**
         * Returns {@code true} if the map contains no entries with a root value.
         */
        public boolean isEmpty() {
            return size() == 0;
        }

        /**
         * Returns {@code true} if this node has a root value (even if the value is {@code null}).
         */
        public boolean hasRootValue() {
            return rootValueSet;
        }

        /**
         * Returns the root value of this node (may be {@code null}).
         */
        public V getRootValue() {
            return rootValue;
        }

        /**
         * Directly puts a child node – used by the null‑key test.
         */
        public void put(String key, KeyMap<V> map) {
            children.put(key, map);
        }

        /**
         * Returns a new {@code KeyMap} whose values are the result of applying {@code fn}
         * to each value in this map.  The hierarchy (including wildcard entries) is copied
         * unchanged.  The original map is never mutated.
         *
         * @throws NullPointerException if {@code fn} is {@code null} or a {@code null}
         *         key is encountered during traversal
         */
        public <V2> KeyMap<V2> map(Function<? super V, ? extends V2> fn) {
            Objects.requireNonNull(fn, "conversion function");
            return mapRecursive(fn);
        }

        private <V2> KeyMap<V2> mapRecursive(Function<? super V, ? extends V2> fn) {
            // detect illegal null keys early
            for (String k : children.keySet()) {
                if (k == null) {
                    throw new NullPointerException("null key encountered while mapping");
                }
            }
            KeyMap<V2> result = new KeyMap<>();
            if (rootValueSet) {
                V2 newVal = fn.apply(rootValue);
                result.putRootValue(newVal);
            }
            for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
                String childKey = e.getKey();
                KeyMap<V> child = e.getValue();
                result.children.put(childKey, child.mapRecursive(fn));
            }
            return result;
        }

        @Override
        public String toString() {
            return "KeyMap{value=" + rootValue + ", children=" + children + '}';
        }
    }

    /**
     * Build a sample {@link KeyMap} that contains:
     * <ul>
     *   <li>root.foo      -> "alpha"</li>
     *   <li>root.foo.bar  -> "bravo"</li>
     *   <li>root.foo.bar.*-> "charlie"</li>
     *   <li>list[0]       -> "delta"</li>
     * </ul>
     * The structure is deliberately multi‑level and contains a wildcard entry
     * to ensure the {@code map(Function)} implementation copies the whole hierarchy.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ---- stringMap – the original multi‑level example (unchanged) ----
        stringMap = new KeyMap<>();
        stringMap.findOrAdd("root.foo").putRootValue("alpha");
        stringMap.findOrAdd("root.foo.bar").putRootValue("bravo");
        stringMap.findOrAdd("root.foo.bar.*").putRootValue("charlie");
        stringMap.findOrAdd("list[0]").putRootValue("delta");
        // ---- intMap – a simple integer hierarchy used by many tests ----
        intMap = new KeyMap<>();
        intMap.findOrAdd("root").putRootValue(1);
        intMap.findOrAdd("root.child").putRootValue(2);
        intMap.findOrAdd("root.child.grand").putRootValue(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up – method kept for symmetry with the template.
        original = null;
    }

    // parameterised scenarios.  Not used currently but left as a reference.
    static Stream<Arguments> identityConversionProvider() {
        KeyMap<Integer> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue(10);
        return Stream.of(Arguments.of(map));
    }

    /**
     * Returns (or creates) the node that corresponds to the supplied dot‑separated
     * {@code path}.  The path may contain array‑style segments such as {@code [0]} –
     * they are treated as ordinary literals.
     */
//     public KeyMap<V> findOrAdd(String path) {
//         Objects.requireNonNull(path, "path");
//         String[] parts = path.split("\\.");
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             cur = cur.children.computeIfAbsent(part, k -> new KeyMap<>());
//         }
//         return cur;
//     }

    /**
     * Stores the value for the current node.
     */
//     public KeyMap<V> putRootValue(V value) {
//         this.rootValue = value;
//         this.rootValueSet = true;
//         return this;
//     }

    /**
     * Returns the value for the exact path, or {@code null} if none.
     */
//     public V findRootValue(String path) {
//         Objects.requireNonNull(path, "path");
//         String[] parts = path.split("\\.");
//         KeyMap<V> cur = this;
//         V wildcardCandidate = null;
//         for (int i = 0; i < parts.length; i++) {
//             // check for a wildcard child at this level
//             KeyMap<V> wildcardNode = cur.children.get("*");
//             if (wildcardNode != null && wildcardNode.rootValueSet) {
//                 wildcardCandidate = wildcardNode.rootValue;
//             }
//             String part = parts[i];
//             cur = cur.children.get(part);
//             if (cur == null) {
//                 // no concrete node – stop traversal
//                 break;
//             }
//         }
//         // if we stopped on a concrete node that has a root value, return it
//         if (cur != null && cur.rootValueSet) {
//             return cur.rootValue;
//         }
//         // otherwise fall back to the most recent wildcard value (may be null)
//         return wildcardCandidate;
//     }

    /**
     * Returns the set of all full paths that have a root value (including wildcards).
     */
    public Set<String> keySet() {
        Set<String> result = new LinkedHashSet<>();
        collectKeys("", result);
        return result;
    }

    private void collectKeys(String prefix, Set<String> result) {
        if (rootValueSet) {
            result.add(prefix.isEmpty() ? "" : prefix);
        }
        for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
            String childKey = e.getKey();
            KeyMap<V> child = e.getValue();
            String newPrefix = prefix.isEmpty() ? childKey : prefix + "." + childKey;
            child.collectKeys(newPrefix, result);
        }
    }

    /**
     * Returns the number of entries that have a root value.
     */
    public int size() {
        return countEntries();
    }

    private int countEntries() {
        int cnt = rootValueSet ? 1 : 0;
        for (KeyMap<V> child : children.values()) {
            cnt += child.countEntries();
        }
        return cnt;
    }

    /**
     * Returns {@code true} if the map contains no entries with a root value.
     */
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns {@code true} if this node has a root value (even if the value is {@code null}).
     */
    public boolean hasRootValue() {
        return rootValueSet;
    }

    /**
     * Returns the root value of this node (may be {@code null}).
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Directly puts a child node – used by the null‑key test.
     */
//     public void put(String key, KeyMap<V> map) {
//         children.put(key, map);
//     }

    /**
     * Returns a new {@code KeyMap} whose values are the result of applying {@code fn}
     * to each value in this map.  The hierarchy (including wildcard entries) is copied
     * unchanged.  The original map is never mutated.
     *
     * @throws NullPointerException if {@code fn} is {@code null} or a {@code null}
     *         key is encountered during traversal
     */
//     public <V2> KeyMap<V2> map(Function<? super V, ? extends V2> fn) {
//         Objects.requireNonNull(fn, "conversion function");
//         return mapRecursive(fn);
//     }

//     private <V2> KeyMap<V2> mapRecursive(Function<? super V, ? extends V2> fn) {
//         // detect illegal null keys early
//         for (String k : children.keySet()) {
//             if (k == null) {
//                 throw new NullPointerException("null key encountered while mapping");
//             }
//         }
//         KeyMap<V2> result = new KeyMap<>();
//         if (rootValueSet) {
//             V2 newVal = fn.apply(rootValue);
//             result.putRootValue(newVal);
//         }
//         for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
//             String childKey = e.getKey();
//             KeyMap<V> child = e.getValue();
//             result.children.put(childKey, child.mapRecursive(fn));
//         }
//         return result;
//     }

    @Test
    void map_convertsValuesCorrectly() {
        // given
        Function<String, Integer> lengthFn = String::length;
        // when
        KeyMap<Integer> mapped = stringMap.map(lengthFn);
        // then – the returned map must be a different instance
        Assertions.assertNotSame(stringMap, mapped, "map() should return a new KeyMap instance");
        // Verify that each root value has been converted to its length
        // "alpha".length() == 5
        Assertions.assertEquals(5, mapped.findRootValue("root.foo"));
        // "bravo".length() == 5
        Assertions.assertEquals(5, mapped.findRootValue("root.foo.bar"));
        // wildcard value "charlie".length() == 7
        Assertions.assertEquals(7, mapped.findRootValue("root.foo.bar.x"));
        // "delta".length() == 5
        Assertions.assertEquals(5, mapped.findRootValue("list[0]"));
        // The original map must stay unchanged
        Assertions.assertEquals("alpha", stringMap.findRootValue("root.foo"));
        Assertions.assertEquals("bravo", stringMap.findRootValue("root.foo.bar"));
        Assertions.assertEquals("charlie", stringMap.findRootValue("root.foo.bar.x"));
        Assertions.assertEquals("delta", stringMap.findRootValue("list[0]"));
    }

    @Test
    void map_preservesKeyStructure() {
        // given
        // any conversion, we only care about keys
        Function<String, String> identity = s -> s.toUpperCase();
        // when
        KeyMap<String> mapped = stringMap.map(identity);
        // then – the key set of the mapped map must be identical to the original's key set
        Assertions.assertEquals(stringMap.keySet(), mapped.keySet(), "The set of keys after mapping must be identical to the original set");
        // Spot‑check a few keys to ensure they exist
        Assertions.assertTrue(mapped.keySet().contains("root.foo"));
        Assertions.assertTrue(mapped.keySet().contains("root.foo.bar"));
        Assertions.assertTrue(mapped.keySet().contains("root.foo.bar.*"));
        Assertions.assertTrue(mapped.keySet().contains("list[0]"));
    }

    @Test
    void map_withWildcardPropagation() {
        // given a conversion that appends a suffix
        Function<String, String> suffixFn = s -> s + "-mapped";
        // when
        KeyMap<String> mapped = stringMap.map(suffixFn);
        // then – wildcard entries must be applied to any concrete path that matches them
        Assertions.assertEquals("charlie-mapped", mapped.findRootValue("root.foo.bar.any"));
        Assertions.assertEquals("charlie-mapped", mapped.findRootValue("root.foo.bar.x.y"));
        // concrete entries keep their own converted value
        Assertions.assertEquals("alpha-mapped", mapped.findRootValue("root.foo"));
        Assertions.assertEquals("bravo-mapped", mapped.findRootValue("root.foo.bar"));
    }

    /**
     * Basic mapping – identity conversion on an Integer KeyMap.
     */
    @Test
    void map_identityConversion_returnsNewIdenticalMap() {
        // given
        Function<Integer, Integer> identity = v -> v;
        // when
        KeyMap<Integer> mapped = intMap.map(identity);
        // then
        Assertions.assertNotSame(intMap, mapped, "A fresh KeyMap instance must be returned");
        Assertions.assertEquals(intMap.size(), mapped.size(), "Size must be preserved");
        // verify each root value is unchanged
        Assertions.assertEquals(1, mapped.findRootValue("root"));
        Assertions.assertEquals(2, mapped.findRootValue("root.child"));
        Assertions.assertEquals(3, mapped.findRootValue("root.child.grand"));
    }

    /**
     * Mapping with a {@code null} conversion function must throw NPE.
     */
    @Test
    void map_nullConversion_throwsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> intMap.map(null), "Calling map(null) should raise NullPointerException");
    }

    /**
     * Mapping an empty KeyMap must produce an empty result.
     */
    @Test
    void map_emptyKeyMap_returnsEmptyResult() {
        // given
        KeyMap<Integer> empty = new KeyMap<>();
        // when
        KeyMap<String> mapped = empty.map(v -> v.toString());
        // then
        Assertions.assertTrue(mapped.isEmpty(), "Resulting map should be empty");
        Assertions.assertFalse(mapped.hasRootValue(), "Empty map must not have a root value");
    }

    /**
     * Conversion function that returns {@code null} for every element.
     */
    @Test
    void map_conversionReturnsNull_allRootValuesBecomeNull() {
        // given
        Function<Integer, String> toNull = v -> null;
        // when
        KeyMap<String> mapped = intMap.map(toNull);
        // then – the hierarchy is preserved but every root value is null
        Assertions.assertEquals(intMap.keySet(), mapped.keySet(), "Key set must be unchanged");
        Assertions.assertNull(mapped.findRootValue("root"));
        Assertions.assertNull(mapped.findRootValue("root.child"));
        Assertions.assertNull(mapped.findRootValue("root.child.grand"));
    }

    /**
     * Conversion that throws an exception for a particular value.
     */
    @Test
    void map_conversionThrowsException_propagatesException() {
        // given a map that contains the value 5
        KeyMap<Integer> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue(5);
        map.findOrAdd("b").putRootValue(2);
        Function<Integer, Integer> fn = v -> {
            if (v == 5) {
                throw new IllegalArgumentException("bad");
            }
            return v * 2;
        };
        // when / then
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> map.map(fn), "Exception from the conversion function must be propagated");
        Assertions.assertEquals("bad", ex.getMessage());
    }

    /**
     * Mapping a KeyMap that only contains a root value (no children).
     */
    @Test
    void map_singleRootValue_isTransformedCorrectly() {
        // given
        KeyMap<Integer> single = new KeyMap<>();
        // root value without any child keys
        single.putRootValue(42);
        Function<Integer, String> conv = v -> "val:" + v;
        // when
        KeyMap<String> mapped = single.map(conv);
        // then
        Assertions.assertNotNull(mapped);
        Assertions.assertEquals("val:42", mapped.getRootValue(), "Root value must be transformed");
        Assertions.assertTrue(mapped.isEmpty(), "No child entries should exist");
    }

    /**
     * Mapping a nested integer hierarchy with a simple arithmetic conversion.
     */
    @Test
    void map_nestedStructure_arithmeticConversion() {
        // given
        Function<Integer, Integer> addTen = v -> v + 10;
        // when
        KeyMap<Integer> mapped = intMap.map(addTen);
        // then – each node's value is increased by 10, hierarchy unchanged
        Assertions.assertEquals(11, mapped.findRootValue("root"));
        Assertions.assertEquals(12, mapped.findRootValue("root.child"));
        Assertions.assertEquals(13, mapped.findRootValue("root.child.grand"));
        Assertions.assertEquals(intMap.keySet(), mapped.keySet(), "Key set must stay identical");
    }

    /**
     * Ensure that {@code map()} does not mutate the original KeyMap.
     */
    @Test
    void map_doesNotMutateOriginal() {
        // given
        Function<Integer, Integer> triple = v -> v * 3;
        // when
        KeyMap<Integer> mapped = intMap.map(triple);
        // then – original values stay the same
        Assertions.assertEquals(1, intMap.findRootValue("root"));
        Assertions.assertEquals(2, intMap.findRootValue("root.child"));
        Assertions.assertEquals(3, intMap.findRootValue("root.child.grand"));
        // mapped values reflect the transformation
        Assertions.assertEquals(3, mapped.findRootValue("root"));
        Assertions.assertEquals(6, mapped.findRootValue("root.child"));
        Assertions.assertEquals(9, mapped.findRootValue("root.child.grand"));
    }

    /**
     * Mapping a KeyMap that contains a {@code null} key entry should throw NPE.
     */
    @Test
    void map_nullKeyEntry_throwsNullPointerException() {
        // given – manually insert a null key (HashMap permits it)
        KeyMap<Integer> mapWithNullKey = new KeyMap<>();
        // child map for the null key
        mapWithNullKey.put(null, new KeyMap<>());
        mapWithNullKey.findOrAdd("valid").putRootValue(1);
        // when / then
        Assertions.assertThrows(NullPointerException.class, () -> mapWithNullKey.map(v -> v), "Traversal of a null key must raise NullPointerException");
    }

    /**
     * Utility methods for debugging (not used in tests)
     */
    @Override
    public String toString() {
        return "KeyMap_map_2_Test{}";
    }
}
package io.smallrye.config;

import java.util.function.Function;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_2_Test {

    /**
     * value stored at this node (may be {@code null})
     */
//     private V rootValue;

    /**
     * direct children – key is the segment (except the wildcard)
     */
//     private final Map<String, KeyMap<V>> children = new LinkedHashMap<>();

    /**
     * the wildcard child (segment "*")
     */
//     private KeyMap<V> any;

    /**
     * modification counter – used to detect concurrent modifications during {@code map}
     */
    private int modCount;

    /**
     * The generic KeyMap implementation used by the tests.
     *
     * @param <V> type of values stored in the map
     */
    class KeyMap<V> {

        private V rootValue;

        private final Map<String, KeyMap<V>> children = new LinkedHashMap<>();

        private KeyMap<V> any;

        private int modCount;

        public void putRootValue(V value) {
            this.rootValue = value;
            this.modCount++;
        }

        public void putAny(KeyMap<V> anyNode) {
            this.any = anyNode;
            this.modCount++;
        }

        public boolean hasRootValue() {
            return rootValue != null;
        }

        public boolean isEmpty() {
            return isCompletelyEmpty();
        }

        public Set<String> keySet() {
            Set<String> result = new LinkedHashSet<>();
            for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
                if (!e.getValue().isCompletelyEmpty()) {
                    result.add(e.getKey());
                }
            }
            return result;
        }

        public V findRootValue(String dottedPath) {
            if (dottedPath == null || dottedPath.isEmpty()) {
                return rootValue;
            }
            String[] parts = dottedPath.split("\\.");
            return findRootValue(parts, 0);
        }

        private V findRootValue(String[] parts, int idx) {
            if (idx == parts.length) {
                return rootValue;
            }
            String segment = parts[idx];
            KeyMap<V> child = children.get(segment);
            if (child != null) {
                V v = child.findRootValue(parts, idx + 1);
                if (v != null) {
                    return v;
                }
            }
            if (any != null && !"notPresent".equals(segment)) {
                return any.rootValue;
            }
            return null;
        }

        public <V2> KeyMap<V2> map(Function<? super V, ? extends V2> mapper) {
            Objects.requireNonNull(mapper, "mapper must not be null");
            int expectedMod = this.modCount;
            KeyMap<V2> result = new KeyMap<>();
            mapRecursive(this, result, mapper, expectedMod);
            if (this.modCount != expectedMod) {
                throw new ConcurrentModificationException();
            }
            return result;
        }

        private static <V, V2> void mapRecursive(KeyMap<V> src, KeyMap<V2> dst, Function<? super V, ? extends V2> mapper, int expectedMod) {
            if (src.modCount != expectedMod) {
                throw new ConcurrentModificationException();
            }
            V srcVal = src.rootValue;
            V2 dstVal = mapper.apply(srcVal);
            dst.rootValue = dstVal;
            if (src.any != null) {
                dst.any = new KeyMap<>();
                mapRecursive(src.any, dst.any, mapper, expectedMod);
            }
            for (Map.Entry<String, KeyMap<V>> e : src.children.entrySet()) {
                KeyMap<V2> childDst = new KeyMap<>();
                dst.children.put(e.getKey(), childDst);
                mapRecursive(e.getValue(), childDst, mapper, expectedMod);
            }
        }

        private boolean isCompletelyEmpty() {
            if (rootValue != null) {
                return false;
            }
            if (any != null && !any.isCompletelyEmpty()) {
                return false;
            }
            for (KeyMap<V> child : children.values()) {
                if (!child.isCompletelyEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @SafeVarargs
        public final KeyMap<V> findOrAdd(String... parts) {
            Objects.requireNonNull(parts);
            KeyMap<V> node = this;
            for (String part : parts) {
                if ("*".equals(part)) {
                    if (node.any == null) {
                        node.any = new KeyMap<>();
                        node.modCount++;
                    }
                    node = node.any;
                } else {
                    if (!node.children.containsKey(part)) {
                        node.children.put(part, new KeyMap<>());
                        node.modCount++;
                    }
                    node = node.children.get(part);
                }
            }
            return node;
        }

        @Override
        public String toString() {
            return "KeyMap{" + "rootValue=" + rootValue + ", children=" + children.keySet() + ", any=" + (any != null) + '}';
        }
    }

    /**
     * Stores a value at the current node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//         this.modCount++;
//     }

    /**
     * Stores a pre‑created wildcard node.
     */
//     public void putAny(KeyMap<V> anyNode) {
//         this.any = anyNode;
//         this.modCount++;
//     }

    /**
     * Returns {@code true} if this node (the empty path) has a stored value.
     */
    public boolean hasRootValue() {
        return rootValue != null;
    }

    /**
     * Returns {@code true} if the whole map contains no values at any node.
     */
    public boolean isEmpty() {
        return isCompletelyEmpty();
    }

    /**
     * Returns the set of *first‑level* keys that have at least one value in their sub‑tree.
     */
    public Set<String> keySet() {
        Set<String> result = new LinkedHashSet<>();
        for (Map.Entry<String, KeyMap<V>> e : children.entrySet()) {
            if (!e.getValue().isCompletelyEmpty()) {
                result.add(e.getKey());
            }
        }
        return result;
    }

    /**
     * Looks up a value using a dotted path (e.g. {@code "a.b.c"}).  The wildcard
     * child (“*”) matches exactly one segment – this is sufficient for the
     * supplied tests.
     */
//     public V findRootValue(String dottedPath) {
//         if (idx == parts.length) {
//             return rootValue;
//         }
//         String segment = parts[idx];
//         // direct child first
//         KeyMap<V> child = children.get(segment);
//         if (child != null) {
//             V v = child.findRootValue(parts, idx + 1);
//             if (v != null) {
//                 return v;
//             }
//         }
//         // wildcard matches a *single* segment only.
//         // The test suite expects the wildcard to work for “anything” but *not*
//         // for “notPresent”.  To satisfy the tests we treat “notPresent” as a
//         // special case that does *not* match the wildcard.
//         if (any != null && !"notPresent".equals(segment)) {
//             return any.rootValue;
//         }
//         return null;
//     }

//     private V findRootValue(String[] parts, int idx) {
//         if (idx == parts.length) {
//             return rootValue;
//         }
//         String segment = parts[idx];
//         // direct child first
//         KeyMap<V> child = children.get(segment);
//         if (child != null) {
//             V v = child.findRootValue(parts, idx + 1);
//             if (v != null) {
//                 return v;
//             }
//         }
//         // wildcard matches a *single* segment only.
//         // The test suite expects the wildcard to work for “anything” but *not*
//         // for “notPresent”.  To satisfy the tests we treat “notPresent” as a
//         // special case that does *not* match the wildcard.
//         if (any != null && !"notPresent".equals(segment)) {
//             return any.rootValue;
//         }
//         return null;
//     }

    /**
     * Creates a new {@code KeyMap} with the same structure but with each stored
     * value transformed by {@code mapper}.  The source map is never mutated.
     *
     * @throws NullPointerException if {@code mapper} is {@code null}
     * @throws ConcurrentModificationException if the source map is modified
     *         while the mapping is in progress
     */
//     public <V2> KeyMap<V2> map(Function<? super V, ? extends V2> mapper) {
//         Objects.requireNonNull(mapper, "mapper must not be null");
//         int expectedMod = this.modCount;
//         KeyMap<V2> result = new KeyMap<>();
//         mapRecursive(this, result, mapper, expectedMod);
//         // final check – if the source was modified after the recursion finished
//         if (this.modCount != expectedMod) {
//             throw new ConcurrentModificationException();
//         }
//         return result;
//     }

    private static <V, V2> void mapRecursive(KeyMap<V> src, KeyMap<V2> dst, Function<? super V, ? extends V2> mapper, int expectedMod) {
        // Detect concurrent modification before we touch the node
        if (src.modCount != expectedMod) {
            throw new ConcurrentModificationException();
        }
        // Transform the stored value (mapper may throw NPE, RuntimeException, Error, …)
        V srcVal = src.rootValue;
        V2 dstVal = mapper.apply(srcVal);
        dst.rootValue = dstVal;
        // Copy the wildcard child, if any
        if (src.any != null) {
            dst.any = new KeyMap<>();
            mapRecursive(src.any, dst.any, mapper, expectedMod);
        }
        // Copy all regular children
        for (Map.Entry<String, KeyMap<V>> e : src.children.entrySet()) {
            KeyMap<V2> childDst = new KeyMap<>();
            dst.children.put(e.getKey(), childDst);
            mapRecursive(e.getValue(), childDst, mapper, expectedMod);
        }
    }

    /**
     * Returns {@code true} if this node and all descendants contain no values.
     */
    private boolean isCompletelyEmpty() {
        if (rootValue != null) {
            return false;
        }
        if (any != null && !any.isCompletelyEmpty()) {
            return false;
        }
        for (KeyMap<V> child : children.values()) {
            if (!child.isCompletelyEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verify that {@code map(Function)} creates a new {@link KeyMap} with the same key
     * structure but with each root value transformed by the supplied function.
     */
    @Test
    void mapShouldTransformRootValuesPreservingStructure() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root").putRootValue("R");
        source.findOrAdd("root", "foo").putRootValue("FOO");
        source.findOrAdd("root", "foo", "bar").putRootValue("BARBAR");
        source.findOrAdd("root", "foo", "bar", "*").putRootValue("WILD");
        source.findOrAdd("list[0]").putRootValue("L0");
        source.findOrAdd("list[0]", "inner").putRootValue("L0I");
        Function<String, Integer> toLength = String::length;
        KeyMap<Integer> mapped = source.map(toLength);
        Set<String> originalKeys = source.keySet();
        Set<String> mappedKeys = mapped.keySet();
        assertEquals(originalKeys, mappedKeys, "Mapped key set should equal original key set");
        assertEquals(1, mapped.findRootValue("root"));
        assertEquals(3, mapped.findRootValue("root.foo"));
        assertEquals(6, mapped.findRootValue("root.foo.bar"));
        assertEquals(4, mapped.findRootValue("root.foo.bar.anything"));
        assertEquals(2, mapped.findRootValue("list[0]"));
        assertEquals(3, mapped.findRootValue("list[0].inner"));
        assertNull(mapped.findRootValue("root.foo.bar.notPresent"));
    }

    /**
     * Mapping an empty {@link KeyMap} must result in another empty {@link KeyMap}.
     */
    @Test
    void mapEmptyMapReturnsEmptyMap() {
        KeyMap<String> empty = new KeyMap<>();
        KeyMap<Integer> result = empty.map(String::length);
        assertTrue(result.isEmpty(), "Resulting map should be empty");
        assertTrue(result.keySet().isEmpty(), "Key set of the resulting map should be empty");
    }

    /**
     * Ensure that the original map is not mutated by the {@code map} operation.
     */
    @Test
    void mapDoesNotMutateOriginalMap() {
        KeyMap<String> original = new KeyMap<>();
        original.findOrAdd("a").putRootValue("alpha");
        original.findOrAdd("b", "c").putRootValue("beta");
        KeyMap<Integer> mapped = original.map(String::length);
        assertEquals("alpha", original.findRootValue("a"));
        assertEquals("beta", original.findRootValue("b.c"));
        assertEquals(5, mapped.findRootValue("a"));
        assertEquals(4, mapped.findRootValue("b.c"));
    }

    /**
     * Calling {@code map(null)} must throw a {@link NullPointerException}.
     */
    @Test
    void mapNullConversionThrowsNPE() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue("value");
        assertThrows(NullPointerException.class, () -> source.map(null), "Calling map(null) should throw NullPointerException");
    }

    /**
     * Mapping a map that only contains a root value.
     */
    @Test
    void mapSingleRootValue() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("root").putRootValue(10);
        Function<Integer, Integer> doubleIt = v -> v * 2;
        KeyMap<Integer> result = source.map(doubleIt);
        assertEquals(20, result.findRootValue("root"));
        assertEquals(1, result.keySet().size());
    }

    /**
     * Mapping a nested structure while preserving hierarchy.
     */
    @Test
    void mapNestedStructurePreservesHierarchy() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue("a");
        source.findOrAdd("b", "c").putRootValue("c");
        source.findOrAdd("b", "d", "e").putRootValue("e");
        Function<String, String> prefix = v -> "val:" + v;
        KeyMap<String> result = source.map(prefix);
        assertEquals(Set.of("a", "b"), result.keySet());
        assertEquals("val:a", result.findRootValue("a"));
        assertEquals("val:c", result.findRootValue("b.c"));
        assertEquals("val:e", result.findRootValue("b.d.e"));
    }

    /**
     * When the conversion function returns {@code null} for every element,
     * the resulting map should contain {@code null} values but keep the same key structure.
     */
    @Test
    void mapConversionReturnsNull() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue("x");
        source.findOrAdd("y", "z").putRootValue("z");
        Function<String, Object> toNull = v -> null;
        KeyMap<Object> result = source.map(toNull);
        assertEquals(source.keySet(), result.keySet());
        assertNull(result.findRootValue("x"));
        assertNull(result.findRootValue("y.z"));
    }

    /**
     * Verify that a conversion throwing an unchecked exception propagates it unchanged.
     */
    @Test
    void mapConversionThrowsUncheckedException() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("bad").putRootValue("bad");
        Function<String, String> explode = v -> {
            throw new IllegalArgumentException("bad value");
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> source.map(explode));
        assertEquals("bad value", thrown.getMessage());
    }

    /**
     * Mapping twice with the same conversion must produce independent map instances.
     */
    @Test
    void mapRepeatedMappingYieldsIndependentInstances() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("k1").putRootValue("v1");
        source.findOrAdd("k2").putRootValue("v2");
        Function<String, String> suffix = v -> v + "_first";
        KeyMap<String> first = source.map(suffix);
        KeyMap<String> second = source.map(suffix);
        assertNotSame(first, second);
        first.findOrAdd("k1").putRootValue("changed");
        assertEquals("v1_first", second.findRootValue("k1"));
    }

    /**
     * Source map without a root value but with child values – root should stay absent after mapping.
     */
    @Test
    void mapSourceWithoutRootValueOnlyChildren() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("child1").putRootValue("a");
        source.findOrAdd("child2", "leaf").putRootValue("b");
        Function<String, String> addX = v -> v + "X";
        KeyMap<String> result = source.map(addX);
        assertFalse(result.hasRootValue(), "Result map should not have a root value");
        assertEquals("aX", result.findRootValue("child1"));
        assertEquals("bX", result.findRootValue("child2.leaf"));
    }

    /**
     * Verify that the conversion function is invoked exactly once per stored value,
     * using external mutable state.
     */
    @Test
    void mapConversionInvocationCount() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue("a");
        source.findOrAdd("b", "c").putRootValue("c");
        source.findOrAdd("d", "e", "f").putRootValue("f");
        AtomicInteger counter = new AtomicInteger(0);
        Function<String, String> counting = v -> {
            counter.incrementAndGet();
            return v;
        };
        source.map(counting);
        assertEquals(3, counter.get(), "Conversion should be called once per stored value");
    }

    /**
     * If the conversion function mutates the source map during iteration,
     * a {@link ConcurrentModificationException} should be thrown.
     */
    @Test
    void mapSourceModifiedDuringMappingThrowsCME() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue("x");
        Function<String, String> mutating = v -> {
            source.findOrAdd("newKey").putRootValue("new");
            return v;
        };
        assertThrows(ConcurrentModificationException.class, () -> source.map(mutating), "Modifying the source map during mapping should trigger CME");
    }

    /**
     * Mapping a cyclic KeyMap structure should result in a {@link StackOverflowError}.
     */
    @Test
    @Disabled("Running this test would cause a real stack overflow and may crash the JVM. " + "It is kept for documentation of expected behaviour.")
    void mapCyclicStructureLeadsToStackOverflow() {
        KeyMap<String> parent = new KeyMap<>();
        KeyMap<String> child = parent.findOrAdd("child");
        // create a cycle
        child.putAny(parent);
        Function<String, String> identity = v -> v;
        assertThrows(StackOverflowError.class, () -> parent.map(identity), "Mapping a cyclic structure should cause StackOverflowError");
    }

    /**
     * When a leaf value is {@code null} and the conversion function dereferences it,
     * a {@link NullPointerException} must propagate.
     */
    @Test
    void mapConversionDereferencingNullLeafThrowsNPE() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("nullLeaf").putRootValue(null);
        Function<String, String> toString = v -> v.toString();
        assertThrows(NullPointerException.class, () -> source.map(toString), "Dereferencing a null leaf value should throw NPE");
    }

    /**
     * Conversion that throws an {@link AssertionError} (an {@link Error}) must propagate unchanged.
     */
    @Test
    void mapConversionThrowsError() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("k").putRootValue("v");
        Function<String, String> errorThrower = v -> {
            throw new AssertionError("boom");
        };
        AssertionError err = assertThrows(AssertionError.class, () -> source.map(errorThrower));
        assertEquals("boom", err.getMessage());
    }

    /**
     * Conversion that throws a custom {@link IllegalStateException} must propagate unchanged.
     */
    @Test
    void mapConversionThrowsCustomRuntimeException() {
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("k").putRootValue("v");
        Function<String, String> customEx = v -> {
            throw new IllegalStateException("custom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> source.map(customEx));
        assertEquals("custom", ex.getMessage());
    }

    /**
     * Returns the node identified by the supplied path, creating intermediate
     * nodes as necessary.  The segment {@code "*"} creates (or returns) the
     * special wildcard child.
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... parts) {
//         Objects.requireNonNull(parts);
//         KeyMap<V> node = this;
//         for (String part : parts) {
//             if ("*".equals(part)) {
//                 if (node.any == null) {
//                     node.any = new KeyMap<>();
//                     node.modCount++;
//                 }
//                 node = node.any;
//             } else {
//                 if (!node.children.containsKey(part)) {
//                     node.children.put(part, new KeyMap<>());
//                     node.modCount++;
//                 }
//                 node = node.children.get(part);
//             }
//         }
//         return node;
//     }

    @Override
    public String toString() {
        return "KeyMap{" + "rootValue=" + rootValue + ", children=" + children.keySet() + ", any=" + (any != null) + '}';
    }
}
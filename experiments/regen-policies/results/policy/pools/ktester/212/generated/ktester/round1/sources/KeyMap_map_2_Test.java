package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_2_Test {

    /**
     * Verify that exceptions thrown by the conversion function are propagated.
     */
    @Nested
    class ConversionFunctionExceptionTests {

        @Test
        void testConversionThrowsIllegalArgumentException() {
            KeyMap<Integer> source = new KeyMap<>();
            source.findOrAdd("a").putRootValue(10);
            source.findOrAdd("b").putRootValue(13);
            Function<Integer, Integer> conv = i -> {
                if (i == 13) {
                    throw new IllegalArgumentException("unlucky");
                }
                return i * 2;
            };
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> source.map(conv));
            assertEquals("unlucky", ex.getMessage());
        }

        @Test
        void testConversionThrowsNullPointerException() {
            KeyMap<Integer> source = new KeyMap<>();
            source.findOrAdd("any").putRootValue(1);
            Function<Integer, Integer> conv = v -> {
                throw new NullPointerException("forced NPE");
            };
            NullPointerException ex = assertThrows(NullPointerException.class, () -> source.map(conv));
            assertEquals("forced NPE", ex.getMessage());
        }
    }

    /**
     * Mapping a self‑referential {@code KeyMap} should result in a {@link StackOverflowError}
     * due to infinite recursion.
     */
    @Nested
    class SelfReferentialKeyMapTests {

        @Test
        void testDirectSelfReference() {
            KeyMap<Integer> source = new KeyMap<>();
            // Direct self‑reference: the map contains itself as a child under key "self"
            source.putAny(source);
            Function<Integer, Integer> identity = i -> i;
            assertThrows(StackOverflowError.class, () -> source.map(identity));
        }

        @Test
        void testCyclicHierarchy() {
            // Build A -> B -> C -> A cycle using putAny
            KeyMap<Integer> a = new KeyMap<>();
            KeyMap<Integer> b = a.findOrAdd("b");
            KeyMap<Integer> c = b.findOrAdd("c");
            // Create cycle: C points back to A
            c.putAny(a);
            Function<Integer, Integer> identity = i -> i;
            assertThrows(StackOverflowError.class, () -> a.map(identity));
        }
    }

    /**
     * Verify that {@code map(Function)} creates a new {@code KeyMap} instance
     * whose root values are the result of applying the conversion function,
     * while preserving the original key hierarchy.
     */
    @Test
    void testSimpleMapping() {
        // Build a source map with a few nested keys
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("root").putRootValue(10);
        source.findOrAdd("root", "child").putRootValue(20);
        source.findOrAdd("root", "child", "leaf").putRootValue(30);
        source.findOrAdd("standalone").putRootValue(40);
        // Convert Integer -> String
        Function<Integer, String> intToString = i -> "val-" + i;
        KeyMap<String> mapped = source.map(intToString);
        // Verify that the mapping produced the expected values
        assertEquals("val-10", mapped.findRootValue("root"));
        assertEquals("val-20", mapped.findRootValue("root.child"));
        assertEquals("val-30", mapped.findRootValue("root.child.leaf"));
        assertEquals("val-40", mapped.findRootValue("standalone"));
        // Ensure the original map is untouched
        assertEquals(10, source.findRootValue("root"));
        assertEquals(20, source.findRootValue("root.child"));
        assertEquals(30, source.findRootValue("root.child.leaf"));
        assertEquals(40, source.findRootValue("standalone"));
    }

    /**
     * Mapping function may return {@code null}. The resulting {@code KeyMap}
     * should contain a {@code null} root value for the corresponding key.
     */
    @Test
    void testNullMapping() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue(1);
        source.findOrAdd("b").putRootValue(2);
        // Conversion that returns null for even numbers
        Function<Integer, String> toStringOrNull = i -> (i % 2 == 0) ? null : "odd-" + i;
        KeyMap<String> mapped = source.map(toStringOrNull);
        assertEquals("odd-1", mapped.findRootValue("a"));
        assertNull(mapped.findRootValue("b"));
    }

    /**
     * The {@code map} operation must preserve the set of keys (including
     * wildcard entries) and the number of distinct keys.
     */
    @Test
    void testKeySetPreserved() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue(5);
        source.findOrAdd("y", "*").putRootValue(6);
        source.findOrAdd("z", "*", "inner").putRootValue(7);
        Function<Integer, String> conv = Object::toString;
        KeyMap<String> mapped = source.map(conv);
        Set<String> keys = mapped.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("x"));
        assertTrue(keys.contains("y.*"));
        assertTrue(keys.contains("z.*.inner"));
    }

    /**
     * {@code map(null)} must throw a {@link NullPointerException}.
     */
    @Test
    void testNullConversionFunction() {
        KeyMap<Integer> source = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> source.map(null));
    }

    /**
     * Mapping an empty {@code KeyMap} should return another empty {@code KeyMap}
     * (size 0) regardless of the conversion function.
     */
    @Test
    void testEmptyKeyMapConversion() {
        KeyMap<Integer> empty = new KeyMap<>();
        Function<Integer, String> conv = v -> "converted";
        KeyMap<String> result = empty.map(conv);
        assertTrue(result.isEmpty(), "Resulting map should be empty");
        assertEquals(0, result.size(), "Resulting map size must be zero");
    }

    /**
     * A single root value should be converted correctly.
     */
    @Test
    void testSimpleRootValueConversion() {
        KeyMap<Integer> source = new KeyMap<>();
        // root value directly on the map itself
        source.putRootValue(42);
        Function<Integer, String> conv = i -> "num:" + i;
        KeyMap<String> result = source.map(conv);
        assertEquals("num:42", result.getRootValue(), "Root value must be converted");
        assertEquals(0, result.size(), "No child entries should be present");
    }

    /**
     * Nested leaf values are converted while preserving the hierarchy.
     */
    @Test
    void testNestedMapConversion() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue(1);
        source.findOrAdd("b", "c").putRootValue(2);
        source.findOrAdd("b", "d", "e").putRootValue(3);
        Function<Integer, Integer> doubleIt = i -> i * 2;
        KeyMap<Integer> result = source.map(doubleIt);
        assertEquals(2, result.findRootValue("a"));
        assertEquals(4, result.findRootValue("b.c"));
        assertEquals(6, result.findRootValue("b.d.e"));
    }

    /**
     * When two different keys reference the same child {@code KeyMap} instance,
     * the mapping operation must reuse the already‑converted child (identity cache).
     */
    @Test
    void testSharedSubMapCaching() {
        // Build a source map where two parents share the same child instance
        KeyMap<Integer> source = new KeyMap<>();
        KeyMap<Integer> sharedChild = source.findOrAdd("shared");
        sharedChild.putRootValue(7);
        // Attach the shared child under two different parents
        source.findOrAdd("parent1").putAny(sharedChild);
        source.findOrAdd("parent2").putAny(sharedChild);
        Function<Integer, String> conv = i -> "v" + i;
        KeyMap<String> result = source.map(conv);
        // Retrieve the mapped children via the underlying HashMap get()
        @SuppressWarnings("unchecked")
        KeyMap<String> child1 = (KeyMap<String>) result.get("parent1");
        @SuppressWarnings("unchecked")
        KeyMap<String> child2 = (KeyMap<String>) result.get("parent2");
        assertNotNull(child1, "Mapped child for parent1 must exist");
        assertNotNull(child2, "Mapped child for parent2 must exist");
        assertSame(child1, child2, "Both parents should reference the same mapped child instance");
        assertEquals("v7", child1.getRootValue(), "Converted root value must be correct");
    }

    /**
     * Conversion function that always returns {@code null} should result in a map
     * where every leaf value is {@code null}.
     */
    @Test
    void testConversionReturnsNull() {
        KeyMap<Integer> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue(5);
        source.findOrAdd("y", "z").putRootValue(10);
        Function<Integer, Object> alwaysNull = v -> null;
        KeyMap<Object> result = source.map(alwaysNull);
        assertNull(result.findRootValue("x"));
        assertNull(result.findRootValue("y.z"));
    }

    /**
     * Root value {@code null} handling – conversion function deals with nulls.
     */
    @Test
    void testRootValueNullHandling() {
        KeyMap<Integer> source = new KeyMap<>();
        // explicit null root value
        source.putRootValue(null);
        Function<Integer, String> conv = v -> (v == null) ? "wasNull" : v.toString();
        KeyMap<String> result = source.map(conv);
        assertEquals("wasNull", result.getRootValue(), "Null root should be converted to 'wasNull'");
        assertEquals(0, result.size(), "Map should contain no child entries");
    }
}

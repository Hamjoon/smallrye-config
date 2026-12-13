package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class KeyMap_map_2_Test {

    /**
     * Verify that {@code map(Function)} creates a new {@link KeyMap} with the same key
     * structure but with each root value transformed by the supplied function.
     */
    @Test
    void mapShouldTransformRootValuesPreservingStructure() {
        // Build a source map with a few levels and a wildcard entry
        KeyMap<String> source = new KeyMap<>();
        // length 1
        source.findOrAdd("root").putRootValue("R");
        // length 3
        source.findOrAdd("root", "foo").putRootValue("FOO");
        // length 6
        source.findOrAdd("root", "foo", "bar").putRootValue("BARBAR");
        // length 4
        source.findOrAdd("root", "foo", "bar", "*").putRootValue("WILD");
        // length 2
        source.findOrAdd("list[0]").putRootValue("L0");
        // length 3
        source.findOrAdd("list[0]", "inner").putRootValue("L0I");
        // Convert each String value to its length
        Function<String, Integer> toLength = String::length;
        KeyMap<Integer> mapped = source.map(toLength);
        // The key set must be identical
        Set<String> originalKeys = source.keySet();
        Set<String> mappedKeys = mapped.keySet();
        assertEquals(originalKeys, mappedKeys, "Mapped key set should equal original key set");
        // Verify each root value has been transformed correctly
        assertEquals(1, mapped.findRootValue("root"));
        assertEquals(3, mapped.findRootValue("root.foo"));
        assertEquals(6, mapped.findRootValue("root.foo.bar"));
        // wildcard matches any leaf under the wildcard node
        assertEquals(4, mapped.findRootValue("root.foo.bar.anything"));
        assertEquals(2, mapped.findRootValue("list[0]"));
        assertEquals(3, mapped.findRootValue("list[0].inner"));
        // Keys without a root value should still return null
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
        // Perform mapping
        KeyMap<Integer> mapped = original.map(String::length);
        // Original values must stay unchanged
        assertEquals("alpha", original.findRootValue("a"));
        assertEquals("beta", original.findRootValue("b.c"));
        // Mapped values must be transformed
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
        // ensure no extra keys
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
        // hierarchy must be identical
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
        // same keys
        assertEquals(source.keySet(), result.keySet());
        // all values null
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
        // Instances must be distinct
        assertNotSame(first, second);
        // Modifying first must not affect second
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
        // root value must still be absent
        assertFalse(result.hasRootValue(), "Result map should not have a root value");
        // child values transformed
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
        // three stored values -> counter should be 3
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
        // capture source for the lambda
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
        // create a cycle: child.any = parent
        child.putAny(parent);
        // identity conversion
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
        // will NPE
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
}

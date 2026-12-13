package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

class KeyMap_findOrAdd_7_Test {

    /**
     * Simple data holder used by the parameterised tests.
     */
    private static final class Scenario {

        private final String[] keys;

        private final int off;

        private final int len;

        private final Consumer<KeyMap<String>> prepopulate;

        private final Class<? extends Throwable> expectedException;

        private final Boolean expectNonNull;

        private final String description;

        Scenario(String[] keys, int off, int len, Consumer<KeyMap<String>> prepopulate, Class<? extends Throwable> expectedException, Boolean expectNonNull, String description) {
            this.keys = keys;
            this.off = off;
            this.len = len;
            this.prepopulate = prepopulate;
            this.expectedException = expectedException;
            this.expectNonNull = expectNonNull;
            this.description = description;
        }

        String[] keys() {
            return keys;
        }

        int off() {
            return off;
        }

        int len() {
            return len;
        }

        Consumer<KeyMap<String>> prepopulate() {
            return prepopulate;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }

        Boolean expectNonNull() {
            return expectNonNull;
        }

        String description() {
            return description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Base and recursive cases (normal flow, recursion, offsets, etc.).
     */
    static Stream<Arguments> baseAndRecursiveCases() {
        return Stream.of(// 1️⃣ Single key – base case, map empty → should return null
        Arguments.of(new Scenario(new String[] { "alpha" }, 0, 1, null, null, false, "Single key, empty map returns null")), // 2️⃣ Two‑level hierarchy already present – should return the child node
        Arguments.of(new Scenario(new String[] { "a", "b" }, 0, 2, root -> root.findOrAdd(new String[] { "a", "b" }), null, true, "Two‑level hierarchy exists, returns non‑null child")), // 3️⃣ Three keys, last one missing – recursion ends with null
        Arguments.of(new Scenario(new String[] { "a", "b", "c" }, 0, 3, root -> root.findOrAdd(new String[] { "a", "b" }), null, false, "Three keys, missing leaf returns null")), // 4️⃣ Offset past the array end – should throw AIOOBE
        Arguments.of(new Scenario(new String[] { "x" }, 1, 1, null, ArrayIndexOutOfBoundsException.class, null, "Offset points past the end of the array")), // 5️⃣ Length smaller than offset – condition true, returns getNext(null) → null
        Arguments.of(new Scenario(new String[] { "x", "y" }, 1, 1, null, null, false, "len < off, condition true, returns null")));
    }

    /**
     * Invalid parameters – null array, negative indices, etc.
     */
    static Stream<Arguments> invalidParameterCases() {
        return Stream.of(// Empty array, off=0, len=0 → AIOOBE on keys[off]
        Arguments.of(new Scenario(new String[] {}, 0, 0, null, ArrayIndexOutOfBoundsException.class, null, "Empty keys array with off=0,len=0")), // Null keys array → NPE
        Arguments.of(new Scenario(null, 0, 1, null, NullPointerException.class, null, "Null keys array")), // Negative offset → AIOOBE
        Arguments.of(new Scenario(new String[] { "a", "b" }, -1, 2, null, ArrayIndexOutOfBoundsException.class, null, "Negative offset")), // Array contains a null element → NPE from getNext(null)
        Arguments.of(new Scenario(new String[] { "a", null, "c" }, 0, 3, null, NullPointerException.class, null, "Null element inside keys array")), // Offset equals array length → AIOOBE
        Arguments.of(new Scenario(new String[] { "a", "b" }, 2, 2, null, ArrayIndexOutOfBoundsException.class, null, "Offset equals array length")));
    }

    /**
     * Boundary length mismatches – len larger than array, negative len, etc.
     */
    static Stream<Arguments> boundaryLengthMismatchCases() {
        return Stream.of(// len larger than actual array size → recursion eventually hits AIOOBE
        Arguments.of(new Scenario(new String[] { "a", "b" }, 0, 3, null, ArrayIndexOutOfBoundsException.class, null, "len larger than array size")), // Negative length – termination condition true on first call, returns getNext("a") → null
        Arguments.of(new Scenario(new String[] { "a" }, 0, -1, null, null, false, "Negative length makes condition true, returns null")));
    }

    /**
     * Existing hierarchy edge cases – already‑present nodes vs missing leaf.
     */
    static Stream<Arguments> existingHierarchyEdgeCases() {
        return Stream.of(// Map already contains root → child, should return existing child node
        Arguments.of(new Scenario(new String[] { "root", "child" }, 0, 2, root -> root.findOrAdd(new String[] { "root", "child" }), null, true, "Existing hierarchy returns same child node")), // Map contains only root, second segment missing → returns null
        Arguments.of(new Scenario(new String[] { "root", "missing" }, 0, 2, root -> root.findOrAdd(new String[] { "root" }), null, false, "Missing leaf in existing hierarchy returns null")));
    }

    /**
     * Null‑next recursion – intermediate segment missing leads to NPE.
     */
    static Stream<Arguments> nullNextRecursionCases() {
        return Stream.of(Arguments.of(new Scenario(new String[] { "a", "b" }, 0, 2, null, NullPointerException.class, null, "Intermediate missing segment causes NPE on recursion")));
    }

    /**
     * Executes a {@link Scenario}.  Handles optional pre‑population,
     * expected exceptions and optional null‑ness assertions.
     */
    private void executeScenario(Scenario s) {
        KeyMap<String> root = new KeyMap<>();
        // Apply any required pre‑population of the hierarchy
        if (s.prepopulate() != null) {
            s.prepopulate().accept(root);
        }
        // When an exception is expected, use assertThrows
        if (s.expectedException() != null) {
            assertThrows(s.expectedException(), () -> root.findOrAdd(s.keys(), s.off(), s.len()), s.description());
            return;
        }
        // Normal execution – capture the result
        KeyMap<String> result = root.findOrAdd(s.keys(), s.off(), s.len());
        // If the scenario specifies an expectation about null‑ness, verify it
        if (s.expectNonNull() != null) {
            if (s.expectNonNull()) {
                assertNotNull(result, s.description());
            } else {
                assertNull(result, s.description());
            }
        }
    }

    /**
     * Verify that the three‑argument {@code findOrAdd(String[],int,int)} correctly
     * creates a hierarchy when called with the full array.
     */
    @Test
    void findOrAddFullArrayCreatesHierarchy() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = { "root", "foo", "bar" };
        // use the three‑argument overload directly
        root.findOrAdd(keys, 0, keys.length).putRootValue("value");
        // The value should be reachable via the full path
        assertEquals("value", root.findRootValue("root.foo.bar"));
        // Intermediate nodes should exist but have no root value
        assertNull(root.findRootValue("root.foo"));
        assertNull(root.findRootValue("root"));
    }

    /**
     * Verify that an offset can be used to skip leading elements of the array.
     */
    @Test
    void findOrAddWithOffsetSkipsPrefix() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = { "ignore", "root", "foo" };
        // start at index 1 (skip "ignore")
        root.findOrAdd(keys, 1, keys.length).putRootValue("bar");
        assertEquals("bar", root.findRootValue("root.foo"));
        // The ignored prefix must not create any entry
        assertNull(root.findRootValue("ignore"));
    }

    /**
     * Verify that a custom length can be used to limit the number of segments
     * that are added to the map.
     */
    @Test
    void findOrAddWithCustomLengthLimitsSegments() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = { "root", "foo", "bar", "baz" };
        // only add the first two segments (root.foo)
        root.findOrAdd(keys, 0, 2).putRootValue("partial");
        assertEquals("partial", root.findRootValue("root.foo"));
        // The remaining segments must not be present
        assertNull(root.findRootValue("root.foo.bar"));
        assertNull(root.findRootValue("root.foo.bar.baz"));
    }

    /**
     * Verify that the method works correctly when the array contains a single element.
     */
    @Test
    void findOrAddSingleElementArray() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = { "singleton" };
        root.findOrAdd(keys, 0, keys.length).putRootValue("only");
        assertEquals("only", root.findRootValue("singleton"));
        assertNull(root.findRootValue("singleton.extra"));
    }

    /**
     * Verify that calling {@code findOrAdd} twice with the same segment array
     * returns the same {@link KeyMap} instance (i.e., the node is not recreated).
     */
    @Test
    void findOrAddIdempotentReturnsSameNode() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = { "root", "foo" };
        KeyMap<String> first = root.findOrAdd(keys, 0, keys.length);
        first.putRootValue("first");
        KeyMap<String> second = root.findOrAdd(keys, 0, keys.length);
        // The second call should return the same node instance
        assertSame(first, second);
        // The value set by the first call must still be present
        assertEquals("first", root.findRootValue("root.foo"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("baseAndRecursiveCases")
    void testBaseAndRecursiveCases(Scenario s) {
        executeScenario(s);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidParameterCases")
    void testInvalidParameterCases(Scenario s) {
        executeScenario(s);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryLengthMismatchCases")
    void testBoundaryLengthMismatchCases(Scenario s) {
        executeScenario(s);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("existingHierarchyEdgeCases")
    void testExistingHierarchyEdgeCases(Scenario s) {
        executeScenario(s);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullNextRecursionCases")
    void testNullNextRecursionCases(Scenario s) {
        executeScenario(s);
    }
}

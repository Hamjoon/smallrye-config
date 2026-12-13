package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests for {@link KeyMap#findOrAdd(String[], int, int)}.
 */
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

        Scenario(String[] keys, int off, int len, Consumer<KeyMap<String>> prepopulate,
                 Class<? extends Throwable> expectedException, Boolean expectNonNull, String description) {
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

    /* --------------------------------------------------------------------- */
    /* Parameter sources                                                    */
    /* --------------------------------------------------------------------- */

    static Stream<Arguments> baseAndRecursiveCases() {
        return Stream.of(
                Arguments.of(new Scenario(new String[]{"alpha"}, 0, 1, null, null, false,
                        "Single key, empty map returns null")),
                Arguments.of(new Scenario(new String[]{"a", "b"}, 0, 2,
                        root -> root.findOrAdd(new String[]{"a", "b"}), null, true,
                        "Two‑level hierarchy exists, returns non‑null child")),
                Arguments.of(new Scenario(new String[]{"a", "b", "c"}, 0, 3,
                        root -> root.findOrAdd(new String[]{"a", "b"}), null, false,
                        "Three keys, missing leaf returns null")),
                Arguments.of(new Scenario(new String[]{"x"}, 1, 1, null,
                        ArrayIndexOutOfBoundsException.class, null,
                        "Offset points past the end of the array")),
                Arguments.of(new Scenario(new String[]{"x", "y"}, 1, 1, null, null, false,
                        "len < off, condition true, returns null"))
        );
    }

    static Stream<Arguments> invalidParameterCases() {
        return Stream.of(
                Arguments.of(new Scenario(new String[]{}, 0, 0, null,
                        ArrayIndexOutOfBoundsException.class, null,
                        "Empty keys array with off=0,len=0")),
                Arguments.of(new Scenario(null, 0, 1, null,
                        NullPointerException.class, null,
                        "Null keys array")),
                Arguments.of(new Scenario(new String[]{"a", "b"}, -1, 2, null,
                        ArrayIndexOutOfBoundsException.class, null,
                        "Negative offset")),
                Arguments.of(new Scenario(new String[]{"a", null, "c"}, 0, 3, null,
                        NullPointerException.class, null,
                        "Null element inside keys array")),
                Arguments.of(new Scenario(new String[]{"a", "b"}, 2, 2, null,
                        ArrayIndexOutOfBoundsException.class, null,
                        "Offset equals array length"))
        );
    }

    static Stream<Arguments> boundaryLengthMismatchCases() {
        return Stream.of(
                Arguments.of(new Scenario(new String[]{"a", "b"}, 0, 3, null,
                        ArrayIndexOutOfBoundsException.class, null,
                        "len larger than array size")),
                Arguments.of(new Scenario(new String[]{"a"}, 0, -1, null,
                        null, false,
                        "Negative length makes condition true, returns null"))
        );
    }

    static Stream<Arguments> existingHierarchyEdgeCases() {
        return Stream.of(
                Arguments.of(new Scenario(new String[]{"root", "child"}, 0, 2,
                        root -> root.findOrAdd(new String[]{"root", "child"}), null, true,
                        "Existing hierarchy returns same child node")),
                Arguments.of(new Scenario(new String[]{"root", "missing"}, 0, 2,
                        root -> root.findOrAdd(new String[]{"root"}), null, false,
                        "Missing leaf in existing hierarchy returns null"))
        );
    }

    static Stream<Arguments> nullNextRecursionCases() {
        return Stream.of(
                Arguments.of(new Scenario(new String[]{"a", "b"}, 0, 2, null,
                        NullPointerException.class, null,
                        "Intermediate missing segment causes NPE on recursion"))
        );
    }

    /* --------------------------------------------------------------------- */
    /* Helper to execute a scenario                                          */
    /* --------------------------------------------------------------------- */

    private void executeScenario(Scenario s) {
        KeyMap<String> root = new KeyMap<>();
        if (s.prepopulate() != null) {
            s.prepopulate().accept(root);
        }

        if (s.expectedException() != null) {
            Assertions.assertThrows(s.expectedException(),
                    () -> root.findOrAdd(s.keys(), s.off(), s.len()),
                    s.description());
            return;
        }

        KeyMap<String> result = root.findOrAdd(s.keys(), s.off(), s.len());

        if (s.expectNonNull() != null) {
            if (s.expectNonNull()) {
                Assertions.assertNotNull(result, s.description());
            } else {
                Assertions.assertNull(result, s.description());
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* Actual test cases                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    void findOrAddFullArrayCreatesHierarchy() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"root", "foo", "bar"};
        root.findOrAdd(keys, 0, keys.length).putRootValue("value");

        Assertions.assertEquals("value", root.findRootValue("root.foo.bar"));
        Assertions.assertNull(root.findRootValue("root.foo"));
        Assertions.assertNull(root.findRootValue("root"));
    }

    @Test
    void findOrAddWithOffsetSkipsPrefix() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"ignore", "root", "foo"};
        root.findOrAdd(keys, 1, keys.length).putRootValue("bar");

        Assertions.assertEquals("bar", root.findRootValue("root.foo"));
        Assertions.assertNull(root.findRootValue("ignore"));
    }

    @Test
    void findOrAddWithCustomLengthLimitsSegments() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"root", "foo", "bar", "baz"};
        root.findOrAdd(keys, 0, 2).putRootValue("partial");

        Assertions.assertEquals("partial", root.findRootValue("root.foo"));
        Assertions.assertNull(root.findRootValue("root.foo.bar"));
        Assertions.assertNull(root.findRootValue("root.foo.bar.baz"));
    }

    @Test
    void findOrAddSingleElementArray() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"singleton"};
        root.findOrAdd(keys, 0, keys.length).putRootValue("only");

        Assertions.assertEquals("only", root.findRootValue("singleton"));
        Assertions.assertNull(root.findRootValue("singleton.extra"));
    }

    @Test
    void findOrAddIdempotentReturnsSameNode() {
        KeyMap<String> root = new KeyMap<>();
        String[] keys = {"root", "foo"};
        KeyMap<String> first = root.findOrAdd(keys, 0, keys.length);
        first.putRootValue("first");
        KeyMap<String> second = root.findOrAdd(keys, 0, keys.length);

        Assertions.assertSame(first, second);
        Assertions.assertEquals("first", root.findRootValue("root.foo"));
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
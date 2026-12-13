package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_toString_2_Test {

    /**
     * The map used in the tests.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh map for each test
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // clear reference – not strictly required but keeps the pattern clear
        map = null;
    }

    /**
     * Supplies the arguments for {@link #toStringBasicStructures(String, String, Consumer)}.
     *
     * <p>Each {@link Arguments} entry contains:</p>
     * <ul>
     *   <li>a description (for readability in test reports),</li>
     *   <li>the expected string,</li>
     *   <li>a {@link Consumer} that populates the {@link KeyMap} instance.</li>
     * </ul>
     */
    private static Stream<Arguments> basicStructureProvider() {
        return Stream.of(// 1. Empty map → "KeyMap(no value) {}"
        Arguments.of("Empty map", "KeyMap(no value) {}", (Consumer<KeyMap<String>>) m -> {
        }), // 2. Single child map under key "a"
        Arguments.of("Single child map under key \"a\"", "KeyMap(no value) {a=>KeyMap(no value) {}}", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a");
        }), // 3. Two sibling child maps → {"a"=>..., "b"=>...}
        Arguments.of("Two sibling child maps under keys \"a\" and \"b\"", "KeyMap(no value) {a=>KeyMap(no value) {},b=>KeyMap(no value) {}}", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a");
            m.findOrAdd("b");
        }), // 4. Nested structure a → x
        Arguments.of("Nested structure a → x", "KeyMap(no value) {a=>KeyMap(no value) {x=>KeyMap(no value) {}}}", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a.x");
        }), // 5. Deeper nesting a → x,y
        Arguments.of("Deeper nesting a with children x and y", "KeyMap(no value) {a=>KeyMap(no value) {x=>KeyMap(no value) {},y=>KeyMap(no value) {}}}", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a.x");
            m.findOrAdd("a.y");
        }));
    }

    /**
     * Supplies arguments for {@link #toStringExceptionScenarios(String, Consumer, Class)}.
     *
     * <p>Each entry creates a malformed internal state that should trigger the
     * documented exception.</p>
     */
    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// 1. Non‑null key mapped to a null child → NPE when dereferencing child.
        Arguments.of("Non‑null key mapped to null child", (Consumer<KeyMap<String>>) m -> {
            m.put("a", null);
        }, NullPointerException.class), // 2. Self‑referential map → StackOverflowError due to infinite recursion.
        Arguments.of("Self‑referential map (map.put(\"self\", map))", (Consumer<KeyMap<String>>) m -> {
            @SuppressWarnings("unchecked")
            KeyMap<String> raw = (KeyMap<String>) m;
            raw.put("self", raw);
        }, StackOverflowError.class), // 3. Deeply nested maps (10 000 levels) → StackOverflowError.
        Arguments.of("Deeply nested map chain (10 000 levels)", (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> current = m;
            for (int i = 0; i < 10_000; i++) {
                String segment = "a" + i;
                current = current.findOrAdd(segment);
            }
        }, StackOverflowError.class));
    }

    @Test
    void toStringEmptyMap() {
        // An empty KeyMap should produce a non‑null, non‑empty string.
        String result = map.toString();
        assertNotNull(result, "toString() must never return null");
        // The current implementation returns something like "KeyMap(no value) {}".
        assertTrue(result.contains("{}"), "Empty map should contain an empty braces representation");
    }

    @Test
    void toStringWithSingleEntry() {
        // Populate a simple entry
        map.findOrAdd("root").putRootValue("value");
        String result = map.toString();
        assertNotNull(result);
        // The string representation should contain the key path and the stored value
        assertTrue(result.contains("root"), "Result should contain the key \"root\"");
        assertTrue(result.contains("value"), "Result should contain the stored value \"value\"");
    }

    @Test
    void toStringWithNestedEntries() {
        // Build a more complex hierarchy similar to the examples in KeyMapTest
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        String result = map.toString();
        assertNotNull(result);
        // Verify that each distinct segment appears in the string representation
        assertAll("Check that all expected keys are present", () -> assertTrue(result.contains("root"), "Should contain key root"), () -> assertTrue(result.contains("foo"), "Should contain key foo"), () -> assertTrue(result.contains("bar"), "Should contain key bar"), () -> assertTrue(result.contains("*"), "Should contain key *"));
        // Verify that the associated values are also present
        assertAll("Check that all expected values are present", () -> assertTrue(result.contains("bar"), "Should contain value bar"), () -> assertTrue(result.contains("baz"), "Should contain value baz"), () -> assertTrue(result.contains("anything"), "Should contain value anything"));
    }

    @Test
    void toStringDoesNotExposeInternalStateDirectly() {
        // The toString implementation should not leak internal class names or
        // package‑private details. We check that the fully‑qualified class name
        // does not appear in the output.
        map.findOrAdd("a.b").putRootValue("c");
        String result = map.toString();
        assertNotNull(result);
        assertFalse(result.contains(KeyMap.class.getName()), "String representation should not contain the internal class name");
    }

    /**
     * Parameterised test that checks the textual representation of a
     * {@link KeyMap} for a variety of well‑formed structures.
     *
     * @param description short description of the case (used for the test name)
     * @param expected    the exact string we expect from {@code toString()}
     * @param builder     a lambda that mutates {@code map} to create the scenario
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("basicStructureProvider")
    void toStringBasicStructures(String description, String expected, Consumer<KeyMap<String>> builder) {
        // Arrange – build the map according to the scenario
        builder.accept(map);
        // Act
        String actual = map.toString();
        // Assert – the implementation is expected to produce the exact string
        // defined in the test data.
        assertEquals(expected, actual, () -> "Unexpected toString() output for case: " + description);
    }

    /**
     * Parameterised test that verifies the {@code toString()} method throws the
     * expected exception when the internal map is in an illegal state.
     *
     * @param description short description of the case (used for the test name)
     * @param setup       a lambda that corrupts {@code map} in the required way
     * @param expected    the {@link Class} of the exception we expect
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("exceptionScenarioProvider")
    void toStringExceptionScenarios(String description, Consumer<KeyMap<String>> setup, Class<? extends Throwable> expected) {
        // Arrange – corrupt the map as described by the test case.
        setup.accept(map);
        // Act & Assert – the call must throw the expected exception type.
        assertThrows(expected, map::toString, () -> "Expected " + expected.getSimpleName() + " for case: " + description);
    }
}

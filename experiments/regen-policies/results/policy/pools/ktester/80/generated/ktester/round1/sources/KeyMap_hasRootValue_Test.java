package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// allow non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KeyMap_hasRootValue_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation.
        map = null;
    }

//     private static Stream<Arguments> multiplePutScenarios() {
//         return Stream.of(Arguments.of("put \"first\", then \"second\"", (Runnable) () -> {
//             // reset the shared map before the scenario
//             map = new KeyMap<>();
//             map.putRootValue("first");
//             map.putRootValue("second");
//         }), Arguments.of("put null, then non‑null", (Runnable) () -> {
//             map = new KeyMap<>();
//             map.putRootValue(null);
//             map.putRootValue("nonNull");
//         }), Arguments.of("put non‑null, then null", (Runnable) () -> {
//             map = new KeyMap<>();
//             map.putRootValue("value");
//             map.putRootValue(null);
//         }));
//     }

    @Test
    void hasRootValueWhenNoValuePresent() {
        // The map is empty – any query must return false.
        assertFalse(map.hasRootValue("any.path"));
        List<String> iterable = Arrays.asList("any", "path");
        assertFalse(map.hasRootValue(iterable));
    }

    @Test
    void hasRootValueDirectPath() {
        // Add a concrete value at "root.foo".
        map.findOrAdd("root", "foo").putRootValue("bar");
        // The exact path now has a root value.
        assertTrue(map.hasRootValue("root.foo"));
        // A parent node without a value must still be false.
        assertFalse(map.hasRootValue("root"));
        // An unrelated path must be false.
        assertFalse(map.hasRootValue("root.bar"));
    }

    @Test
    void hasRootValueUsingIterable() {
        // Add a value at "a.b.c".
        map.findOrAdd("a", "b", "c").putRootValue("value");
        // Query using an {@link Iterable}.
        List<String> path = Arrays.asList("a", "b", "c");
        assertTrue(map.hasRootValue(path));
        // Different iterable (missing leaf) must be false.
        List<String> missing = Arrays.asList("a", "b");
        assertFalse(map.hasRootValue(missing));
    }

    @Test
    void hasRootValueWithWildcard() {
        // Store a value under a wildcard segment.
        map.findOrAdd("root", "*").putRootValue("wild");
        // Any concrete child under "root" should be considered to have a root value.
        assertTrue(map.hasRootValue("root.foo"));
        assertTrue(map.hasRootValue("root.bar"));
        // The wildcard node itself also reports true.
        assertTrue(map.hasRootValue("root.*"));
        // A completely unrelated path must be false.
        assertFalse(map.hasRootValue("other.path"));
    }

    @Test
    void hasRootValueAfterRemovingRootValue() {
        // Put a value and then remove it.
        map.findOrAdd("x", "y").putRootValue("temp");
        assertTrue(map.hasRootValue("x.y"));
        // removeRootValue returns the previous value; after removal the flag is cleared.
        map.findOrAdd("x", "y").removeRootValue();
        assertFalse(map.hasRootValue("x.y"));
    }

    /**
     * A newly created map must report that it has no root value.
     */
    @Test
    void hasRootValueInitiallyFalse() {
        assertFalse(map.hasRootValue(), "A freshly instantiated KeyMap should not have a root value.");
    }

    /**
     * After putting a non‑null value the flag becomes true.
     */
    @Test
    void hasRootValueTrueAfterPutNonNull() {
        map.putRootValue("someValue");
        assertTrue(map.hasRootValue(), "After putRootValue(non‑null) the map must report a root value.");
    }

    /**
     * Putting a null value is still considered a real value (different from the sentinel).
     */
    @Test
    void hasRootValueTrueAfterPutNull() {
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "putRootValue(null) replaces the sentinel, therefore hasRootValue() should be true.");
    }

    /**
     * removeRootValue() restores the sentinel, making the flag false again.
     */
    @Test
    void hasRootValueFalseAfterRemove() {
        map.putRootValue("temp");
        assertTrue(map.hasRootValue(), "Pre‑condition: value must be present.");
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "After removeRootValue() the sentinel is restored, so hasRootValue() must be false.");
    }

    /**
     * Multiple successive puts (including null) always keep the flag true.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("multiplePutScenarios")
    void hasRootValueTrueAfterMultiplePuts(String description, Runnable actions) {
        // perform the sequence of putRootValue calls
        actions.run();
        assertTrue(map.hasRootValue(), "After the sequence: " + description + " the map must report a root value.");
    }

    /**
     * removeRootValue on a fresh map must be a no‑op and keep the flag false.
     */
    @Test
    void removeRootValueOnFreshMapDoesNothing() {
        // should not throw
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "Calling removeRootValue() on a freshly created map must leave hasRootValue() false.");
    }

    /**
     * After a remove‑then‑put(null) sequence the flag becomes true again.
     */
    @Test
    void hasRootValueTrueAfterRemoveThenPutNull() {
        map.putRootValue("temp");
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "After removal the flag must be false.");
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "Putting null after a removal must set the flag back to true.");
    }

    /**
     * Repeated calls to hasRootValue() are idempotent.
     */
    @Test
    void hasRootValueIdempotentChecks() {
        // No value ever added – should always be false
        for (int i = 0; i < 5; i++) {
            assertFalse(map.hasRootValue(), "Iteration " + i + ": newly created map must stay false.");
        }
        // Add a value once
        map.putRootValue("x");
        for (int i = 0; i < 5; i++) {
            assertTrue(map.hasRootValue(), "Iteration " + i + ": after putRootValue the result must stay true.");
        }
    }
}
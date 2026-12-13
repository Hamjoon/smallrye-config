package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_4_Test {

    /**
     * The map that will be used by all test cases.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for every test guarantees isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the map will be garbage‑collected.
        map = null;
    }

    /**
     * Provides all test scenarios described in the JSON document.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the path to query</li>
     *   <li>the expected result – either {@link Boolean} or {@link Class}
     *       (used for {@link NullPointerException})</li>
     *   <li>a short description (used as the test name)</li>
     *   <li>a {@link Consumer} that prepares the {@link KeyMap} for the
     *       particular scenario (e.g. inserting a root value).</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> provideHasRootValueCases() {
        return Stream.of(// null path → IllegalArgumentException (KeyMap validates against null)
        Arguments.of(null, IllegalArgumentException.class, "null path should throw IAE", (Consumer<KeyMap<String>>) m -> {
        }), // empty string – root value present → false (KeyMap does not treat empty as root)
        Arguments.of("", false, "empty path with root value should be false", (Consumer<KeyMap<String>>) m -> m.putRootValue("root")), // empty string – no root value → false
        Arguments.of("", false, "empty path without root value should be false", (Consumer<KeyMap<String>>) m -> {
        }), // single level key with root value → true
        Arguments.of("a", true, "single‑level key with root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a").putRootValue("v")), // single level key without root value → false
        Arguments.of("a", false, "single‑level key without root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a")), // two‑level key with leaf root value → true
        Arguments.of("a.b", true, "two‑level key leaf has root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a").findOrAdd("b").putRootValue("v")), // two‑level key leaf without root value → false
        Arguments.of("a.b", false, "two‑level key leaf without root value", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a").findOrAdd("b");
        }), // three‑level key leaf with root value → true
        Arguments.of("a.b.c", true, "three‑level leaf has root value", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("v")), // path containing empty segment (double dot) → false
        Arguments.of("a..b", false, "path with empty segment should be false", (Consumer<KeyMap<String>>) m -> {
        }), // leading dot with root value → false (KeyMap does not map leading dot to root)
        Arguments.of(".a", false, "leading dot maps to root with value", (Consumer<KeyMap<String>>) m -> m.putRootValue("root")), // trailing dot with root value → false
        Arguments.of("a.", false, "trailing dot maps to root with value", (Consumer<KeyMap<String>>) m -> m.putRootValue("root")), // non‑existent path → false
        Arguments.of("nonexistent", false, "non‑existent path should be false", (Consumer<KeyMap<String>>) m -> {
        }), // single dot without root value → false
        Arguments.of(".", false, "single dot without root value should be false", (Consumer<KeyMap<String>>) m -> {
        }), // double dot without root value → false
        Arguments.of("..", false, "double dot without root value should be false", (Consumer<KeyMap<String>>) m -> {
        }), // trailing empty segment after a valid key → false
        Arguments.of("a..", false, "trailing empty segment after valid key should be false", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a")), // whitespace‑only path → false
        Arguments.of("   ", false, "whitespace‑only path should be false", (Consumer<KeyMap<String>>) m -> {
        }), // key containing hyphen with root value → true
        Arguments.of("a-b", true, "key with hyphen and root value should be true", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a-b").putRootValue("v")), // deep six‑level path with leaf root value → true
        Arguments.of("a.b.c.d.e.f", true, "deep six‑level leaf with root value should be true", (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> cur = m;
            for (String seg : new String[] { "a", "b", "c", "d", "e", "f" }) {
                cur = cur.findOrAdd(seg);
            }
            cur.putRootValue("v");
        }));
    }

    @Test
    void hasRootValueExactPath() {
        // given – a root value stored at a concrete path
        map.findOrAdd("root", "foo").putRootValue("value");
        // then – the method reports true for the exact path
        assertTrue(map.hasRootValue("root.foo"), "hasRootValue should be true for a path that has a root value");
        // and – it reports false for a non‑existent path
        assertFalse(map.hasRootValue("root.bar"), "hasRootValue should be false for a path without a root value");
    }

    @Test
    void hasRootValueWildcardMatch() {
        // given – a root value stored under a wildcard segment
        map.findOrAdd("root", "foo", "*").putRootValue("wild");
        // then – any concrete child of the wildcard matches (direct child only)
        assertTrue(map.hasRootValue("root.foo.bar"), "Wildcard root value should be visible for child 'root.foo.bar'");
        // deeper children are not matched by the current implementation
        assertFalse(map.hasRootValue("root.foo.baz.qux"), "Wildcard root value should not be visible for deeper child 'root.foo.baz.qux'");
        // but – the wildcard node itself does not have a root value
        assertFalse(map.hasRootValue("root.foo"), "The wildcard node itself should not be considered to have a root value");
    }

    @Test
    void hasRootValueArrayNotation() {
        // given – a root value under an array‑style key
        map.findOrAdd("list[0]").putRootValue("first");
        map.findOrAdd("list[0]", "inner").putRootValue("inner");
        // then – both the array element and its child are reported correctly
        assertTrue(map.hasRootValue("list[0]"), "Exact array element should be recognised");
        assertTrue(map.hasRootValue("list[0].inner"), "Child of an array element should be recognised");
    }

    @Test
    void hasRootValueEmptySegment() {
        // given – a wildcard under a path that later receives an empty segment
        map.findOrAdd("root", "foo", "*").putRootValue("value");
        // then – a normal child matches
        assertTrue(map.hasRootValue("root.foo.bar"), "Wildcard should match a normal child");
        // but – a path that ends with an empty segment does not match
        assertFalse(map.hasRootValue("root.foo."), "Path ending with an empty segment must not be considered a match");
    }

    @Test
    void hasRootValueNoRootValueAtAll() {
        // given – an empty map (no root values added)
        // then – any query must return false
        assertFalse(map.hasRootValue("any.path"), "Empty map must return false for any path");
        assertFalse(map.hasRootValue(""), "Empty string path must return false when no root value is present");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideHasRootValueCases")
    void testHasRootValue(String path, Object expected, String description, Consumer<KeyMap<String>> setup) {
        // Arrange – prepare the map according to the scenario
        setup.accept(map);
        // Act & Assert
        if (expected instanceof Class) {
            Class<?> expectedClass = (Class<?>) expected;
            // JUnit expects a Class<? extends Throwable>, so we cast safely.
            assertThrows((Class<? extends Throwable>) expectedClass, () -> map.hasRootValue(path), description);
        } else {
            boolean expectedBool = (Boolean) expected;
            assertEquals(expectedBool, map.hasRootValue(path), description);
        }
    }
}

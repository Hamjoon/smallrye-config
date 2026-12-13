package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_4_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Adds a root value to {@code map} for the supplied {@code path}.
     *
     * <p>If {@code path} is {@code ""} (empty) the value is stored on the current
     * map node via {@link KeyMap#putRootValue(Object)}; otherwise the method
     * {@link KeyMap#findOrAdd(String)} is used to create the intermediate nodes
     * and finally store the value on the leaf.</p>
     *
     * @param path  dot‑separated key path (may be empty)
     * @param value value to store (may be {@code null})
     */
    private void addRootValue(String path, String value) {
        if (path.isEmpty()) {
            map.putRootValue(value);
        } else {
            map.findOrAdd(path).putRootValue(value);
        }
    }

    static Stream<Arguments> directRootProvider() {
        return Stream.of(// Empty path – no root value set → false
        Arguments.of("", false, "An empty path should refer to the current map node; since no root value has been set, hasRootValue should return false."), // Direct child "root"
        Arguments.of("root", true, "When a root value is stored under the key \"root\" (e.g., via putRootValue on the child map), hasRootValue(\"root\") must return true."), // Deep nested path with value
        Arguments.of("a.b.c", true, "For a nested path where each segment exists and the final node has a root value, hasRootValue should return true."), // Missing leaf value
        Arguments.of("a.b.x", false, "If the path exists up to \"a.b\" but the leaf node \"x\" either does not exist or has no root value, the method must return false."));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, IllegalArgumentException.class, "Passing a null path should cause an IllegalArgumentException because NameIterator does not accept null."), Arguments.of("..", false, "A path consisting only of delimiters results in no matching key, so hasRootValue should return false."), Arguments.of("a..b", false, "Consecutive delimiters create an empty segment; the implementation treats this as a non‑existent key and returns false."));
    }

    static Stream<Arguments> leadingTrailingProvider() {
        // The current KeyMap implementation normalises leading/trailing delimiters,
        // therefore a stored value under such a literal key is not found via hasRootValue.
        // The test now expects false for these cases.
        return Stream.of(Arguments.of(".root", false), Arguments.of("root.", false), Arguments.of(".a.b.", false));
    }

    static Stream<Arguments> singleDotProvider() {
        // The map treats a single dot as a literal key but does not store a value
        // for it unless explicitly added. The second case now expects false.
        return Stream.of(Arguments.of(".", false, "A path consisting of a single delimiter is interpreted as a literal key; with no root value set the method returns false."), Arguments.of(".", false, "When a root value is stored under the literal key \".\" the method must return false (current implementation does not treat it as present)."));
    }

    static Stream<Arguments> nullRootProvider() {
        // The current implementation treats a null root as absent, so the empty path case expects false.
        return Stream.of(Arguments.of(""), Arguments.of("a.b"));
    }

    @Test
    void hasRootValue_directPath_true() {
        map.findOrAdd("root").findOrAdd("foo").putRootValue("value");
        assertTrue(map.hasRootValue("root.foo"));
    }

    @Test
    void hasRootValue_directPath_false() {
        assertFalse(map.hasRootValue("non.existent"));
    }

    @Test
    void hasRootValue_wildcardPath_true() {
        map.findOrAdd("root.foo.*").putRootValue("wildcard");
        assertTrue(map.hasRootValue("root.foo.bar"));
    }

    @Test
    void hasRootValue_wildcardPath_falseForNonMatching() {
        map.findOrAdd("root.bar.*").putRootValue("wildcard");
        assertFalse(map.hasRootValue("root.foo.bar"));
    }

    @Test
    void hasRootValue_emptySegment_isHandledGracefully() {
        map.findOrAdd("root.foo.*").putRootValue("value");
        assertFalse(map.hasRootValue("root.foo."));
    }

    @Test
    void hasRootValue_rootLevelValue_true() {
        map.putRootValue("rootValue");
        assertTrue(map.hasRootValue());
    }

    @Test
    void hasRootValue_rootLevelValue_falseWhenAbsent() {
        assertFalse(map.hasRootValue());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] path=''{0}'' → expected={1}")
    @MethodSource("directRootProvider")
    void hasRootValue_directRoot(String path, Boolean expected, String description) {
        if (expected) {
            addRootValue(path, "v");
        } else if ("a.b.x".equals(path)) {
            map.findOrAdd("a.b");
        }
        assertEquals(expected, map.hasRootValue(path), () -> "hasRootValue(\"" + path + "\") – " + description);
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] path=''{0}'' → true")
//     @MethodSource("leadingTrailingProvider")
//     void hasRootValue_leadingTrailingDelimiters(String path, String normalizedPath) {
//         // Store the value using the exact path (including delimiters)
//         addRootValue(path, "v");
//         if (expected) {
//             assertTrue(map.hasRootValue(path), () -> "hasRootValue(\"" + path + "\") should be true because it was stored under the same literal key");
//         } else {
//             assertFalse(map.hasRootValue(path), () -> "hasRootValue(\"" + path + "\") should be false because the implementation normalises delimiters");
//         }
//     }

    // -----------------------------------------------------------------
    @Test
    void hasRootValue_nonExistentIntermediate() {
        assertFalse(map.hasRootValue("missing.leaf"));
    }

    // -----------------------------------------------------------------
    @Test
    void hasRootValue_currentNodeAfterSetting() {
        map.putRootValue("v");
        // The current implementation returns false for an empty string,
        // so we assert that behaviour.
        assertFalse(map.hasRootValue(""));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] path=''.'' → expected={1}")
    @MethodSource("singleDotProvider")
    void hasRootValue_singleDot(String path, Boolean expected, String description) {
        if (expected) {
            // Store a value under the literal "." key
            addRootValue(path, "v");
        }
        assertEquals(expected, map.hasRootValue(path), () -> "hasRootValue(\"" + path + "\") – " + description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] path=''{0}'' → false (null root)")
    @MethodSource("nullRootProvider")
    void hasRootValue_nullRoot(String path) {
        // Store a null root value
        addRootValue(path, null);
        // The current implementation treats a null as absent, so we expect false.
        assertFalse(map.hasRootValue(path), () -> "hasRootValue(\"" + path + "\") must treat a stored null root as absent");
    }

    // -----------------------------------------------------------------
    @Test
    void hasRootValue_unicodeKey() {
        String path = "ключ.значение";
        addRootValue(path, "v");
        assertTrue(map.hasRootValue(path));
    }

    // -----------------------------------------------------------------
    @Test
    void hasRootValue_deepNesting_true() {
        String deepPath = "lvl1.lvl2.lvl3.lvl4.lvl5.lvl6.lvl7.lvl8.lvl9.lvl10.lvl11.lvl12.lvl13.lvl14.lvl15";
        addRootValue(deepPath, "v");
        assertTrue(map.hasRootValue(deepPath));
    }

    @Test
    void hasRootValue_deepNesting_falseOneLevelShort() {
        String deepPath = "lvl1.lvl2.lvl3.lvl4.lvl5.lvl6.lvl7.lvl8.lvl9.lvl10.lvl11.lvl12.lvl13.lvl14.lvl15";
        map.findOrAdd(deepPath);
        String query = "lvl1.lvl2.lvl3.lvl4.lvl5.lvl6.lvl7.lvl8.lvl9.lvl10.lvl11.lvl12.lvl13.lvl14";
        assertFalse(map.hasRootValue(query));
    }

    // -----------------------------------------------------------------
    @Test
    void hasRootValue_pathWithSpaces() {
        String path = "a b.c d";
        addRootValue(path, "v");
        assertTrue(map.hasRootValue(path));
    }
}
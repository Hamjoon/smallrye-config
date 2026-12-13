package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyMap_hasRootValue_3_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map = null;
    }

    private static Stream<Arguments> existingNodeWithRootValueProvider() {
        return Stream.of(Arguments.of(new NameIterator("config.db"), true));
    }

    private static Stream<Arguments> nonExistingNodeProvider() {
        return Stream.of(// completely missing path
        Arguments.of(new NameIterator("nonexistent"), false), // intermediate segment exists, final segment missing
        Arguments.of(new NameIterator("config.missing.value"), false));
    }

    private static Stream<Arguments> existingNodeWithoutRootValueProvider() {
        return Stream.of(Arguments.of(new NameIterator("config.db"), false), Arguments.of(new NameIterator("config.db.url"), false));
    }

    private static Stream<Arguments> rootNodeWithoutRootValueProvider() {
        // an empty iterator is represented by an empty string
        return Stream.of(Arguments.of(new NameIterator(""), false));
    }

    private static Stream<Arguments> rootNodeWithRootValueProvider() {
        return Stream.of(Arguments.of(new NameIterator(""), true));
    }

    @Test
    void hasRootValue_whenValueExists_returnsTrue() {
        // given
        map.findOrAdd("root.foo").putRootValue("value");
        // when
        NameIterator ni = new NameIterator("root.foo");
        boolean result = map.hasRootValue(ni);
        // then
        assertTrue(result, "hasRootValue should return true when a root value is present");
    }

    @Test
    void hasRootValue_whenValueMissing_returnsFalse() {
        // given – map is empty
        // when
        NameIterator ni = new NameIterator("root.bar");
        boolean result = map.hasRootValue(ni);
        // then
        assertFalse(result, "hasRootValue should return false when no root value is present");
    }

    @Test
    void hasRootValue_withWildcardMatches_returnsTrue() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("wildcardValue");
        // when – a concrete segment matches the wildcard
        NameIterator ni = new NameIterator("root.foo.bar");
        boolean result = map.hasRootValue(ni);
        // then
        assertTrue(result, "hasRootValue should return true for a path that matches a wildcard entry");
    }

    @Test
    void hasRootValue_withWildcardDoesNotMatch_returnsFalse() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("wildcardValue");
        // when – path does not match the wildcard (different prefix)
        NameIterator ni = new NameIterator("root.bar.baz");
        boolean result = map.hasRootValue(ni);
        // then
        assertFalse(result, "hasRootValue should return false when the path does not match any wildcard entry");
    }

    @Test
    void hasRootValue_emptySegment_returnsFalse() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("wildcardValue");
        // when – the path ends with a dot, creating an empty segment
        NameIterator ni = new NameIterator("root.foo.");
        boolean result = map.hasRootValue(ni);
        // then
        assertFalse(result, "hasRootValue should return false for a path containing an empty segment");
    }

    /**
     * Group: existing node with root value.
     * The map contains the node {@code config.db} with a non‑null root value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("existingNodeWithRootValueProvider")
    void hasRootValue_existingNodeWithRootValue(NameIterator ni, boolean expected) {
        // Arrange – create the node and set a root value
        map.findOrAdd("config.db").putRootValue("someValue");
        // Act
        boolean result = map.hasRootValue(ni);
        // Assert
        assertEquals(expected, result, () -> "hasRootValue should return " + expected + " for path " + ni);
    }

    /**
     * Group: non existing node.
     * The map does not contain the requested path (or only a partial prefix).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonExistingNodeProvider")
    void hasRootValue_nonExistingNode(NameIterator ni, boolean expected) {
        // The test data includes one case that needs the intermediate prefix "config".
        // Adding it unconditionally is safe – it does not affect the expected outcome.
        map.findOrAdd("config");
        boolean result = map.hasRootValue(ni);
        assertEquals(expected, result, () -> "hasRootValue should return " + expected + " for non‑existing path " + ni);
    }

    /**
     * Group: existing node without root value.
     * The node exists but no root value has been set (or the leaf node's
     * value is {@code null}).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("existingNodeWithoutRootValueProvider")
    void hasRootValue_existingNodeWithoutRootValue(NameIterator ni, boolean expected) {
        // Create the node(s) but do NOT set a root value
        map.findOrAdd(ni.toString());
        // Act
        boolean result = map.hasRootValue(ni);
        // Assert
        assertEquals(expected, result, () -> "hasRootValue should return " + expected + " for existing node without root value " + ni);
    }

    /**
     * Group: root node without root value.
     * An empty {@link NameIterator} refers to the root map itself.
     */
    @ParameterizedTest(name = "[{index}] empty iterator")
    @MethodSource("rootNodeWithoutRootValueProvider")
    void hasRootValue_rootNodeWithoutRootValue(NameIterator ni, boolean expected) {
        // No root value is set on the map
        boolean result = map.hasRootValue(ni);
        assertEquals(expected, result, () -> "hasRootValue should return " + expected + " for root node without root value");
    }

    /**
     * Group: root node with root value.
     * After calling {@code putRootValue} on the map itself,
     * an empty iterator should report {@code true}.
     */
    @ParameterizedTest(name = "[{index}] empty iterator")
    @MethodSource("rootNodeWithRootValueProvider")
    void hasRootValue_rootNodeWithRootValue(NameIterator ni, boolean expected) {
        // Arrange – set a root value on the map itself
        map.putRootValue("rootValue");
        // Act
        boolean result = map.hasRootValue(ni);
        // Assert
        assertEquals(expected, result, () -> "hasRootValue should return " + expected + " for root node with root value");
    }

    /**
     * Group: null NameIterator.
     * Passing {@code null} must result in a {@link NullPointerException}.
     */
    @Test
    void hasRootValue_nullNameIterator_throwsNPE() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> map.hasRootValue((NameIterator) null), "hasRootValue should throw NullPointerException when the NameIterator argument is null");
    }
}

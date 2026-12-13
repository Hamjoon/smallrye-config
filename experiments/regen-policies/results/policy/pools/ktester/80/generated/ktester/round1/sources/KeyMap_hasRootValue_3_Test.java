package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_3_Test {

    /**
     * The map used in the tests.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for every test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        map = null;
    }

    /**
     * Provides the four basic scenarios.
     */
    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// Path "a.b" exists and leaf has a root value → true
        Arguments.of("a.b", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a", "b").putRootValue("leafValue"), true), // Path "a.b" exists but leaf has no root value → false
        Arguments.of("a.b", // no putRootValue
        (Consumer<KeyMap<String>>) m -> m.findOrAdd("a", "b"), false), // Non‑existent path → false
        Arguments.of("nonexistent", (Consumer<KeyMap<String>>) m -> {
        }, // map stays empty
        false), // Empty iterator (root) with a root value set → true
        Arguments.of("", (Consumer<KeyMap<String>>) m -> m.putRootValue("rootValue"), true));
    }

    /**
     * Provides the additional edge‑case scenarios.
     */
    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// Null NameIterator is handled in the exception group – not here.
        // Empty iterator referring to root with **no** root value → false
        Arguments.of("", (Consumer<KeyMap<String>>) m -> {
        }, // deliberately leave root without a value
        false), // Path "a" exists but leaf has no root value → false
        Arguments.of("a", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a"), false), // Deep path "a.b.c" exists and leaf has a root value → true
        Arguments.of("a.b.c", (Consumer<KeyMap<String>>) m -> m.findOrAdd("a", "b", "c").putRootValue("deepValue"), true), // Path "a.b.c.d" traverses existing nodes but final leaf does not exist → false
        Arguments.of("a.b.c.d", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a", "b", "c");
        }, // create up to "a.b.c" but no leaf "d"
        false), // Path with empty segment "a..b" cannot be resolved → false
        Arguments.of("a..b", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a", "", "b");
        }, // Even if we add nodes, the empty segment prevents a proper match
        false));
    }

    /**
     * Provides scenarios that are expected to throw an exception.
     */
    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Passing a null NameIterator should raise NPE
        Arguments.of(null, NullPointerException.class), // NameIterator constructed with a null underlying string – also NPE when used
        Arguments.of(new NameIterator(null), NullPointerException.class));
    }

    @Test
    void hasRootValue_whenExactPathExists_returnsTrue() {
        // given
        // path "root.foo"
        map.findOrAdd("root", "foo").putRootValue("bar");
        // when
        boolean result = map.hasRootValue(new NameIterator("root.foo"));
        // then
        assertTrue(result, "hasRootValue should be true for an existing root value");
    }

    @Test
    void hasRootValue_whenPathDoesNotExist_returnsFalse() {
        // given – map is empty, no values added
        // when
        boolean result = map.hasRootValue(new NameIterator("non.existent.path"));
        // then
        assertFalse(result, "hasRootValue should be false when the path does not exist");
    }

    @Test
    void hasRootValue_withWildcardMatchesExistingValue_returnsTrue() {
        // given
        // The wildcard entry will match any segment after "root.foo."
        map.findOrAdd("root", "foo", "*").putRootValue("wildcardValue");
        // when – a concrete segment that matches the wildcard is queried
        boolean result = map.hasRootValue(new NameIterator("root.foo.bar"));
        // then
        assertTrue(result, "Wildcard entries should cause hasRootValue to return true for matching paths");
    }

    @Test
    void hasRootValue_withWildcardDoesNotMatchWhenNoValueSet_returnsFalse() {
        // given
        // Wildcard node exists but no root value attached to it.
        // no putRootValue call
        map.findOrAdd("root", "foo", "*");
        // when
        boolean result = map.hasRootValue(new NameIterator("root.foo.bar"));
        // then
        assertFalse(result, "Wildcard node without a root value should not make hasRootValue true");
    }

    @Test
    void hasRootValue_emptySegment_isHandledCorrectly() {
        // given
        map.findOrAdd("root", "foo", "*").putRootValue("value");
        // when – path ends with a dot (empty segment)
        boolean result = map.hasRootValue(new NameIterator("root.foo."));
        // then
        assertFalse(result, "An empty segment should not be considered a valid root value location");
    }

    @Test
    void hasRootValue_rootValueOnParentDoesNotPropagateToChildren() {
        // given
        // Set a root value on "root.foo" but not on deeper nodes.
        map.findOrAdd("root", "foo").putRootValue("parentValue");
        // when – querying a deeper path that does not have its own root value
        boolean result = map.hasRootValue(new NameIterator("root.foo.bar"));
        // then
        assertFalse(result, "Root value on a parent node must not affect hasRootValue for a child path");
    }

    @Test
    void hasRootValue_usingStringConvenienceMethod_behavesSameAsNameIterator() {
        // given
        map.findOrAdd("a", "b", "c").putRootValue("val");
        // when – using the public overload that creates a NameIterator internally
        // this overload delegates to NameIterator
        boolean result = map.hasRootValue("a.b.c");
        // then
        assertTrue(result, "Convenience overload should produce the same result as the NameIterator version");
    }

    /**
     * Group: hasRootValue(NameIterator) tests
     *
     * <p>Covers the four basic scenarios described in the first JSON group:
     * <ul>
     *   <li>Existing leaf with a root value → {@code true}</li>
     *   <li>Existing leaf without a root value → {@code false}</li>
     *   <li>Non‑existent path → {@code false}</li>
     *   <li>Empty iterator referring to the root map (root has a value) → {@code true}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] path=''{0}'' expected={2}")
    @MethodSource("basicScenariosProvider")
    void hasRootValue_basicScenarios(String path, Consumer<KeyMap<String>> mapSetup, boolean expected) {
        // Arrange – apply the specific map configuration for the case
        mapSetup.accept(map);
        // Act
        boolean result = map.hasRootValue(new NameIterator(path));
        // Assert
        assertEquals(expected, result, () -> "hasRootValue for path '" + path + "' should be " + expected);
    }

    /**
     * Group: hasRootValue(NameIterator) additional tests
     *
     * <p>These tests exercise more subtle behaviours such as handling of empty
     * segments, deep paths, and the absence of a root value on the map itself.</p>
     */
    @ParameterizedTest(name = "[{index}] path=''{0}'' expected={2}")
    @MethodSource("additionalScenariosProvider")
    void hasRootValue_additionalScenarios(String path, Consumer<KeyMap<String>> mapSetup, boolean expected) {
        // Arrange
        mapSetup.accept(map);
        // Act
        boolean result = map.hasRootValue(new NameIterator(path));
        // Assert
        assertEquals(expected, result, () -> "hasRootValue for path '" + path + "' should be " + expected);
    }

    /**
     * Group: hasRootValue(NameIterator) exception edge cases
     *
     * <p>Verifies that passing {@code null} as the {@link NameIterator}
     * argument results in a {@link NullPointerException}.</p>
     */
    @ParameterizedTest(name = "[{index}] null NameIterator → expect {1}")
    @MethodSource("exceptionScenariosProvider")
    void hasRootValue_exceptionScenarios(NameIterator ni, Class<? extends Throwable> expectedException) {
        // No special map configuration required for these cases.
        assertThrows(expectedException, () -> map.hasRootValue(ni), () -> "hasRootValue should throw " + expectedException.getSimpleName() + " when called with " + ni);
    }
}

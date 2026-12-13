package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeyMap_getAny_Test {

    // the map under test
    private KeyMap<String> map;

    // a child map that will be stored as the "any" node
    private KeyMap<String> anyChild;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
        anyChild = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the pattern clear.
        map = null;
        anyChild = null;
    }

    private static Stream<Arguments> initialStateProvider() {
        // Group: getAny_initial
        KeyMap<String> emptyMap = new KeyMap<>();
        // Group: getAny_afterPutAny
        KeyMap<String> mapWithAny = new KeyMap<>();
        KeyMap<String> child = new KeyMap<>();
        mapWithAny.putAny(child);
        // Group: getAny_putAnyIfAbsent_whenAnyNull
        KeyMap<String> mapWithIfAbsent = new KeyMap<>();
        KeyMap<String> childIfAbsent = new KeyMap<>();
        mapWithIfAbsent.putAnyIfAbsent(childIfAbsent);
        return Stream.of(
                Arguments.of("A newly created KeyMap should have its `any` field unset, therefore `getAny()` must return null.", emptyMap, null),
                Arguments.of("After calling `putAny(child)` getAny() must return the same instance.", mapWithAny, child),
                Arguments.of("When `any` is null, `putAnyIfAbsent(child)` should store the supplied child.", mapWithIfAbsent, childIfAbsent)
        );
    }

    @Test
    void getAnyReturnsNullWhenNotSet() {
        // The map has never had an "any" child attached.
        assertNull(map.getAny(), "getAny() should return null when no any node has been defined");
    }

    @Test
    void getAnyReturnsChildAddedViaPutAny() {
        // Attach a child using the public API.
        map.putAny(anyChild);
        // Verify that the same instance is returned.
        assertSame(anyChild, map.getAny(), "getAny() should return the same instance that was added via putAny()");
    }

    @Test
    void getAnyReturnsChildAddedViaPutAnyIfAbsentWhenAbsent() {
        // The map does not yet have an any node, so putAnyIfAbsent should store the supplied one.
        map.putAnyIfAbsent(anyChild);
        assertSame(anyChild, map.getAny(), "putAnyIfAbsent should store the supplied any node when absent");
    }

    @Test
    void putAnyIfAbsentDoesNotOverwriteExistingAny() {
        // First, set an any node.
        KeyMap<String> firstAny = new KeyMap<>();
        map.putAny(firstAny);
        // Now attempt to replace it with a different instance.
        KeyMap<String> secondAny = new KeyMap<>();
        map.putAnyIfAbsent(secondAny);
        // The original instance must remain unchanged.
        assertSame(firstAny, map.getAny(), "putAnyIfAbsent must not overwrite an existing any node");
        assertNotSame(secondAny, map.getAny(), "The second any node should not have been stored");
    }

    @Test
    void getAnyAfterMultiplePutAnyCallsReturnsLastInserted() {
        // putAny replaces the current any node with the new one (as per HashMap semantics).
        KeyMap<String> first = new KeyMap<>();
        KeyMap<String> second = new KeyMap<>();
        map.putAny(first);
        assertSame(first, map.getAny(), "First putAny should be visible via getAny()");
        map.putAny(second);
        assertSame(second, map.getAny(), "Subsequent putAny should replace the previous any node");
    }

    @Test
    void putAnyNullClearsAnyNode() {
        // Initialise an any node first.
        map.putAny(anyChild);
        assertNotNull(map.getAny(), "Pre‑condition: any node must be present before clearing");
        // Passing null should clear the any field.
        map.putAny(null);
        assertNull(map.getAny(), "Calling putAny(null) must clear the any node, therefore getAny() should return null");
    }

    @Test
    void getAnyReferenceIsLiveAndMutable() {
        // Store a child map via putAny.
        map.putAny(anyChild);
        assertSame(anyChild, map.getAny(), "Pre‑condition: getAny() must return the stored child");
        // Mutate the child map.
        KeyMap<String> grandChild = new KeyMap<>();
        anyChild.put("grand", grandChild);
        // Verify that the mutation is visible through the reference returned by getAny().
        KeyMap<String> retrieved = map.getAny();
        assertNotNull(retrieved, "Retrieved any node must not be null");
        assertSame(grandChild, retrieved.get("grand"), "Mutations on the child map must be reflected when accessed via getAny()");
    }

    /* -------------------------------------------------------------
     *  Parameterised test for the first three groups (optional illustration)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => description=''{0}''")
    @MethodSource("initialStateProvider")
    void parameterisedInitialState(String description, KeyMap<String> prepopulatedMap, KeyMap<String> expectedAny) {
        // The map passed in is already the one under test.
        assertSame(expectedAny, prepopulatedMap.getAny(), description);
    }
}
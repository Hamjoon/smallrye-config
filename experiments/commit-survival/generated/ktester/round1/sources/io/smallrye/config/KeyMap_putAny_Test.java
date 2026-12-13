package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyMap_putAny_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh root map for each test
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        root = null;
    }

    private static Stream<Arguments> putAnyScenarios() {
        KeyMap<String> mapA = new KeyMap<>();
        mapA.putRootValue("A");
        KeyMap<String> mapB = new KeyMap<>();
        mapB.putRootValue("B");
        KeyMap<String> mapC = new KeyMap<>();
        mapC.putRootValue("C");
        return Stream.of(Arguments.of("null into null any", null, null, null, null), Arguments.of("non‑null into null any", null, mapA, null, mapA), Arguments.of("replace existing any with another map", mapA, mapB, mapA, mapB), Arguments.of("clear existing any with null", mapA, null, mapA, null), Arguments.of("put same instance again", mapC, mapC, mapC, mapC));
    }

//     private static Stream<Arguments> putAnyScenarios() {
//         KeyMap<String> mapA = new KeyMap<>();
//         mapA.putRootValue("A");
//         KeyMap<String> mapB = new KeyMap<>();
//         mapB.putRootValue("B");
//         KeyMap<String> mapC = new KeyMap<>();
//         mapC.putRootValue("C");
//         return Stream.of(Arguments.of("null into null any", null, null, null, null), Arguments.of("non‑null into null any", null, mapA, null, mapA), Arguments.of("replace existing any with another map", mapA, mapB, mapA, mapB), Arguments.of("clear existing any with null", mapA, null, mapA, null), Arguments.of("put same instance again", mapC, mapC, mapC, mapC));
//     }

    @Test
    void putAnyReplacesExistingAnyAndReturnsOld() {
        // Arrange: create two distinct "any" maps
        KeyMap<String> any1 = new KeyMap<>();
        any1.putRootValue("first");
        KeyMap<String> any2 = new KeyMap<>();
        any2.putRootValue("second");
        // Act: first insertion – should return null because there was no previous any
        KeyMap<String> oldAnyFirst = root.putAny(any1);
        assertNull(oldAnyFirst, "First putAny should return null when no previous any is set");
        assertSame(any1, root.getAny(), "Root's any should now be the first map");
        // Act: second insertion – should return the previously set any (any1)
        KeyMap<String> oldAnySecond = root.putAny(any2);
        assertSame(any1, oldAnySecond, "Second putAny should return the previously stored any");
        assertSame(any2, root.getAny(), "Root's any should now be the second map");
    }

    @Test
    void putAnySelfReferenceIsHandledGracefully() {
        // Arrange: root currently has no any
        assertNull(root.getAny(), "Initially root.any should be null");
        // Act: put root itself as its any (self‑reference)
        KeyMap<String> returned = root.putAny(root);
        // Assert: the method returns the previous any (null) and now root.getAny() is the same instance
        assertNull(returned, "When putting self as any, the previous any should be null");
        assertSame(root, root.getAny(), "Root's any should be a reference to itself");
        // Ensure that calling getAny again still returns the same instance (no stack overflow)
        assertSame(root, root.getAny(), "Repeated getAny should consistently return the self reference");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("putAnyScenarios")
    void putAny_variousScenarios(String description, KeyMap<String> initialAny, KeyMap<String> argumentAny, KeyMap<String> expectedReturn, KeyMap<String> expectedAnyAfter) {
        if (initialAny != null) {
            root.putAny(initialAny);
        }
        KeyMap<String> actualReturn = root.putAny(argumentAny);
        assertSame(expectedReturn, actualReturn, () -> "Returned map does not match expectation for scenario: " + description);
        assertSame(expectedAnyAfter, root.getAny(), () -> "Root.any state does not match expectation for scenario: " + description);
    }
}
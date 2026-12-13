package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class KeyMap_putAny_Test {

    private KeyMap<String> root;

    private KeyMap<String> anyMap;

    private KeyMap<String> otherAny;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map hierarchy for each test
        root = new KeyMap<>();
        anyMap = new KeyMap<>();
        otherAny = new KeyMap<>();
        // Populate the "any" maps with a simple value so we can verify later that they are used
        anyMap.findOrAdd("wildcard").putRootValue("anyValue");
        otherAny.findOrAdd("wildcard").putRootValue("otherAnyValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy
        root = null;
        anyMap = null;
        otherAny = null;
    }

    /**
     * Provides arguments for {@link #testPutAnyBehavior(String, KeyMap, boolean, KeyMap, KeyMap, boolean, KeyMap)}.
     *
     * Each {@code Arguments} entry encodes:
     * <ul>
     *   <li>description – for readable test names</li>
     *   <li>anyToPut – the map (or {@code null}) passed to {@code putAny}</li>
     *   <li>preSetAny – whether the root already has an {@code any} before the call</li>
     *   <li>preAny – the existing any map (ignored when {@code preSetAny} is {@code false})</li>
     *   <li>expectedReturned – the map that {@code putAny} should return (may be {@code null})</li>
     *   <li>expectGetAnyNull – whether {@code getAny()} is expected to be {@code null}</li>
     *   <li>expectedGetAny – the reference that {@code getAny()} should return when not {@code null}</li>
     * </ul>
     */
    private static Stream<Arguments> providePutAnyBehaviorCases() {
        // case 1 – no previous any, put non‑null
        KeyMap<String> newAny1 = new KeyMap<>();
        // case 2 – replace existing any
        KeyMap<String> existingAny = new KeyMap<>();
        KeyMap<String> newAny2 = new KeyMap<>();
        // case 3 – put null when an any exists
        KeyMap<String> existingAnyForNull = new KeyMap<>();
        // case 4 – put null when no any exists
        // case 5 – put the same instance again
        KeyMap<String> sameInstance = new KeyMap<>();
        return Stream.of(// 1) No previous any, put a new map -> returns null, getAny() returns the new map
        Arguments.of("Put non‑null any when none existed", newAny1, false, null, null, false, newAny1), // 2) Existing any replaced by a new map -> returns old, getAny() returns new
        Arguments.of("Replace existing any with a different map", newAny2, true, existingAny, existingAny, false, newAny2), // 3) Put null when an any is present -> returns old, getAny() becomes null
        Arguments.of("Put null any when an any is already set", null, true, existingAnyForNull, existingAnyForNull, true, null), // 4) Put null when no any is present -> returns null, getAny() stays null
        Arguments.of("Put null any when no any is set", null, false, null, null, true, null), // 5) Put the same instance that is already stored -> returns same, getAny() unchanged
        Arguments.of("Put the same any instance again", sameInstance, true, sameInstance, sameInstance, false, sameInstance));
    }

    @Test
    void putAnyWhenNoPreviousAny() {
        // Act: putAny on a map that has no previous "any" entry
        KeyMap<String> previous = root.putAny(anyMap);
        // Assert: previous should be null and the new any should be stored
        assertNull(previous, "Expected null because there was no previous any");
        // The any map should now be used for wildcard look‑ups
        assertEquals("anyValue", root.findRootValue("someKey.wildcard"));
    }

    @Test
    void putAnyReplacesExistingAnyAndReturnsOld() {
        // Arrange: first set an any map
        root.putAny(anyMap);
        // Act: replace it with a different any map
        KeyMap<String> returned = root.putAny(otherAny);
        // Assert: the returned map is the original anyMap
        assertSame(anyMap, returned, "putAny should return the previously stored any map");
        // The new any map should be used for subsequent wildcard look‑ups
        assertEquals("otherAnyValue", root.findRootValue("someKey.wildcard"));
        // The old any map should no longer be consulted
        assertNotEquals("anyValue", root.findRootValue("someKey.wildcard"));
    }

    @Test
    void putAnyDoesNotAffectExistingNonWildcardEntries() {
        // Arrange: add a concrete entry and an any map
        root.findOrAdd("concrete").putRootValue("concreteValue");
        root.putAny(anyMap);
        // Act: replace the any map
        root.putAny(otherAny);
        // Assert: concrete entry is still reachable and unchanged
        assertEquals("concreteValue", root.findRootValue("concrete"));
        // Wildcard lookup now uses the new any map
        assertEquals("otherAnyValue", root.findRootValue("concrete.wildcard"));
    }

    @Test
    void putAnyCanBeCalledMultipleTimesWithSameReference() {
        // Arrange: set the same any map twice
        root.putAny(anyMap);
        // Act: put the same reference again
        KeyMap<String> returned = root.putAny(anyMap);
        // Assert: the method returns the same map (the previous any) and the internal state stays the same
        assertSame(anyMap, returned, "Returned any should be the same instance that was previously stored");
        assertEquals("anyValue", root.findRootValue("anyKey.wildcard"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providePutAnyBehaviorCases")
    void testPutAnyBehavior(String description, KeyMap<String> anyToPut, boolean preSetAny, KeyMap<String> preAny, KeyMap<String> expectedReturned, boolean expectGetAnyNull, KeyMap<String> expectedGetAny) {
        // Arrange: optionally set an existing any before the call
        if (preSetAny) {
            root.putAny(preAny);
        }
        // Act: invoke putAny with the supplied argument
        KeyMap<String> actualReturned = root.putAny(anyToPut);
        // Assert: the method returns the expected reference (null or the previous any)
        assertSame(expectedReturned, actualReturned, () -> "Returned any does not match expectation for case: " + description);
        // Assert: getAny() reflects the new state
        if (expectGetAnyNull) {
            assertNull(root.getAny(), () -> "Expected getAny() to be null after case: " + description);
        } else {
            assertSame(expectedGetAny, root.getAny(), () -> "getAny() reference mismatch after case: " + description);
        }
    }

    @Test
    void putAnySelfReferenceWhenNoPreviousAny() {
        // Act: store a self‑reference as the any map
        KeyMap<String> returned = root.putAny(root);
        // Assert: there was no previous any, so null is returned
        assertNull(returned, "Expected null because there was no previous any");
        // The any field should now point to the same instance (self)
        assertSame(root, root.getAny(), "getAny() should return the same instance as the calling map");
    }

    @Test
    void putAnySelfReferenceWhenPreviousAnyExists() {
        // Arrange: set a different any map first
        root.putAny(anyMap);
        // Act: replace it with a self‑reference
        KeyMap<String> returned = root.putAny(root);
        // Assert: the old any map is returned
        assertSame(anyMap, returned, "Expected the previously set any map to be returned");
        // The any field should now point to the root itself
        assertSame(root, root.getAny(), "After self‑reference, getAny() must return the calling map");
    }
}

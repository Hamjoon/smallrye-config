package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAnyIfAbsent_Test {

    // the map under test
    private KeyMap<String> map;

    // a dummy "any" map to be inserted
    private KeyMap<String> anyMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        map = new KeyMap<>();
        anyMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the fields will be GC‑ed.
        map = null;
        anyMap = null;
    }

    /**
     * Provides combinations of initial state (existing any or none) and
     * argument supplied to {@code putAnyIfAbsent}.
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1️⃣ no existing any, non‑null argument
        Arguments.of(null, new KeyMap<String>(), null), // 2️⃣ existing any, non‑null argument (different instance)
        Arguments.of(new KeyMap<String>(), new KeyMap<String>(), "previousAny"), // 3️⃣ no existing any, null argument
        Arguments.of(null, null, null), // 4️⃣ existing any, null argument
        Arguments.of(new KeyMap<String>(), null, "previousAny"));
    }

    @Test
    void putAnyIfAbsentShouldStoreWhenAbsent() {
        // GIVEN – a map with no "any" entry (the default state)
        assertNull(map.getAny(), "Pre‑condition: any must be null");
        // WHEN – we put a new any map
        KeyMap<String> returned = map.putAnyIfAbsent(anyMap);
        // THEN – the method returns null (because there was no previous any)
        assertNull(returned, "Should return null when no previous any existed");
        // AND – the any field is now the map we supplied
        assertSame(anyMap, map.getAny(), "The any field must reference the supplied map");
    }

    @Test
    void putAnyIfAbsentShouldNotReplaceExistingAny() {
        // GIVEN – a map that already has an any entry
        KeyMap<String> firstAny = new KeyMap<>();
        map.putAnyIfAbsent(firstAny);
        assertSame(firstAny, map.getAny(), "Setup: first any must be stored");
        // AND – a second distinct any map
        KeyMap<String> secondAny = new KeyMap<>();
        // WHEN – we attempt to put the second any
        KeyMap<String> returned = map.putAnyIfAbsent(secondAny);
        // THEN – the method returns the original any (not null)
        assertSame(firstAny, returned, "Should return the existing any map");
        // AND – the stored any is unchanged
        assertSame(firstAny, map.getAny(), "The stored any must remain the first map");
        // AND – the second map was not inserted
        assertNotSame(secondAny, map.getAny(), "The second map must not replace the first");
    }

    @Test
    void putAnyIfAbsentDoesNotAffectNormalEntries() {
        // GIVEN – a regular key/value entry
        map.findOrAdd("root").putRootValue("value");
        // AND – an any map is added
        map.putAnyIfAbsent(anyMap);
        // WHEN – we retrieve the regular entry
        String retrieved = map.findRootValue("root");
        // THEN – the regular entry is still present and unchanged
        assertEquals("value", retrieved, "Regular entries must remain unaffected");
    }

    @ParameterizedTest(name = "[{index}] initialAny={0}, suppliedAny={1}")
    @MethodSource("branchCoverageProvider")
    void putAnyIfAbsentBranchCoverage(KeyMap<String> initialAny, KeyMap<String> suppliedAny, String expectedReturnTag) {
        // ----- SETUP -----
        if (initialAny != null) {
            map.putAnyIfAbsent(initialAny);
            assertSame(initialAny, map.getAny(), "Pre‑condition: map must contain the initial any");
        } else {
            assertNull(map.getAny(), "Pre‑condition: map must have no any");
        }
        // ----- EXECUTION -----
        KeyMap<String> returned = map.putAnyIfAbsent(suppliedAny);
        // ----- VERIFICATION -----
        if (initialAny == null) {
            // No previous any – method should return null
            assertNull(returned, "When there was no previous any, the method must return null");
            // The stored any should be exactly the supplied instance (even if it is null)
            assertSame(suppliedAny, map.getAny(), "When there was no previous any, the stored any must be the supplied instance");
        } else {
            // There was a previous any – method must return that instance
            assertSame(initialAny, returned, "When an any already existed, the method must return the original any");
            // The stored any must stay unchanged
            assertSame(initialAny, map.getAny(), "The existing any must not be replaced by the new argument");
        }
    }

    @Test
    void putAnyIfAbsentSameInstanceShouldReturnItselfAndLeaveMapUntouched() {
        // GIVEN – map already contains an any entry
        KeyMap<String> existingAny = new KeyMap<>();
        map.putAnyIfAbsent(existingAny);
        // regular entry to verify later
        map.findOrAdd("alpha").putRootValue("A");
        // WHEN – we call with the *same* instance again
        KeyMap<String> returned = map.putAnyIfAbsent(existingAny);
        // THEN – the same instance is returned and the map is unchanged
        assertSame(existingAny, returned, "Returning the same instance when supplied again");
        assertSame(existingAny, map.getAny(), "Stored any must remain the same instance");
        assertEquals("A", map.findRootValue("alpha"), "Other regular entries must stay unchanged");
    }

    @Test
    void putAnyIfAbsentDifferentInstanceShouldReturnPreviousAndNotReplace() {
        // GIVEN – map already contains an any entry
        KeyMap<String> previousAny = new KeyMap<>();
        map.putAnyIfAbsent(previousAny);
        // regular entry to verify later
        map.findOrAdd("beta").putRootValue("B");
        // AND – a different any map
        KeyMap<String> differentAny = new KeyMap<>();
        // WHEN – we attempt to put the different any
        KeyMap<String> returned = map.putAnyIfAbsent(differentAny);
        // THEN – the previous any is returned and remains stored
        assertSame(previousAny, returned, "Should return the previously stored any");
        assertSame(previousAny, map.getAny(), "Stored any must not be replaced");
        assertEquals("B", map.findRootValue("beta"), "Other regular entries must stay unchanged");
    }

    @Test
    void putAnyIfAbsentStoresAnyWithChildrenPreservingStructure() {
        // GIVEN – an any map that already has child mappings
        KeyMap<String> anyWithChildren = new KeyMap<>();
        anyWithChildren.findOrAdd("child1").putRootValue("c1");
        anyWithChildren.findOrAdd("child2").putRootValue("c2");
        // WHEN – we store it as the any entry
        KeyMap<String> returned = map.putAnyIfAbsent(anyWithChildren);
        // THEN – method returns null (no previous any) and the exact instance is stored
        assertNull(returned, "When no previous any existed, return must be null");
        assertSame(anyWithChildren, map.getAny(), "Stored any must be the exact instance supplied");
        // AND – the child structure inside the stored any is intact
        assertEquals("c1", map.getAny().findRootValue("child1"));
        assertEquals("c2", map.getAny().findRootValue("child2"));
    }

    @Test
    void putAnyIfAbsentRepeatedNullCallsAlwaysReturnExistingAny() {
        // GIVEN – an any entry already present
        KeyMap<String> existingAny = new KeyMap<>();
        map.putAnyIfAbsent(existingAny);
        // WHEN – we invoke putAnyIfAbsent repeatedly with null
        for (int i = 0; i < 3; i++) {
            KeyMap<String> returned = map.putAnyIfAbsent(null);
            // THEN – each call returns the original any and does not modify the state
            assertSame(existingAny, returned, "Repeated null calls must return the same existing any");
            assertSame(existingAny, map.getAny(), "Stored any must stay unchanged after null call");
        }
    }

    @Test
    void putAnyIfAbsentWhenRegularEntriesExistStoresAnyWithoutAffectingThem() {
        // GIVEN – map already has regular key‑to‑KeyMap mappings
        map.findOrAdd("foo").putRootValue("fooVal");
        map.findOrAdd("bar").putRootValue("barVal");
        // WHEN – we add a non‑null any entry (no any existed before)
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> returned = map.putAnyIfAbsent(newAny);
        // THEN – method returns null and the any is stored
        assertNull(returned, "When no previous any existed, return must be null");
        assertSame(newAny, map.getAny(), "Stored any must be the supplied instance");
        // AND – the previously existing regular entries are untouched
        assertEquals("fooVal", map.findRootValue("foo"));
        assertEquals("barVal", map.findRootValue("bar"));
    }
}
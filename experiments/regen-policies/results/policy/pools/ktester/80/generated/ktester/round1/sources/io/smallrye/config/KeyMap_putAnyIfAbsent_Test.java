package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAnyIfAbsent_Test {

    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh root map for each test to avoid cross‑test contamination.
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop reference – helps the GC in long test suites.
        root = null;
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// null argument, no previous any
        Arguments.of(true, false), // non‑null argument, no previous any
        Arguments.of(false, false), // null argument, previous any present
        Arguments.of(true, true), // non‑null argument, previous any present
        Arguments.of(false, true));
    }

    @Test
    void putAnyIfAbsentWhenAbsentReturnsNullAndSetsAny() {
        // GIVEN a fresh root map and a candidate "any" map
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyValue");
        // WHEN the any map is put if absent
        KeyMap<String> result = root.putAnyIfAbsent(any);
        // THEN the method returns null (no previous any) and the root now returns the supplied any
        assertNull(result, "Expected null because there was no previous any entry");
        assertSame(any, root.getAny(), "The any map should be stored in the root");
    }

    @Test
    void putAnyIfAbsentWhenAlreadyPresentReturnsExistingAndDoesNotReplace() {
        // GIVEN a root map that already has an any entry
        KeyMap<String> firstAny = new KeyMap<>();
        firstAny.putRootValue("first");
        root.putAnyIfAbsent(firstAny);
        // AND a second candidate any map
        KeyMap<String> secondAny = new KeyMap<>();
        secondAny.putRootValue("second");
        // WHEN we attempt to put the second any map
        KeyMap<String> returned = root.putAnyIfAbsent(secondAny);
        // THEN the method returns the original any map and the stored any is unchanged
        assertSame(firstAny, returned, "Should return the previously stored any map");
        assertSame(firstAny, root.getAny(), "The stored any map must remain the first one");
        // ALSO ensure the second map was not added anywhere in the hierarchy
        assertNull(root.findRootValue("second"), "Second any map should not be reachable via findRootValue");
    }

    @Test
    void putAnyIfAbsentDoesNotAffectOtherEntries() {
        // GIVEN a root map with a regular key/value entry
        root.findOrAdd("root", "foo").putRootValue("bar");
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyValue");
        // WHEN we put the any map
        root.putAnyIfAbsent(any);
        // THEN the previously stored regular entry is still retrievable
        assertEquals("bar", root.findRootValue("root.foo"), "Existing regular entries must stay intact after putAnyIfAbsent");
        // AND the any map is correctly stored
        assertSame(any, root.getAny(), "Any map should be stored alongside regular entries");
    }

    @Test
    void putAnyIfAbsentWithNullWhenAbsentReturnsNullAndKeepsAnyNull() {
        // GIVEN a fresh root map with no any child
        assertNull(root.getAny(), "Pre‑condition: any must be null");
        // WHEN we call putAnyIfAbsent with null
        KeyMap<String> result = root.putAnyIfAbsent(null);
        // THEN the method returns null and the any field stays null
        assertNull(result, "Result should be null when argument is null and no any is present");
        assertNull(root.getAny(), "Any field must remain null after passing null");
    }

    @Test
    void putAnyIfAbsentWithNullWhenAlreadyPresentReturnsExistingAndDoesNotReplace() {
        // GIVEN a root map that already contains an any child
        KeyMap<String> existingAny = new KeyMap<>();
        existingAny.putRootValue("present");
        root.putAnyIfAbsent(existingAny);
        // WHEN we call putAnyIfAbsent with null
        KeyMap<String> result = root.putAnyIfAbsent(null);
        // THEN the previously stored any is returned and unchanged
        assertSame(existingAny, result, "Should return the existing any map");
        assertSame(existingAny, root.getAny(), "Existing any map must stay unchanged");
    }

    @Test
    void putAnyIfAbsentWithSameInstanceReturnsExistingAndDoesNotReplace() {
        // GIVEN a root map with an any child already stored
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("value");
        root.putAnyIfAbsent(any);
        // WHEN we call putAnyIfAbsent with the *same* instance again
        KeyMap<String> result = root.putAnyIfAbsent(any);
        // THEN the method returns the same instance and does not replace anything
        assertSame(any, result, "Method should return the same instance that is already stored");
        assertSame(any, root.getAny(), "Stored any must still be the original instance");
    }

    @Test
    void putAnyIfAbsentSelfReferenceWhenAbsentStoresSelfAndReturnsNull() {
        // GIVEN a fresh root map with no any child
        assertNull(root.getAny());
        // WHEN we store the root map itself as the any child
        KeyMap<String> result = root.putAnyIfAbsent(root);
        // THEN the method returns null (no previous any) and getAny() returns the same instance
        assertNull(result, "Expected null because there was no previous any entry");
        assertSame(root, root.getAny(), "The any field should now reference the root itself");
    }

    @Test
    void putAnyIfAbsentPreservesRootValueWhenAddingAny() {
        // GIVEN a root map with a root value already set
        root.putRootValue("rootValue");
        // AND a new any map (different generic type for demonstration)
        KeyMap<Integer> anyInt = new KeyMap<>();
        anyInt.putRootValue(42);
        // WHEN we add the any map
        @SuppressWarnings("unchecked")
        KeyMap<String> result = root.putAnyIfAbsent((KeyMap<String>) (KeyMap<?>) anyInt);
        // THEN the method returns null and the original root value is unchanged
        assertNull(result, "Expected null because there was no previous any");
        assertEquals("rootValue", root.getRootValue(), "Root value must stay unchanged");
        // The any map is stored (type erasure allows this cast for the test)
        assertSame(anyInt, root.getAny(), "Any map should be stored even if generic type differs");
    }

    @Test
    void putAnyIfAbsentDoesNotDisturbExistingRegularChildren() {
        // GIVEN a root map with a regular child
        root.findOrAdd("regular").putRootValue("regularValue");
        // AND a new any map
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyValue");
        // WHEN we store the any map
        root.putAnyIfAbsent(any);
        // THEN the regular child is still accessible
        assertEquals("regularValue", root.findRootValue("regular"), "Existing regular child must remain after putAnyIfAbsent");
        // AND the any map is stored correctly
        assertSame(any, root.getAny(), "Any map should be stored alongside regular children");
    }

    @Test
    void putAnyIfAbsentStoresComplexAnyMapUnmodified() {
        // GIVEN a complex any map with its own nested child
        KeyMap<String> any = new KeyMap<>();
        any.findOrAdd("nested").putRootValue("nestedValue");
        // WHEN we store this any map
        root.putAnyIfAbsent(any);
        // THEN the any map is stored
        assertSame(any, root.getAny(), "Any map should be stored as‑is");
        // AND the nested child inside the any map remains intact
        assertEquals("nestedValue", any.findRootValue("nested"), "Nested child inside the any map must stay unchanged");
    }

    @ParameterizedTest(name = "[{index}] anyIsNull={0}, alreadyHasAny={1}")
    @MethodSource("nullArgumentProvider")
    void putAnyIfAbsentParameterized(boolean anyIsNull, boolean alreadyHasAny) {
        // Setup existing any if required
        KeyMap<String> existing = null;
        if (alreadyHasAny) {
            existing = new KeyMap<>();
            existing.putRootValue("existing");
            root.putAnyIfAbsent(existing);
        }
        // Argument to pass
        KeyMap<String> argument = anyIsNull ? null : new KeyMap<>();
        // Perform the call
        KeyMap<String> result = root.putAnyIfAbsent(argument);
        if (alreadyHasAny) {
            // Existing any should be returned regardless of argument (including null)
            assertSame(existing, result, "Should return the previously stored any map");
            assertSame(existing, root.getAny(), "Stored any must stay the original one");
        } else {
            // No existing any
            assertNull(result, "Result must be null when there was no previous any");
            assertSame(argument, root.getAny(), "Any field should now hold the supplied argument (may be null)");
        }
    }
}
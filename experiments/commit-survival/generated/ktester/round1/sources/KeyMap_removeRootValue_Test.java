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
// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KeyMap_removeRootValue_Test {

    private KeyMap<String> map;

    /**
     * Simple POJO used to verify that {@code removeRootValue} returns the exact
     * object instance stored as the root value.
     */
    private static final class CustomObject {

        private final int id;

        CustomObject(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomObject{id=" + id + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        map = null;
    }

    /**
     * Provides arguments for the idempotent behaviour test.
     * Each array element contains:
     *   - description
     *   - a Runnable that sets up the map before the first removal
     *   - expected first removal result (can be null)
     *   - expected second removal result (always null)
     */
//     private static Stream<Arguments> idempotentScenarios() {
//         return Stream.of(Arguments.of("No root value from the start", (Runnable) () -> {
//             /* nothing */
//         }, null, null), Arguments.of("Root value present then removed twice", (Runnable) () -> map.putRootValue("once"), "once", null));
//     }

    @Test
    void removeRootValueWhenPresent() {
        // GIVEN a map with a root value
        String expected = "rootValue";
        map.putRootValue(expected);
        assertTrue(map.hasRootValue(), "Pre‑condition: map should have a root value");
        // WHEN removeRootValue is invoked
        Object actual = map.removeRootValue();
        // THEN the original value is returned and the map no longer has a root value
        assertEquals(expected, actual, "removeRootValue should return the previously stored value");
        assertFalse(map.hasRootValue(), "After removal the map must not have a root value");
        assertNull(map.getRootValue(), "getRootValue should return null after removal");
    }

    @Test
    void removeRootValueWhenAbsent() {
        // GIVEN a freshly created map without a root value
        assertFalse(map.hasRootValue(), "Pre‑condition: map should not have a root value");
        // WHEN removeRootValue is invoked
        Object actual = map.removeRootValue();
        // THEN null is returned and the state remains unchanged
        assertNull(actual, "removeRootValue should return null when no root value is present");
        assertFalse(map.hasRootValue(), "Map should still report no root value");
        assertNull(map.getRootValue(), "getRootValue should remain null");
    }

//     @Test
//     void removeRootValueDoesNotAffectChildren() {
//         // GIVEN a parent map and a child map each with their own root values
//         map.putRootValue("parent");
//         KeyMap<Object> child = map.findOrAdd("child");
//         child.putRootValue("child");
//         assertTrue(map.hasRootValue(), "Parent should have a root value");
//         assertTrue(child.hasRootValue(), "Child should have a root value");
//         // WHEN removeRootValue is called on the parent
//         Object removed = map.removeRootValue();
//         // THEN only the parent's root value is cleared
//         assertEquals("parent", removed, "Removed value should be the parent's root value");
//         assertFalse(map.hasRootValue(), "Parent should no longer have a root value");
//         assertTrue(child.hasRootValue(), "Child's root value must remain unchanged");
//         assertEquals("child", child.getRootValue(), "Child's root value should be preserved");
//     }

    @Test
    void removeRootValueWithExplicitNullRootValue() {
        // GIVEN a map where the root value is explicitly set to null
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "Map should report a root value after putRootValue(null)");
        assertNull(map.getRootValue(), "Root value should be null after explicit set");
        // WHEN removeRootValue is invoked
        Object removed = map.removeRootValue();
        // THEN the method returns null and clears the sentinel
        assertNull(removed, "removeRootValue should return null when the stored root value is null");
        assertFalse(map.hasRootValue(), "After removal the map must not have a root value");
        assertNull(map.getRootValue(), "getRootValue should remain null after removal");
    }

//     @Test
//     void removeRootValueDoesNotAffectChildEntries() {
//         // GIVEN a parent map with a root value and a child map with its own root value
//         map.putRootValue("parentRoot");
//         KeyMap<Object> child = map.findOrAdd("childKey");
//         child.putRootValue("childRoot");
//         // Sanity checks
//         assertTrue(map.hasRootValue(), "Parent should have a root value before removal");
//         assertTrue(child.hasRootValue(), "Child should have a root value before removal");
//         // WHEN removeRootValue is called on the parent map
//         Object removedParent = map.removeRootValue();
//         // THEN only the parent's root value is cleared; child's value stays intact
//         assertEquals("parentRoot", removedParent, "Returned value must be the parent's root value");
//         assertFalse(map.hasRootValue(), "Parent should no longer have a root value");
//         assertTrue(child.hasRootValue(), "Child's root value must remain after parent removal");
//         assertEquals("childRoot", child.getRootValue(), "Child's root value should be unchanged");
//     }

    @ParameterizedTest(name = "{0}")
    @MethodSource("idempotentScenarios")
    void removeRootValueIdempotentBehavior(String description, Runnable setup, String expectedFirst, String expectedSecond) {
        // GIVEN the map prepared by the supplied setup
        setup.run();
        // First removal
        Object firstResult = map.removeRootValue();
        assertEquals(expectedFirst, firstResult, "First removal should match expectation");
        // Second removal (idempotent check)
        Object secondResult = map.removeRootValue();
        assertEquals(expectedSecond, secondResult, "Second removal should always be null");
        // Final state must be without a root value
        assertFalse(map.hasRootValue(), "Map must not have a root value after successive removals");
    }

//     @Test
//     void removeRootValueWithCustomObjectRootValue() {
//         // GIVEN a custom mutable object stored as the root value
//         CustomObject custom = new CustomObject(42);
//         map.putRootValue(custom);
//         assertTrue(map.hasRootValue(), "Map should report having a root value after custom object insertion");
//         assertSame(custom, map.getRootValue(), "Stored object should be retrievable via getRootValue");
//         // WHEN removeRootValue is invoked
//         Object removed = map.removeRootValue();
//         // THEN the same instance is returned and the map is cleared
//         assertSame(custom, removed, "removeRootValue must return the exact same object instance");
//         assertFalse(map.hasRootValue(), "After removal the map must not have a root value");
//         assertNull(map.getRootValue(), "getRootValue should be null after removal");
//     }
}
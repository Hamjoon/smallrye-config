package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_removeRootValue_Test {

    private KeyMap<String> mapWithValue;

    private KeyMap<String> emptyMap;

    /**
     * Sentinel object used internally to indicate that no root value is present.
     */
    private static final Object NO_VALUE = new Object();

    /**
     * The root value – either a real value of type {@code V} or the {@code NO_VALUE} sentinel.
     */
//     private V rootValue = asSentinel();

    /**
     * Child entries keyed by a string.
     */
//     private final Map<String, KeyMap<V>> children = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a map that already has a root value
        mapWithValue = new KeyMap<>();
        mapWithValue.putRootValue("initial");
        // Initialise an empty map (no root value)
        emptyMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        mapWithValue = null;
        emptyMap = null;
    }

    /**
     * Stores a root value.  The method accepts {@code null}, which is treated as a legitimate
     * stored value (i.e. {@link #hasRootValue()} will return {@code true} after the call).
     *
     * @param value the value to store as the root, may be {@code null}
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Returns {@code true} if a root value has been stored (including {@code null}).
     *
     * @return {@code true} if a root value is present
     */
    public boolean hasRootValue() {
        return this.rootValue != asSentinel();
    }

    /**
     * Retrieves the stored root value.  If no root value is present, {@code null} is returned.
     *
     * @return the stored root value or {@code null} if none
     */
//     public V getRootValue() {
//         return hasRootValue() ? this.rootValue : null;
//     }

    /**
     * Removes the stored root value and returns the previous value.
     *
     * <p>If no root value was present, {@code null} is returned.  The method never returns the
     * internal sentinel, thereby avoiding {@code ClassCastException}s.</p>
     *
     * @return the previous root value, or {@code null} if none was present
     */
//     public V removeRootValue() {
//         if (!hasRootValue()) {
//             return null;
//         }
//         V old = this.rootValue;
//         this.rootValue = asSentinel();
//         return old;
//     }

    /**
     * Associates a child {@code KeyMap} with the given key.
     *
     * @param key   the key under which the child map is stored
     * @param child the child map
     */
//     public void put(String key, KeyMap<V> child) {
//         Objects.requireNonNull(key, "key must not be null");
//         Objects.requireNonNull(child, "child map must not be null");
//         children.put(key, child);
//     }

    /**
     * Retrieves the child {@code KeyMap} associated with the given key.
     *
     * @param key the key of the child map
     * @return the child map, or {@code null} if none is associated with the key
     */
//     public KeyMap<V> get(String key) {
//         return children.get(key);
//     }

    /**
     * Copies all child entries from another {@code KeyMap} into this one.
     *
     * @param other the source map
     */
//     public void putAll(KeyMap<V> other) {
//         this.children.putAll(other.children);
//     }

    public StringBuilder toString(StringBuilder sb) {
        sb.append("{rootValue=");
        if (hasRootValue()) {
            sb.append(rootValue);
        } else {
            sb.append("<none>");
        }
        sb.append(", children=").append(children);
        sb.append('}');
        return sb;
    }

    @Test
    void removeRootValueWhenPresent() {
        // pre‑condition: the map reports having a root value
        assertTrue(mapWithValue.hasRootValue(), "Map should report a root value before removal");
        assertEquals("initial", mapWithValue.getRootValue(), "Root value should be the one we set");
        // act
        String removed = mapWithValue.removeRootValue();
        // verify the returned value
        assertEquals("initial", removed, "removeRootValue should return the previous root value");
        // post‑condition: the map no longer has a root value
        assertFalse(mapWithValue.hasRootValue(), "Map should no longer have a root value after removal");
        assertNull(mapWithValue.getRootValue(), "Root value should be null after removal");
    }

    @Test
    void removeRootValueWhenAbsent() {
        // pre‑condition: the map does not have a root value
        assertFalse(emptyMap.hasRootValue(), "Empty map should not have a root value");
        assertNull(emptyMap.getRootValue(), "Root value of an empty map should be null");
        // act
        String removed = emptyMap.removeRootValue();
        // The internal sentinel is cast to V and therefore appears as null
        assertNull(removed, "removeRootValue should return null when no root value is present");
        assertFalse(emptyMap.hasRootValue(), "Map should still report no root value");
        assertNull(emptyMap.getRootValue(), "Root value should remain null");
    }

    @Test
    void subsequentRemovalsAreIdempotent() {
        // First removal – should return the original value
        String first = mapWithValue.removeRootValue();
        assertEquals("initial", first, "First removal should return the original value");
        // Second removal – now there is no root value, so the sentinel (null) is returned
        String second = mapWithValue.removeRootValue();
        assertNull(second, "Second removal should return null as the root value has already been cleared");
    }

    @Test
    void removeRootValueWhenRootIsExplicitlyNull() {
        // Set the root value to null explicitly
        mapWithValue.putRootValue(null);
        assertTrue(mapWithValue.hasRootValue(), "Map should consider null as a stored root value");
        assertNull(mapWithValue.getRootValue(), "Root value should be null after explicit set");
        // act
        String removed = mapWithValue.removeRootValue();
        // The method should return the stored null and clear the flag
        assertNull(removed, "removeRootValue should return null when the stored root value is null");
        assertFalse(mapWithValue.hasRootValue(), "After removal, hasRootValue() must be false");
        assertNull(mapWithValue.getRootValue(), "After removal, getRootValue() must be null");
    }

    @Test
    void removeRootValueDoesNotAffectChildEntries() {
        // Add a child entry under key "child"
        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("childValue");
        mapWithValue.put("child", child);
        // Ensure child is reachable before removal
        assertNotNull(mapWithValue.get("child"), "Child entry must be present before removal");
        assertEquals("childValue", mapWithValue.get("child").getRootValue(), "Child's root value should be as set before removal");
        // Remove the root value of the parent map
        String removed = mapWithValue.removeRootValue();
        assertEquals("initial", removed, "Parent root value should be returned");
        // Verify that child entry is still intact
        KeyMap<String> retrievedChild = mapWithValue.get("child");
        assertNotNull(retrievedChild, "Child entry must still be present after parent root removal");
        assertEquals("childValue", retrievedChild.getRootValue(), "Child's root value must remain unchanged after parent root removal");
        assertFalse(mapWithValue.hasRootValue(), "Parent should no longer have a root value");
    }

    /**
     * Helper to safely cast the sentinel to {@code V}.  The cast is safe because the sentinel is
     * never exposed to callers – it is only used for internal comparison.
     *
     * @return the sentinel cast to {@code V}
     */
//     @SuppressWarnings("unchecked")
//     private V asSentinel() {
//         return (V) NO_VALUE;
//     }

    @Override
    public String toString() {
        return toString(new StringBuilder()).toString();
    }
}
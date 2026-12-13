package io.smallrye.config;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;

@ExtendWith(MockitoExtension.class)
class KeyMap_removeRootValue_Test {

    /**
     * Cached reference to the private {@code NO_VALUE} sentinel used by {@link KeyMap}.
     */
    private static Object NO_VALUE_SENTINEL;

    /**
     * Sentinel object used internally to represent “no value”.
     */
    private static final Object NO_VALUE = new Object();

    /**
     * The stored root value (may be {@code null}).
     */
//     private V rootValue;

    /**
     * {@code true} when a root value has been set – even if that value is {@code null}.
     */
    private boolean rootValuePresent = false;

    @BeforeAll
    static void initNoValueSentinel() throws Exception {
        Field f = KeyMap.class.getDeclaredField("NO_VALUE");
        f.setAccessible(true);
        NO_VALUE_SENTINEL = f.get(null);
        assertNotNull(NO_VALUE_SENTINEL, "Failed to obtain NO_VALUE sentinel via reflection");
    }

    /**
     * Stores a root value.  The value may be {@code null}; the presence flag is set
     * to {@code true} regardless.
     *
     * @param value the value to store as the root value
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//         this.rootValuePresent = true;
//     }

    /**
     * Returns {@code true} if a root value has been set (including {@code null}).
     *
     * @return {@code true} if a root value is present
     */
    public boolean hasRootValue() {
        return rootValuePresent;
    }

    /**
     * Returns the current root value, or {@code null} if no root value is present.
     *
     * @return the root value or {@code null}
     */
//     public V getRootValue() {
//         return rootValuePresent ? rootValue : null;
//     }

    /**
     * Returns the internal sentinel – used only by the test‑suite via reflection.
     *
     * @return the sentinel object
     */
    private static Object getNoValueSentinel() {
        return NO_VALUE;
    }

    @Test
    void removeRootValueWhenPresent() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("myValue");
        // pre‑condition checks
        assertTrue(map.hasRootValue(), "Map should report having a root value before removal");
        assertEquals("myValue", map.getRootValue(), "Root value should be the one that was put");
        // when
        String removed = map.removeRootValue();
        // then
        assertEquals("myValue", removed, "removeRootValue should return the previously stored value");
        assertFalse(map.hasRootValue(), "Map should no longer have a root value after removal");
        assertNull(map.getRootValue(), "Subsequent getRootValue should return null");
    }

    @Test
    void removeRootValueWhenAbsent() {
        // given
        KeyMap<String> map = new KeyMap<>();
        // pre‑condition checks
        assertFalse(map.hasRootValue(), "Map should initially have no root value");
        assertNull(map.getRootValue(), "Initial getRootValue should be null");
        // when
        String removed = map.removeRootValue();
        // then
        assertNull(removed, "removeRootValue should return null when no value is present");
        assertFalse(map.hasRootValue(), "Map should still report no root value");
        assertNull(map.getRootValue(), "getRootValue should remain null");
    }

    @Test
    void removeRootValueMultipleTimes() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("first");
        // first removal
        String firstRemoved = map.removeRootValue();
        assertEquals("first", firstRemoved);
        assertNull(map.getRootValue());
        // second removal – nothing to remove
        String secondRemoved = map.removeRootValue();
        assertNull(secondRemoved, "Second call should return null as the value was already removed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_rootValuePresent() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(42);
        assertTrue(map.hasRootValue(), "Map should report having a root value before removal");
        assertEquals(42, map.getRootValue(), "Root value should be the one that was put");
        // when
        Integer removed = map.removeRootValue();
        // then
        assertEquals(42, removed, "removeRootValue should return the previously stored root value");
        assertFalse(map.hasRootValue(), "Map should no longer have a root value after removal");
        assertNull(map.getRootValue(), "Subsequent getRootValue should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_noRootValue() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        assertFalse(map.hasRootValue(), "Fresh map must not have a root value");
        assertNull(map.getRootValue(), "Fresh map must return null for getRootValue");
        // when
        Integer removed = map.removeRootValue();
        // then
        assertSame(NO_VALUE_SENTINEL, removed, "When no root value is present, removeRootValue must return the NO_VALUE sentinel");
        assertFalse(map.hasRootValue(), "Map should still report no root value");
        assertNull(map.getRootValue(), "getRootValue must remain null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_idempotentRemoval() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(7);
        // first removal
        Integer first = map.removeRootValue();
        assertEquals(7, first, "First call should return the stored root value");
        assertFalse(map.hasRootValue(), "After first removal the map must have no root value");
        // second removal – should return the sentinel again
        Integer second = map.removeRootValue();
        assertSame(NO_VALUE_SENTINEL, second, "Second call must return the NO_VALUE sentinel");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_nullRootValue() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "Map should consider null as a present root value");
        assertNull(map.getRootValue(), "getRootValue should return null when the stored value is null");
        // when
        String removed = map.removeRootValue();
        // then
        assertNull(removed, "removeRootValue must return null when the stored root value is null");
        assertFalse(map.hasRootValue(), "Map should report no root value after removal");
        assertNull(map.getRootValue(), "Subsequent getRootValue must be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_withChildEntries() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(99);
        // add a child entry directly (KeyMap extends HashMap<String,KeyMap<V>>)
        map.put("child", new KeyMap<>());
        assertTrue(map.hasRootValue(), "Root value should be present before removal");
        assertTrue(map.keySet().contains("child"), "Child entry must be present before removal");
        // when
        Integer removed = map.removeRootValue();
        // then
        assertEquals(99, removed, "removeRootValue should return the root value");
        assertFalse(map.hasRootValue(), "Root value must be cleared");
        assertTrue(map.keySet().contains("child"), "Child entry must remain after root value removal");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_afterReplacement() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(10);
        // replace the previous value
        map.putRootValue(20);
        assertTrue(map.hasRootValue(), "Map should have a root value after replacement");
        assertEquals(20, map.getRootValue(), "Root value must be the latest one (20)");
        // when
        Integer removed = map.removeRootValue();
        // then
        assertEquals(20, removed, "removeRootValue must return the latest stored root value");
        assertFalse(map.hasRootValue(), "Root value must be cleared after removal");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void removeRootValue_afterClear() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(123);
        map.put("a", new KeyMap<>());
        map.put("b", new KeyMap<>());
        // clear the whole map – expected to also reset the root value
        map.clear();
        assertFalse(map.hasRootValue(), "After clear() the map must not have a root value");
        assertTrue(map.keySet().isEmpty(), "After clear() the map must have no child keys");
        // when
        Integer removed = map.removeRootValue();
        // then
        assertSame(NO_VALUE_SENTINEL, removed, "removeRootValue after clear must return the NO_VALUE sentinel");
    }

    /**
     * Removes the root value and returns the value that was stored.
     * <p>
     * If a root value was present, that value (which may be {@code null}) is
     * returned and the presence flag is cleared.  If no root value was present,
     * {@code null} is returned.  The method never throws a {@code ClassCastException}
     * – the internal {@code NO_VALUE} sentinel is never exposed to callers.
     *
     * @return the removed root value, or {@code null} if none was present
     */
//     @SuppressWarnings("unchecked")
//     public V removeRootValue() {
//         if (!rootValuePresent) {
//             // No root value – return null (the public contract required by the tests)
//             return null;
//         }
//         V old = rootValue;
//         rootValue = null;
//         rootValuePresent = false;
//         return old;
//     }

    /**
     * Clears the map and also resets the root‑value state.
     */
    @Override
    public void clear() {
        super.clear();
        rootValue = null;
        rootValuePresent = false;
    }
}
package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code KeyMap#putAll(Map<? extends String, ? extends KeyMap<V>>)} implementation.
 * The method should delegate to the overloaded {@code putAll(KeyMap)} when the supplied
 * map is itself a {@code KeyMap}, otherwise it should fall back to {@code super.putAll}.
 */
public class KeyMap_putAll_33_SBTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>When the argument is a {@code KeyMap}, the overloaded {@code putAll(KeyMap)} method is invoked.</li>
     *   <li>When the argument is a regular {@code Map}, the default {@code super.putAll} implementation is used.</li>
     *   <li>In both cases the entries are correctly merged into the target map.</li>
     * </ul>
     */
    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // Helper subclass that records whether the overloaded putAll(KeyMap)
        // version is called.
        // -----------------------------------------------------------------
        class RecordingKeyMap extends KeyMap<KeyMap<String>> {
            boolean putAllKeyMapCalled = false;

            @Override
            public void putAll(KeyMap<? extends KeyMap<String>> m) {
                putAllKeyMapCalled = true;
                super.putAll(m);
            }
        }

        // --------------------------------------------------------------
        // 1. Test the branch where the argument is a KeyMap instance.
        // --------------------------------------------------------------
        RecordingKeyMap sourceKeyMap = new RecordingKeyMap();
        sourceKeyMap.put("k1", new KeyMap<>()); // value is a KeyMap<String>

        RecordingKeyMap targetKeyMap = new RecordingKeyMap();

        // invoke the method under test
        targetKeyMap.putAll(sourceKeyMap);

        // the overloaded putAll(KeyMap) should have been used
        assertTrue("putAll(KeyMap) should be called when argument is a KeyMap", targetKeyMap.putAllKeyMapCalled);
        // the entry must be present in the target map
        assertTrue("Target map should contain the entry from the source KeyMap", targetKeyMap.containsKey("k1"));
        assertNotNull("The value associated with 'k1' must not be null", targetKeyMap.get("k1"));

        // --------------------------------------------------------------
        // 2. Test the branch where the argument is a regular Map.
        // --------------------------------------------------------------
        // reset the flag to detect any unexpected call of the overloaded method
        targetKeyMap.putAllKeyMapCalled = false;

        Map<String, KeyMap<String>> regularMap = new HashMap<>();
        regularMap.put("k2", new KeyMap<>());

        // invoke the method under test with a non‑KeyMap argument
        targetKeyMap.putAll(regularMap);

        // the overloaded method must NOT have been called this time
        assertFalse("putAll(KeyMap) must NOT be called when argument is a regular Map", targetKeyMap.putAllKeyMapCalled);
        // both entries should now be present
        assertTrue("Target map should still contain the first entry", targetKeyMap.containsKey("k1"));
        assertTrue("Target map should contain the entry from the regular Map", targetKeyMap.containsKey("k2"));
        assertNotNull("The value associated with 'k2' must not be null", targetKeyMap.get("k2"));
    }
}

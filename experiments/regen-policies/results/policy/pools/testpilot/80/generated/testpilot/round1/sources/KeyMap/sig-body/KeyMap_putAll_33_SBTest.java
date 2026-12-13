package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code KeyMap#putAll(Map<? extends String, ? extends KeyMap<V>>)} implementation.
 * The test verifies both branches of the overridden method:
 * <ul>
 *   <li>When the supplied map is a {@code KeyMap}, the specialised {@code putAll(KeyMap)} overload is used.</li>
 *   <li>When the supplied map is a regular {@code Map}, the default {@code super.putAll} implementation is used.</li>
 * </ul>
 */
public class KeyMap_putAll_33_SBTest {

    /**
     * A {@code KeyMap} subclass that records whether the {@code putAll(KeyMap)} overload
     * has been invoked. The overridden method delegates to {@code super.putAll} so that
     * normal map semantics are preserved.
     */
    private static class RecordingKeyMap<V> extends KeyMap<V> {
        boolean putAllKeyMapCalled = false;

        @Override
        @SuppressWarnings("unchecked")
        public void putAll(final Map<? extends String, ? extends KeyMap<V>> m) {
            // This method is the one we are testing – we simply delegate to the
            // superclass implementation (which contains the branch logic).
            super.putAll(m);
        }

        @Override
        public void putAll(final KeyMap<? extends String, ? extends KeyMap<V>> m) {
            putAllKeyMapCalled = true;
            super.putAll(m);
        }

        boolean wasPutAllKeyMapCalled() {
            return putAllKeyMapCalled;
        }
    }

    @Test
    public void testPutAll() {
        // --------------------------------------------------------------
        // 1. Pass a regular Map – the overload for KeyMap must NOT be used.
        // --------------------------------------------------------------
        RecordingKeyMap<String> targetRegular = new RecordingKeyMap<>();

        // Build a simple inner KeyMap that will be the value in the map.
        KeyMap<String> inner = new KeyMap<>();
        inner.put("innerKey", new KeyMap<>()); // value is another (empty) KeyMap

        // Regular HashMap (not a KeyMap)
        Map<String, KeyMap<String>> regularMap = new HashMap<>();
        regularMap.put("regularEntry", inner);

        // Invoke the method under test
        targetRegular.putAll(regularMap);

        // Verify that the overload for KeyMap was NOT called
        assertFalse("putAll(KeyMap) should not be invoked for a regular Map",
                targetRegular.wasPutAllKeyMapCalled());

        // Verify that the entry was correctly added via super.putAll
        assertTrue("Entry from regular Map must be present after putAll",
                targetRegular.containsKey("regularEntry"));
        assertSame("Stored value must be the same inner KeyMap instance",
                inner, targetRegular.get("regularEntry"));

        // --------------------------------------------------------------
        // 2. Pass a KeyMap – the overload for KeyMap must be used.
        // --------------------------------------------------------------
        RecordingKeyMap<String> targetKeyMap = new RecordingKeyMap<>();

        // Build another inner KeyMap for the second scenario
        KeyMap<String> inner2 = new KeyMap<>();
        inner2.put("innerKey2", new KeyMap<>());

        // Create a KeyMap that will be supplied as the argument
        KeyMap<String> argumentKeyMap = new KeyMap<>();
        argumentKeyMap.put("keyMapEntry", inner2);

        // Invoke the method under test with a KeyMap argument
        targetKeyMap.putAll(argumentKeyMap);

        // Verify that the overload for KeyMap was indeed called
        assertTrue("putAll(KeyMap) should be invoked when argument is a KeyMap",
                targetKeyMap.wasPutAllKeyMapCalled());

        // Verify that the entry was added
        assertTrue("Entry from KeyMap argument must be present after putAll",
                targetKeyMap.containsKey("keyMapEntry"));
        assertSame("Stored value must be the same inner KeyMap instance",
                inner2, targetKeyMap.get("keyMapEntry"));
    }
}

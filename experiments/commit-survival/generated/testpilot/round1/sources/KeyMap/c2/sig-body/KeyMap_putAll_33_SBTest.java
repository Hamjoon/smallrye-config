package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_33_SBTest {

    /**
     * Subclass of {@link KeyMap} that records whether the
     * {@code putAll(KeyMap)} overload is invoked.
     */
    static class TestKeyMap extends KeyMap<String> {
        boolean putAllKeyMapCalled = false;

        @Override
        public void putAll(KeyMap<String> m) {
            putAllKeyMapCalled = true;
            super.putAll(m);
        }
    }

    @Test
    public void testPutAll() {
        // --- arrange ---------------------------------------------------------
        // source map that will be passed to putAll
        KeyMap<String> source = new KeyMap<>();
        source.put("alpha", "A");
        source.put("beta", "B");

        // target map that overrides putAll(KeyMap) to detect the call
        TestKeyMap target = new TestKeyMap();

        // --- act -------------------------------------------------------------
        // This call resolves to KeyMap#putAll(Map) which should delegate to
        // the overload that accepts a KeyMap.
        target.putAll(source);

        // --- assert -----------------------------------------------------------
        // Verify that the specialized overload was used.
        assertTrue("putAll(KeyMap) should have been called", target.putAllKeyMapCalled);

        // Verify that the entries have been copied correctly.
        assertEquals("A", target.get("alpha"));
        assertEquals("B", target.get("beta"));
        assertEquals(2, target.size());
    }
}

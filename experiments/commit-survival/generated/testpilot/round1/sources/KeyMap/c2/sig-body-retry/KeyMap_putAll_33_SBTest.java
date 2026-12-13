package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_33_SBTest {

    @Test
    public void testPutAll() {
        // --- arrange ---------------------------------------------------------
        // source map that will be passed to putAll
        KeyMap<KeyMap<String>> source = new KeyMap<>();
        source.put("alpha", new KeyMap<>());
        source.put("beta", new KeyMap<>());

        // target map – a plain KeyMap instance
        KeyMap<KeyMap<String>> target = new KeyMap<>();

        // --- act -------------------------------------------------------------
        // This call resolves to KeyMap#putAll(Map) which should delegate to
        // the overload that accepts a KeyMap.
        target.putAll(source);

        // --- assert -----------------------------------------------------------
        // Verify that the entries have been copied correctly.
        assertNotNull("Entry for 'alpha' should be present", target.get("alpha"));
        assertNotNull("Entry for 'beta' should be present", target.get("beta"));
        assertEquals("Two entries should have been copied", 2, target.size());

        // Additionally, ensure that the values are indeed KeyMap instances.
        assertTrue("Value for 'alpha' should be a KeyMap",
                target.get("alpha") instanceof KeyMap);
        assertTrue("Value for 'beta' should be a KeyMap",
                target.get("beta") instanceof KeyMap);
    }
}

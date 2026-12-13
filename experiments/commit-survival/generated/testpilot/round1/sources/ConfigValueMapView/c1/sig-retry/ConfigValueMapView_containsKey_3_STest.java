package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValueMapView#containsKey(Object)}.
 */
public class ConfigValueMapView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Mock the ConfigValue that would be stored for a known key
        ConfigValue existingValue = org.mockito.Mockito.mock(ConfigValue.class);

        // Build a backing map that mimics the behaviour of a Config
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("existing", existingValue);
        // "missing" and null are intentionally not put into the map

        // Create the view under test using the map‑based constructor
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Positive case – the key is present
        assertTrue("containsKey should return true for a key that has a ConfigValue",
                view.containsKey("existing"));

        // Negative cases – key is absent or null
        assertFalse("containsKey should return false for a key that has no ConfigValue",
                view.containsKey("missing"));
        assertFalse("containsKey should return false for a null key",
                view.containsKey(null));
    }
}

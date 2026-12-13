package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapView#containsKey(Object)}.
 */
public class ConfigValueMapView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Mock the Config that backs the view
        Config config = Mockito.mock(Config.class);
        ConfigValue existingValue = Mockito.mock(ConfigValue.class);

        // Define behaviour: a known key returns a ConfigValue, unknown keys return null
        Mockito.when(config.getConfigValue("existing")).thenReturn(existingValue);
        Mockito.when(config.getConfigValue("missing")).thenReturn(null);
        Mockito.when(config.getConfigValue(null)).thenReturn(null);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(config);

        // Positive case – the key is present
        assertTrue("containsKey should return true for a key that has a ConfigValue", view.containsKey("existing"));

        // Negative cases – key is absent or null
        assertFalse("containsKey should return false for a key that has no ConfigValue", view.containsKey("missing"));
        assertFalse("containsKey should return false for a null key", view.containsKey(null));
    }
}

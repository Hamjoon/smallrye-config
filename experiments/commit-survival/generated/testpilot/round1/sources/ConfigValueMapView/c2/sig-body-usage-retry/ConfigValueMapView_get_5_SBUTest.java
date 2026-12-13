package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link ConfigValueMapView#get(Object)} implementation.
 */
public class ConfigValueMapView_get_5_SBUTest {

    @Test
    public void testGet() {
        // ----- arrange -------------------------------------------------------
        // a ConfigValue that returns a known string
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn("expected-value");

        // a delegate map containing the above ConfigValue under a known key
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("known-key", configValue);

        // the view under test – it should delegate to the map above
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // ----- act & assert --------------------------------------------------
        // existing key – should return the ConfigValue's value
        assertEquals("expected-value", view.get("known-key"));

        // missing key – should return null (no ConfigValue found)
        assertNull(view.get("unknown-key"));
    }
}

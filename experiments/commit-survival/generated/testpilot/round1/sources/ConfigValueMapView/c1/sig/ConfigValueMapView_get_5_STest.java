package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#get(Object)}.
 */
public class ConfigValueMapView_get_5_STest {

    @Test
    public void testGet() {
        // Prepare a mock ConfigValue that returns a known string value
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn("expectedValue");

        // Build the underlying map that the view will wrap
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("presentKey", mockValue);

        // Create the view
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Existing key – should return the underlying ConfigValue's value
        assertEquals("expectedValue", view.get("presentKey"));

        // Missing key – should return null
        assertNull(view.get("absentKey"));

        // Non‑String key – Map contract specifies Object, but view only supports String keys,
        // therefore it should also return null for an unsupported key type
        assertNull(view.get(123));
    }
}

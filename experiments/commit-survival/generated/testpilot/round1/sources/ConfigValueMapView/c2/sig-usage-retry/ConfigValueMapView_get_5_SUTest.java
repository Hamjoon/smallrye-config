package io.smallrye.config;

import java.util.Map;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigValueMapView_get_5_SUTest {

    @Test
    public void testGet() {
        // Arrange – mock the underlying Map and the ConfigValue it should return
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockMap = mock(Map.class);
        ConfigValue mockValue = mock(ConfigValue.class);

        // When the map is asked for a known key, return the mock ConfigValue
        when(mockMap.get("known.key")).thenReturn(mockValue);
        // When the map is asked for a numeric key (non‑String), the view should convert it to a String
        when(mockMap.get("123")).thenReturn(mockValue);
        // For any other key, the map returns null (default behaviour of the mock)
        when(mockMap.get("unknown.key")).thenReturn(null);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(mockMap);

        // Act & Assert – known key returns the expected ConfigValue
        assertSame(
                "The view should return the ConfigValue supplied by the underlying Map for a known key",
                mockValue, view.get("known.key"));

        // Act & Assert – unknown key returns null
        assertNull(
                "The view should return null for a key that the underlying Map does not provide",
                view.get("unknown.key"));

        // Act & Assert – non‑String key is converted to its String representation
        assertSame(
                "The view should convert non‑String keys to String before delegating to the Map",
                mockValue, view.get(123));
    }
}

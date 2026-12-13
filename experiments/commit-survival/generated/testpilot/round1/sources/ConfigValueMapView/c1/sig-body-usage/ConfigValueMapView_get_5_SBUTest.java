package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_get_5_SBUTest {

    @Test
    public void testGet() {
        // Arrange: create a mock ConfigValue that returns a known string
        ConfigValue mockConfigValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfigValue.getValue()).thenReturn("expectedValue");

        // Populate a delegate map with the mock ConfigValue
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("presentKey", mockConfigValue);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Act & Assert: key that exists should return the ConfigValue's value
        assertEquals("expectedValue", view.get("presentKey"));

        // Act & Assert: missing key should return null
        assertNull(view.get("absentKey"));
    }
}

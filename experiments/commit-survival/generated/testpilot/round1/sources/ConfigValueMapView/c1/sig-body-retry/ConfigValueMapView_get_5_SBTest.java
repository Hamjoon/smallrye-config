package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapView_get_5_SBTest {

    @Test
    public void testGet() {
        // Mock a ConfigValue that returns a known string
        ConfigValue mockConfigValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfigValue.getValue()).thenReturn("theValue");

        // Mock the delegate map with the correct generic type
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockDelegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);
        // When the key "present" is looked up, return the mocked ConfigValue
        Mockito.when(mockDelegate.get("present")).thenReturn(mockConfigValue);
        // When the key "absent" is looked up, return null
        Mockito.when(mockDelegate.get("absent")).thenReturn(null);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(mockDelegate);

        // Verify that a present key yields the ConfigValue's value
        assertEquals("theValue", view.get("present"));

        // Verify that a missing key yields null
        assertNull(view.get("absent"));
    }
}

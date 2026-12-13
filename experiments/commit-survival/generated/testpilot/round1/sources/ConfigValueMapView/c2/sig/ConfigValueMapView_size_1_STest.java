package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class ConfigValueMapView_size_1_STest {

    @Test
    public void testSize() {
        // Prepare a map with a known number of entries
        Map<String, ConfigValue> backingMap = new HashMap<>();

        // Use simple mocks for ConfigValue – the actual content is irrelevant for size()
        ConfigValue cv1 = org.mockito.Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = org.mockito.Mockito.mock(ConfigValue.class);
        ConfigValue cv3 = org.mockito.Mockito.mock(ConfigValue.class);

        backingMap.put("first", cv1);
        backingMap.put("second", cv2);
        backingMap.put("third", cv3);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Verify that size() reports the correct number of entries
        assertEquals("The size of the ConfigValueMapView should match the backing map size", 
                     backingMap.size(), view.size());
    }
}

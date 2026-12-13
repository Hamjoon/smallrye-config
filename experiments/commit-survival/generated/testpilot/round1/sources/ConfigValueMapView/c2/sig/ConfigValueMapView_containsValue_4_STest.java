package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Prepare two distinct ConfigValue instances
        ConfigValue cv1 = new ConfigValue("key1", "value1", "sourceA", 100);
        ConfigValue cv2 = new ConfigValue("key2", "value2", "sourceB", 200);

        // Build the backing map
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put(cv1.getName(), cv1);
        backingMap.put(cv2.getName(), cv2);

        // Create the view – ConfigValueMapView has a public constructor that accepts a Map
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Positive cases – the map contains the values we added
        assertTrue("The view should contain cv1", view.containsValue(cv1));
        assertTrue("The view should contain cv2", view.containsValue(cv2));

        // Negative case – a value that is not present
        ConfigValue notPresent = new ConfigValue("key3", "value3", "sourceC", 300);
        assertFalse("The view should not contain a value that was never added", view.containsValue(notPresent));

        // Null handling – the map does not contain null values
        assertFalse("The view should not contain null", view.containsValue(null));
    }
}

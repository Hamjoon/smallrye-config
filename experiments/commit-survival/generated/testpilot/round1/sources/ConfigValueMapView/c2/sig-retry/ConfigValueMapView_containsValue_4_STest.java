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
        // Prepare two distinct ConfigValue instances using the builder API
        ConfigValue cv1 = ConfigValue.builder()
                .withName("key1")
                .withValue("value1")
                .withSourceName("sourceA")
                .withOrdinal(100)
                .build();

        ConfigValue cv2 = ConfigValue.builder()
                .withName("key2")
                .withValue("value2")
                .withSourceName("sourceB")
                .withOrdinal(200)
                .build();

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
        ConfigValue notPresent = ConfigValue.builder()
                .withName("key3")
                .withValue("value3")
                .withSourceName("sourceC")
                .withOrdinal(300)
                .build();
        assertFalse("The view should not contain a value that was never added", view.containsValue(notPresent));

        // Null handling – the map does not contain null values
        assertFalse("The view should not contain null", view.containsValue(null));
    }
}

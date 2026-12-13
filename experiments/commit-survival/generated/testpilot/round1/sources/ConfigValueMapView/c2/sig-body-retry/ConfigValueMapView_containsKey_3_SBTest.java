package io.smallrye.config;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a delegate map with a single entry
        Map<String, ConfigValue> delegate = new HashMap<>();

        // Build a dummy ConfigValue using the provided builder API
        ConfigValue dummyValue = ConfigValue.builder()
                .withName("dummy")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(0)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(0)
                .build();

        delegate.put("existingKey", dummyValue);

        // Act: create the view and query keys
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Assert: key that exists returns true
        assertTrue("containsKey should return true for a present key", view.containsKey("existingKey"));
        // Assert: key that does not exist returns false
        assertFalse("containsKey should return false for a missing key", view.containsKey("missingKey"));
        // Assert: a key of a different type (e.g., Integer) also returns false
        assertFalse("containsKey should return false for a key of wrong type", view.containsKey(123));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a delegate map with a single entry
        Map<String, ConfigValue> delegate = new HashMap<>();
        ConfigValue dummyValue = new ConfigValue() {
            @Override public String getName() { return "dummy"; }
            @Override public String getValue() { return "value"; }
            @Override public String getRawValue() { return "raw"; }
            @Override public String getSourceName() { return "source"; }
            @Override public int getSourceOrdinal() { return 0; }
            @Override public String getConfigSourceName() { return "source"; }
            @Override public int getConfigSourceOrdinal() { return 0; }
        };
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

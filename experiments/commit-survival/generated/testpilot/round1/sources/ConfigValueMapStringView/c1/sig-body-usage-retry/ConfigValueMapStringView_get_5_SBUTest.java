package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_get_5_SBUTest {

    @Test
    public void testGet() {
        // Prepare a delegate map with a known entry
        Map<String, String> delegate = new HashMap<>();
        delegate.put("myKey", "myValue");

        // Create the view that wraps the delegate map.
        // The constructor requires the delegate map, a source name and an ordinal.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "test-source", 100);

        // 1. Existing key – should return a non‑null ConfigValue with correct name and value
        ConfigValue present = view.get("myKey");
        assertNotNull("ConfigValue should not be null for an existing key", present);
        assertEquals("Key (name) should match the requested key", "myKey", present.getName());
        assertEquals("Value should match the value stored in the delegate map", "myValue", present.getValue());

        // 2. Missing key – should return null
        ConfigValue missing = view.get("unknownKey");
        assertNull("ConfigValue should be null for a missing key", missing);
    }
}

package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValueMapView#get(Object)}.
 */
public class ConfigValueMapView_get_5_STest {

    @Test
    public void testGet() {
        // Arrange – create a map that contains a known ConfigValue for a given key
        ConfigValue expectedValue = new ConfigValue() {
            @Override public String getName() { return "my.key"; }
            @Override public String getValue() { return "someValue"; }
            @Override public String getRawValue() { return "someValue"; }
            @Override public String getSourceName() { return "source"; }
            @Override public int getSourceOrdinal() { return 100; }
        };
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("my.key", expectedValue);

        // The view under test – it wraps the backing map
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Act – retrieve the value for the existing key
        ConfigValue actualValue = view.get("my.key");

        // Assert – the view should return exactly the ConfigValue supplied in the map
        assertSame(
                "The ConfigValue returned by get() should be the one provided by the backing map",
                expectedValue,
                actualValue);

        // Act – request a key that the backing map does not contain
        ConfigValue missing = view.get("unknown.key");

        // Assert – the view should return null for unknown keys
        assertNull(
                "get() should return null when the underlying map has no entry for the key",
                missing);

        // Act – pass a non‑String key (Map contract permits any Object)
        ConfigValue nonStringKey = view.get(123);

        // Assert – the view should also return null for non‑String keys
        assertNull(
                "get() should return null for keys that are not Strings",
                nonStringKey);
    }
}

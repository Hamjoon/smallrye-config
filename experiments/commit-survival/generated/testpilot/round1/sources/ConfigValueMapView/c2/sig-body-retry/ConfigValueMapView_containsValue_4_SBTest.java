package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;

/**
 * Tests for {@link ConfigValueMapView#containsValue(Object)}.
 */
public class ConfigValueMapView_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Mock a Config that knows two property names and returns two distinct ConfigValue objects
        Config mockConfig = Mockito.mock(Config.class);
        Set<String> propertyNames = new HashSet<>(Arrays.asList("key1", "key2"));
        Mockito.when(mockConfig.getPropertyNames()).thenReturn(propertyNames);

        ConfigValue value1 = Mockito.mock(ConfigValue.class);
        ConfigValue value2 = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfig.getConfigValue("key1")).thenReturn(value1);
        Mockito.when(mockConfig.getConfigValue("key2")).thenReturn(value2);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(mockConfig);

        // The view should report that it contains the exact ConfigValue instances it was given
        assertTrue("The view should contain value1", view.containsValue(value1));
        assertTrue("The view should contain value2", view.containsValue(value2));

        // A different (non‑present) ConfigValue must not be reported as present
        ConfigValue otherValue = Mockito.mock(ConfigValue.class);
        assertFalse("The view should not contain an unrelated ConfigValue", view.containsValue(otherValue));

        // Null is not a value in the map, so it must return false
        assertFalse("The view should not contain null", view.containsValue(null));
    }
}

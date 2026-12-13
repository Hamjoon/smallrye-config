package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsValue(Object)}.
 */
public class ConfigValueMapStringView_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Prepare a backing map of ConfigValue objects
        Map<String, ConfigValue> backing = new HashMap<>();

        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");
        backing.put("key1", cv1);

        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn("value2");
        backing.put("key2", cv2);

        // Create the view that presents the ConfigValue map as a Map<String,String>
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);

        // Positive cases – the values are present
        assertTrue("The view should contain the value \"value1\"", view.containsValue("value1"));
        assertTrue("The view should contain the value \"value2\"", view.containsValue("value2"));

        // Negative cases – value not present, null, and a non‑String object
        assertFalse("The view should not contain a missing value", view.containsValue("missing"));
        assertFalse("The view should not contain null (no ConfigValue returns null)", view.containsValue(null));
        assertFalse("The view should not contain a non‑String object", view.containsValue(123));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapStringView#containsValue(Object)}.
 */
public class ConfigValueMapStringView_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Mock two ConfigValue instances with distinct underlying string values
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");

        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn("value2");

        // Build the backing map that the view will wrap
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("key1", cv1);
        backingMap.put("key2", cv2);

        // Create the view under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // Positive case – the value is present
        assertTrue("The view should contain the value \"value1\".", view.containsValue("value1"));

        // Negative case – a value that is not present
        assertFalse("The view should not contain the value \"missing\".", view.containsValue("missing"));

        // Null handling – the view does not contain null values
        assertFalse("The view should not contain null as a value.", view.containsValue(null));
    }
}

package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ConfigValueMapStringView#containsValue(Object)}.
 */
public class ConfigValueMapStringView_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Build the backing map that the view will wrap (String values, not ConfigValue)
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("key1", "value1");
        backingMap.put("key2", "value2");

        // The constructor requires a map, a prefix and an ordinal.
        // An empty prefix and a dummy ordinal (e.g., 0) are sufficient for this test.
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // Positive case – the value is present
        assertTrue("The view should contain the value \"value1\".", view.containsValue("value1"));

        // Negative case – a value that is not present
        assertFalse("The view should not contain the value \"missing\".", view.containsValue("missing"));

        // Null handling – the view does not contain null values
        assertFalse("The view should not contain null as a value.", view.containsValue(null));
    }
}

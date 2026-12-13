package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsValue(Object)}.
 */
public class ConfigValueMapStringView_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // Prepare a backing map of String values (the view expects Map<String,String>)
        Map<String, String> backing = new HashMap<>();
        backing.put("key1", "value1");
        backing.put("key2", "value2");

        // Create the view that presents the map as a Map<String,String>
        // The constructor requires a prefix (empty string) and an ordinal (0) for this test.
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);

        // Positive cases – the values are present
        assertTrue("The view should contain the value \"value1\"", view.containsValue("value1"));
        assertTrue("The view should contain the value \"value2\"", view.containsValue("value2"));

        // Negative cases – value not present, null, and a non‑String object
        assertFalse("The view should not contain a missing value", view.containsValue("missing"));
        assertFalse("The view should not contain null (no entry maps to null)", view.containsValue(null));
        assertFalse("The view should not contain a non‑String object", view.containsValue(123));
    }
}

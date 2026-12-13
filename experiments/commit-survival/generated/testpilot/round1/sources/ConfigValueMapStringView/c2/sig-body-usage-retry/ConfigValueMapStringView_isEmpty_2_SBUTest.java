package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link ConfigValueMapStringView#isEmpty()} method.
 */
public class ConfigValueMapStringView_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Scenario 1: delegate map is empty → isEmpty() should return true
        Map<String, String> emptyMap = new HashMap<>();
        // The constructor requires a map, a prefix (can be empty), and an ordinal (any int)
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyMap, "", 0);
        assertTrue("View should be empty when delegate map is empty", emptyView.isEmpty());

        // Scenario 2: delegate map contains an entry → isEmpty() should return false
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyMap, "", 0);
        assertFalse("View should not be empty when delegate map has entries", nonEmptyView.isEmpty());
    }
}

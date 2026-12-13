package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#isEmpty()}.
 */
public class ConfigValueMapStringView_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // ----- case 1: underlying map is empty -----
        Map<String, String> emptyMap = Collections.emptyMap();
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyMap, "someKey", 0);
        assertTrue("isEmpty() should return true for an empty map", emptyView.isEmpty());

        // ----- case 2: underlying map is non‑empty -----
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("foo", "bar");
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyMap, "someKey", 0);
        assertFalse("isEmpty() should return false for a non‑empty map", nonEmptyView.isEmpty());
    }
}

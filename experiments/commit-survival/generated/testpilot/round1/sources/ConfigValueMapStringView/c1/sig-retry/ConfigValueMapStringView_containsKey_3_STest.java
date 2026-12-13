package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsKey(Object)}.
 */
public class ConfigValueMapStringView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Prepare an underlying map with a single entry (String → String)
        Map<String, String> underlying = new HashMap<>();
        underlying.put("existingKey", "someValue");

        // The view expects the underlying map, a prefix (empty = no prefix) and an ordinal (0 = default)
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying, "", 0);

        // 1. The key that is present should be reported as present
        assertTrue("containsKey should return true for an existing String key",
                view.containsKey("existingKey"));

        // 2. A different String key that is not present should be reported as absent
        assertFalse("containsKey should return false for a non‑existing String key",
                view.containsKey("missingKey"));

        // 3. A key of a different type (e.g., Integer) should be reported as absent
        assertFalse("containsKey should return false for a non‑String key",
                view.containsKey(123));

        // 4. A null key should also be reported as absent (Map contract)
        assertFalse("containsKey should return false for a null key",
                view.containsKey(null));
    }
}

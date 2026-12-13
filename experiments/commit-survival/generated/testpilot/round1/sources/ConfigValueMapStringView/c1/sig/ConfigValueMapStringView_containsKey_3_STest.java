package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#containsKey(Object)}.
 */
public class ConfigValueMapStringView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Prepare an underlying map with a single entry
        Map<String, ConfigValue> underlying = new HashMap<>();
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        underlying.put("existingKey", mockValue);

        // Create the view that we are going to test
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying);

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

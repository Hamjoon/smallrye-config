package io.smallrye.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValueMapStringView#entrySet()}.
 */
public class ConfigValueMapStringView_entrySet_7_SBTest {

    @Test
    public void testEntrySet() {
        // ----- arrange -------------------------------------------------------
        // a deterministic delegate map (LinkedHashMap preserves insertion order)
        Map<String, String> delegate = new LinkedHashMap<>();
        delegate.put("alpha", "123");
        delegate.put("beta", null);

        // ConfigValueMapStringView requires a prefix and an ordinal; they are not
        // relevant for this test, so we pass an empty prefix and a dummy ordinal.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // ----- act -----------------------------------------------------------
        Set<Map.Entry<String, ConfigValue>> entrySet1 = view.entrySet();

        // ----- assert --------------------------------------------------------
        assertNotNull("entrySet should not be null", entrySet1);
        assertEquals("entrySet size must match delegate size", delegate.size(), entrySet1.size());

        // verify each entry is correctly converted
        for (Map.Entry<String, ConfigValue> entry : entrySet1) {
            String key = entry.getKey();
            ConfigValue cv = entry.getValue();

            assertNotNull("ConfigValue for key '" + key + "' must not be null", cv);
            assertEquals("ConfigValue#getName must return the key", key, cv.getName());

            // the underlying string value may be null – ConfigValue#getValue should reflect that
            assertEquals("ConfigValue#getValue must return the original string value for key '" + key + "'",
                    delegate.get(key), cv.getValue());
        }

        // entrySet should be cached – subsequent calls return the same instance
        Set<Map.Entry<String, ConfigValue>> entrySet2 = view.entrySet();
        assertSame("entrySet should be cached and return the same instance", entrySet1, entrySet2);
    }
}

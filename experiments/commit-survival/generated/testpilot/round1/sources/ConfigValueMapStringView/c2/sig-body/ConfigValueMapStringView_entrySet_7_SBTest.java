package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_entrySet_7_SBTest {

    @Test
    public void testEntrySet() {
        // Prepare a deterministic delegate map (LinkedHashMap preserves insertion order)
        Map<String, String> delegate = new LinkedHashMap<>();
        delegate.put("alpha", "value1");   // non‑null value – should be converted to a ConfigValue
        delegate.put("beta", null);        // null value – entry value must be null

        // Create the view.  ConfigValueMapStringView has a constructor that accepts the delegate map.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate);

        // First call – builds the entry set
        Set<Map.Entry<String, ConfigValue>> entrySet = view.entrySet();

        // The set must contain exactly the same number of entries as the delegate
        assertEquals("Entry set size must match delegate size", delegate.size(), entrySet.size());

        // Verify that the set is cached – a second call must return the same instance
        assertSame("entrySet() must return the cached set instance", entrySet, view.entrySet());

        // Walk through the entries and check conversion rules
        for (Map.Entry<String, ConfigValue> entry : entrySet) {
            String key = entry.getKey();
            ConfigValue value = entry.getValue();

            assertTrue("Key must be one of the delegate keys", delegate.containsKey(key));

            String original = delegate.get(key);
            if (original == null) {
                // When the underlying string value is null the entry value must be null
                assertNull("Entry value must be null when delegate value is null for key: " + key, value);
            } else {
                // Non‑null strings must be converted to a ConfigValue instance
                assertNotNull("Entry value must be a ConfigValue for key: " + key, value);
                assertTrue("Entry value must be an instance of ConfigValue", value instanceof ConfigValue);
                // The ConfigValue should expose the original string via getValue()
                assertEquals("ConfigValue#getValue() must return the original string",
                        original, value.getValue());
            }
        }

        // Additional sanity check – the iterator must report the correct number of elements
        int count = 0;
        for (var it = entrySet.iterator(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals("Iterator must traverse exactly the number of entries", delegate.size(), count);
    }
}

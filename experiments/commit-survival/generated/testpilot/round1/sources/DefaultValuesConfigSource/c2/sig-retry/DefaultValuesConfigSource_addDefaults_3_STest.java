package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#addDefaults(java.util.Map)}.
 */
public class DefaultValuesConfigSource_addDefaults_3_STest {

    @Test
    public void testAddDefaults() {
        // Create the config source under test with an empty initial defaults map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // First set of defaults
        Map<String, String> first = new HashMap<>();
        first.put("key1", "value1");
        first.put("key2", "value2");
        source.addDefaults(first);

        // Verify that the first defaults are present
        Map<String, String> propsAfterFirst = source.getProperties();
        assertEquals("value1", propsAfterFirst.get("key1"));
        assertEquals("value2", propsAfterFirst.get("key2"));
        assertEquals(2, propsAfterFirst.size());

        // Second set of defaults – includes an existing key and a new key
        Map<String, String> second = new HashMap<>();
        second.put("key1", "newValue"); // duplicate key
        second.put("key3", "value3");    // brand‑new key
        source.addDefaults(second);

        // Verify that the original value for the duplicate key is unchanged
        // and that the new key has been added.
        Map<String, String> propsAfterSecond = source.getProperties();
        assertEquals("value1", propsAfterSecond.get("key1")); // unchanged
        assertEquals("value2", propsAfterSecond.get("key2")); // unchanged
        assertEquals("value3", propsAfterSecond.get("key3")); // newly added
        assertEquals(3, propsAfterSecond.size());
    }
}

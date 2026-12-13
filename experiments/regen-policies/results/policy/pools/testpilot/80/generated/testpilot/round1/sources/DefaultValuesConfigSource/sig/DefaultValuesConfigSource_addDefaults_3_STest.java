package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link DefaultValuesConfigSource#addDefaults(java.util.Map)}.
 */
public class DefaultValuesConfigSource_addDefaults_3_STest {

    @Test
    public void testAddDefaults() {
        // Prepare the defaults that the source should contribute
        Map<String, String> defaults = new HashMap<>();
        defaults.put("key1", "default1");
        defaults.put("key2", "default2");

        // Create the DefaultValuesConfigSource with those defaults
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Prepare a target map that already contains one of the keys
        Map<String, String> target = new HashMap<>();
        target.put("key2", "existing2"); // should NOT be overridden
        target.put("key3", "existing3"); // should stay untouched

        // Invoke the method under test
        source.addDefaults(target);

        // Verify that the missing default was added
        assertEquals("default1", target.get("key1"));
        // Verify that an existing entry was NOT overridden
        assertEquals("existing2", target.get("key2"));
        // Verify that unrelated entries remain unchanged
        assertEquals("existing3", target.get("key3"));
        // Verify the final size (3 entries)
        assertEquals(3, target.size());
    }
}

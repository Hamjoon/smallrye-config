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
        // Prepare default values that the source will provide
        Map<String, String> defaultValues = new HashMap<>();
        defaultValues.put("key1", "default1");
        defaultValues.put("key2", "default2");
        defaultValues.put("key3", "default3");

        // Create the DefaultValuesConfigSource with those defaults
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaultValues);

        // Prepare a target map that already contains one of the keys
        Map<String, String> target = new HashMap<>();
        target.put("key2", "alreadyPresent");
        target.put("other", "value");

        // Invoke the method under test – use the static utility method that
        // adds defaults only when the key is not already present.
        DefaultValuesConfigSource.addDefaults(defaultValues, target);
        // If a future version adds an instance method, the call could be:
        // source.addDefaults(target);

        // Verify that existing entries are NOT overwritten
        assertEquals("alreadyPresent", target.get("key2"));

        // Verify that missing default entries are added
        assertEquals("default1", target.get("key1"));
        assertEquals("default3", target.get("key3"));

        // Verify that unrelated entries remain untouched
        assertEquals("value", target.get("other"));

        // Ensure the source's internal defaults map has not been altered
        assertEquals("default1", source.getValue("key1"));
        assertEquals("default2", source.getValue("key2"));
        assertEquals("default3", source.getValue("key3"));
    }
}

package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Fixed test for {@link ConfigValueMapStringView#keySet()}.
 *
 * The original test attempted to use a constructor that does not exist.
 * {@code ConfigValueMapStringView} expects a {@code Map<String,String>} together
 * with a prefix and an ordinal.  This version supplies those arguments and
 * verifies the behaviour of the returned {@code Set<String>} – size, contents,
 * immutability and dynamic reflection of changes in the underlying map.
 */
public class ConfigValueMapStringView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Prepare an underlying map with two entries (raw string values)
        Map<String, String> underlying = new HashMap<>();
        underlying.put("key1", "value1");
        underlying.put("key2", "value2");

        // Create the view – empty prefix and ordinal 0 are sufficient for the test
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying, "", 0);

        // Retrieve the key set
        Set<String> keys = view.keySet();

        // Verify size and contents
        assertEquals("Key set should contain exactly two elements", 2, keys.size());
        assertTrue("Key set should contain 'key1'", keys.contains("key1"));
        assertTrue("Key set should contain 'key2'", keys.contains("key2"));

        // The returned set must be unmodifiable
        try {
            keys.add("key3");
            fail("Adding to the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Changes to the underlying map must be reflected in the view
        underlying.put("key3", "value3");
        assertTrue("Key set should reflect new entry 'key3' added to the underlying map",
                view.keySet().contains("key3"));

        // Removal via the key set must also be unsupported
        try {
            view.keySet().remove("key1");
            fail("Removing from the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

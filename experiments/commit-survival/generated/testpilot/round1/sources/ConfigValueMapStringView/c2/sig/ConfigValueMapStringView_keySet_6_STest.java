package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import org.mockito.Mockito;

public class ConfigValueMapStringView_keySet_6_STest {

    @Test
    public void testKeySet() {
        // Prepare an underlying map with two entries
        Map<String, ConfigValue> underlying = new HashMap<>();
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        underlying.put("key1", cv1);
        underlying.put("key2", cv2);

        // Create the view
        ConfigValueMapStringView view = new ConfigValueMapStringView(underlying);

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
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        underlying.put("key3", cv3);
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

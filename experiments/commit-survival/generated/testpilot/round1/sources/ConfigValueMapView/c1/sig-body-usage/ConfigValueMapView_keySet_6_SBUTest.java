package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigValueMapView_keySet_6_SBUTest {

    @Test
    public void testKeySet() {
        // Prepare a delegate map with a few entries
        Map<String, ConfigValue> delegate = new HashMap<>();

        ConfigValue cv1 = new ConfigValue() {
            public String getName() { return "first"; }
            public String getValue() { return "value1"; }
            public String getConfigSourceName() { return "source1"; }
            public int getConfigSourceOrdinal() { return 100; }
        };
        ConfigValue cv2 = new ConfigValue() {
            public String getName() { return "second"; }
            public String getValue() { return "value2"; }
            public String getConfigSourceName() { return "source2"; }
            public int getConfigSourceOrdinal() { return 200; }
        };

        delegate.put("keyA", cv1);
        delegate.put("keyB", cv2);

        // Create the view
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Obtain the key set from the view
        Set<String> keys = view.keySet();

        // Verify that the key set reflects the delegate's contents
        assertEquals("Key set size should match delegate size", 2, keys.size());
        assertTrue("Key set should contain keyA", keys.contains("keyA"));
        assertTrue("Key set should contain keyB", keys.contains("keyB"));
        assertThat("Key set should contain exactly the expected keys",
                keys, Matchers.containsInAnyOrder("keyA", "keyB"));

        // Adding a new entry to the delegate after the view is created
        ConfigValue cv3 = new ConfigValue() {
            public String getName() { return "third"; }
            public String getValue() { return "value3"; }
            public String getConfigSourceName() { return "source3"; }
            public int getConfigSourceOrdinal() { return 300; }
        };
        delegate.put("keyC", cv3);

        // The view's key set must reflect the change
        assertTrue("Key set should reflect newly added keyC", view.keySet().contains("keyC"));
        assertEquals("Key set size should be updated after adding keyC", 3, view.keySet().size());

        // Ensure the original key set instance reflects the change as well
        assertTrue("Original key set reference should see keyC", keys.contains("keyC"));
        assertEquals("Original key set reference size should be updated", 3, keys.size());
    }
}

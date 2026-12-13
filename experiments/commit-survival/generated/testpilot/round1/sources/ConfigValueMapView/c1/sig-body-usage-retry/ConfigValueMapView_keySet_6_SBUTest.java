package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.ConfigValue as MpConfigValue; // just to avoid accidental import
import org.junit.Test;
import org.hamcrest.Matchers;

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
            @Override
            public String getName() {
                return "first";
            }

            @Override
            public String getValue() {
                return "value1";
            }

            @Override
            public String getSourceName() {
                return "source1";
            }

            @Override
            public int getSourceOrdinal() {
                return 100;
            }
        };

        ConfigValue cv2 = new ConfigValue() {
            @Override
            public String getName() {
                return "second";
            }

            @Override
            public String getValue() {
                return "value2";
            }

            @Override
            public String getSourceName() {
                return "source2";
            }

            @Override
            public int getSourceOrdinal() {
                return 200;
            }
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
            @Override
            public String getName() {
                return "third";
            }

            @Override
            public String getValue() {
                return "value3";
            }

            @Override
            public String getSourceName() {
                return "source3";
            }

            @Override
            public int getSourceOrdinal() {
                return 300;
            }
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

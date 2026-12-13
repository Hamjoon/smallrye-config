package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#size()}.
 */
public class ConfigValueMapStringView_size_1_STest {

    @Test
    public void testSize() {
        // Prepare a backing map with two entries
        Map<String, ConfigValue> backing = new HashMap<>();
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        backing.put("first", cv1);
        backing.put("second", cv2);

        // Create the view and verify the size matches the backing map
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);
        assertEquals("Size should reflect the number of entries in the backing map", 2, view.size());

        // Verify that an empty backing map yields size 0
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(Collections.emptyMap());
        assertEquals("Size of an empty view should be 0", 0, emptyView.size());
    }
}

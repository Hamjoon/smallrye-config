package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

public class ConfigValueMapStringView_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty delegate map and verify that isEmpty() reports true
        Map<String, ConfigValue> emptyDelegate = new HashMap<>();
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyDelegate);
        assertTrue("View should be empty when delegate map is empty", emptyView.isEmpty());

        // Add a mocked ConfigValue to the delegate and verify that isEmpty() reports false
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        emptyDelegate.put("someKey", mockValue);
        assertFalse("View should not be empty after adding an entry to the delegate map", emptyView.isEmpty());
    }
}

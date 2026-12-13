package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

public class ConfigValueMapView_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // Empty map should report empty
        Map<String, ConfigValue> emptyMap = new HashMap<>();
        ConfigValueMapView emptyView = new ConfigValueMapView(emptyMap);
        assertTrue("View of an empty map must be empty", emptyView.isEmpty());

        // Non‑empty map should report not empty
        Map<String, ConfigValue> nonEmptyMap = new HashMap<>();
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        nonEmptyMap.put("someKey", mockValue);
        ConfigValueMapView nonEmptyView = new ConfigValueMapView(nonEmptyMap);
        assertFalse("View of a map containing entries must not be empty", nonEmptyView.isEmpty());
    }
}

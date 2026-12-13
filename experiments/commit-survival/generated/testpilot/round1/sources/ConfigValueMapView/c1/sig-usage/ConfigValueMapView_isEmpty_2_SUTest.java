package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // ----- empty map case -----
        Map<String, ConfigValue> emptyMap = new HashMap<>();
        ConfigValueMapView emptyView = new ConfigValueMapView(emptyMap);
        assertTrue("ConfigValueMapView should be empty when the backing map is empty", emptyView.isEmpty());

        // ----- non‑empty map case -----
        Map<String, ConfigValue> nonEmptyMap = new HashMap<>();
        ConfigValue cv = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();
        nonEmptyMap.put(cv.getName(), cv);

        ConfigValueMapView nonEmptyView = new ConfigValueMapView(nonEmptyMap);
        assertFalse("ConfigValueMapView should not be empty when the backing map contains entries", nonEmptyView.isEmpty());
    }
}

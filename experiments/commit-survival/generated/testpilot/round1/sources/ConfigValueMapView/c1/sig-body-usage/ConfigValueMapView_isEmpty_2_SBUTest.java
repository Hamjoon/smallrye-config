package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

public class ConfigValueMapView_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Case 1: delegate map is empty -> isEmpty() should return true
        Map<String, ConfigValue> emptyDelegate = Collections.emptyMap();
        ConfigValueMapView emptyView = new ConfigValueMapView(emptyDelegate);
        assertTrue("ConfigValueMapView should be empty when delegate map is empty", emptyView.isEmpty());

        // Case 2: delegate map contains at least one entry -> isEmpty() should return false
        Map<String, ConfigValue> nonEmptyDelegate = new HashMap<>();
        nonEmptyDelegate.put("someKey", Mockito.mock(ConfigValue.class));
        ConfigValueMapView nonEmptyView = new ConfigValueMapView(nonEmptyDelegate);
        assertFalse("ConfigValueMapView should not be empty when delegate map has entries", nonEmptyView.isEmpty());
    }
}

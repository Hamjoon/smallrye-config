package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // Empty underlying map – the view should report empty
        Map<String, String> emptyMap = Collections.emptyMap();
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(emptyMap);
        assertTrue("View should be empty when underlying map is empty", emptyView.isEmpty());

        // Non‑empty underlying map – the view should report not empty
        Map<String, String> nonEmptyMap = Collections.singletonMap("key", "value");
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(nonEmptyMap);
        assertFalse("View should not be empty when underlying map has entries", nonEmptyView.isEmpty());
    }
}

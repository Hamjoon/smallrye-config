package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

public class ConfigValueMapStringView_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Case 1: delegate map is empty → isEmpty() should return true
        ConfigValueMapStringView emptyView = new ConfigValueMapStringView(Collections.emptyMap());
        assertTrue("Expected isEmpty() to be true for an empty delegate map", emptyView.isEmpty());

        // Case 2: delegate map contains at least one entry → isEmpty() should return false
        Map<String, ConfigValue> delegate = new HashMap<>();
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        delegate.put("someKey", mockValue);
        ConfigValueMapStringView nonEmptyView = new ConfigValueMapStringView(delegate);
        assertFalse("Expected isEmpty() to be false for a non‑empty delegate map", nonEmptyView.isEmpty());
    }
}

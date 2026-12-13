package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapView_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Arrange – a mock Config that will return an empty map for the given prefix
        Config mockConfig = Mockito.mock(Config.class);
        String prefix = "test.prefix";

        Mockito.when(mockConfig.getConfigValueMap(prefix)).thenReturn(Collections.emptyMap());

        // Act – create the view and query isEmpty()
        ConfigValueMapView emptyView = new ConfigValueMapView(mockConfig, prefix);

        // Assert – the view should report being empty
        assertTrue("ConfigValueMapView should be empty when the underlying map is empty", emptyView.isEmpty());

        // Arrange – now make the mock return a non‑empty map
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Map<String, ConfigValue> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("some.key", mockValue);

        Mockito.when(mockConfig.getConfigValueMap(prefix)).thenReturn(nonEmptyMap);

        // Act – create a new view (or reuse the same reference) and query isEmpty()
        ConfigValueMapView nonEmptyView = new ConfigValueMapView(mockConfig, prefix);

        // Assert – the view should now report being non‑empty
        assertFalse("ConfigValueMapView should not be empty when the underlying map has entries", nonEmptyView.isEmpty());
    }
}

/**
 * Minimal {@code Config} interface required for the test.
 * The real library provides a richer interface in the same package.
 */
interface Config {
    Map<String, ConfigValue> getConfigValueMap(String prefix);
}

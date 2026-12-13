package io.smallrye.config;

import io.smallrye.config.Config;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests for {@link ConfigValueMapView#isEmpty()}.
 */
public class ConfigValueMapView_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Mock a Config instance
        Config config = Mockito.mock(Config.class);

        // -----------------------------------------------------------------
        // Empty case: the underlying Config reports no property names
        // -----------------------------------------------------------------
        Mockito.when(config.getPropertyNames()).thenReturn(Collections.emptySet());
        ConfigValueMapView emptyView = new ConfigValueMapView(config, "");
        assertTrue("Map view should be empty when Config has no property names", emptyView.isEmpty());

        // -----------------------------------------------------------------
        // Non‑empty case: the underlying Config reports at least one property name
        // -----------------------------------------------------------------
        Set<String> names = new HashSet<>(Arrays.asList("some.key"));
        Mockito.when(config.getPropertyNames()).thenReturn(names);
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(config.getConfigValue("some.key")).thenReturn(mockValue);

        ConfigValueMapView nonEmptyView = new ConfigValueMapView(config, "");
        assertFalse("Map view should not be empty when Config has property names", nonEmptyView.isEmpty());
    }
}

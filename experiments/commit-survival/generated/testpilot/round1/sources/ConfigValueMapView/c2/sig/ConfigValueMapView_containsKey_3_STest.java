package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;

/**
 * Tests for {@link ConfigValueMapView#containsKey(Object)}.
 */
public class ConfigValueMapView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Arrange: mock a Config that knows about a single property "existing"
        Config mockConfig = Mockito.mock(Config.class);
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfig.getConfigValue("existing")).thenReturn(mockValue);
        Mockito.when(mockConfig.getConfigValue("missing")).thenReturn(null);

        // Act: create the map view backed by the mocked Config
        ConfigValueMapView view = new ConfigValueMapView(mockConfig);

        // Assert: the view reports the presence of the known key and the absence of an unknown key
        assertTrue("containsKey should return true for a key that exists in the Config", view.containsKey("existing"));
        assertFalse("containsKey should return false for a key that does not exist in the Config", view.containsKey("missing"));
    }
}

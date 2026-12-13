package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigValueMapView_get_5_SUTest {

    @Test
    public void testGet() {
        // Arrange – mock the Config and the ConfigValue it should return
        Config mockConfig = mock(Config.class);
        ConfigValue mockValue = mock(ConfigValue.class);

        // When the config is asked for a known key, return the mock ConfigValue
        when(mockConfig.getValue("known.key", ConfigValue.class)).thenReturn(mockValue);
        // When the config is asked for a numeric key (non‑String), it should be converted to a String
        when(mockConfig.getValue("123", ConfigValue.class)).thenReturn(mockValue);
        // For any other key, the config returns null (default behaviour of the mock)
        when(mockConfig.getValue("unknown.key", ConfigValue.class)).thenReturn(null);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(mockConfig);

        // Act & Assert – known key returns the expected ConfigValue
        assertSame("The view should return the ConfigValue supplied by the Config for a known key",
                mockValue, view.get("known.key"));

        // Act & Assert – unknown key returns null
        assertNull("The view should return null for a key that the underlying Config does not provide",
                view.get("unknown.key"));

        // Act & Assert – non‑String key is converted to its String representation
        assertSame("The view should convert non‑String keys to String before delegating to Config",
                mockValue, view.get(123));
    }
}

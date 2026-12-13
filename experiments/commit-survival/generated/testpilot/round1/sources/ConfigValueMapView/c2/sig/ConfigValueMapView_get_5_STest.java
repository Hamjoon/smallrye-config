package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapView#get(Object)}.
 */
public class ConfigValueMapView_get_5_STest {

    @Test
    public void testGet() {
        // Arrange – create a mock Config that returns a known ConfigValue for a given key
        Config mockConfig = Mockito.mock(Config.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockConfig.getValue("my.key", ConfigValue.class)).thenReturn(expectedValue);

        // The view under test
        ConfigValueMapView view = new ConfigValueMapView(mockConfig);

        // Act – retrieve the value for the existing key
        ConfigValue actualValue = view.get("my.key");

        // Assert – the view should return exactly the ConfigValue supplied by the Config mock
        assertSame("The ConfigValue returned by get() should be the one provided by the Config mock",
                expectedValue, actualValue);

        // Act – request a key that the Config mock does not know about
        ConfigValue missing = view.get("unknown.key");

        // Assert – the view should return null for unknown keys
        assertNull("get() should return null when the underlying Config has no entry for the key", missing);

        // Act – pass a non‑String key (Map contract permits any Object)
        ConfigValue nonStringKey = view.get(123);

        // Assert – the view should also return null for non‑String keys
        assertNull("get() should return null for keys that are not Strings", nonStringKey);
    }
}

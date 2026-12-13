package io.smallrye.config;

import io.smallrye.config.Config;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapView#get(Object)}.
 */
public class ConfigValueMapView_get_5_SUTest {

    @Test
    public void testGet() {
        // Arrange – create a mock Config that returns a known ConfigValue for a given key
        Config mockConfig = Mockito.mock(Config.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        String existingKey = "my.key";

        Mockito.when(mockConfig.getConfigValue(existingKey)).thenReturn(expectedValue);
        // For any other key the mock returns null (default behaviour)

        ConfigValueMapView view = new ConfigValueMapView(mockConfig);

        // Act – retrieve the value for the existing key
        Object actual = view.get(existingKey);

        // Assert – the returned object must be the same ConfigValue that the mock Config supplied
        assertSame("The view should return the ConfigValue supplied by the underlying Config",
                expectedValue, actual);

        // Act – retrieve a value for a key that is not present
        Object missing = view.get("unknown.key");

        // Assert – the view should return null for unknown keys
        assertNull("The view should return null when the underlying Config returns null", missing);

        // Act – retrieve a value using a non‑String key (the implementation should treat it as absent)
        Object nonStringKey = view.get(12345);

        // Assert – non‑String keys are not supported and should result in null
        assertNull("The view should return null for non‑String keys", nonStringKey);
    }
}

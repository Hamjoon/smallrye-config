package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapView_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange – mock the delegate map and a ConfigValue
        @SuppressWarnings("unchecked")
        Map<Object, ConfigValue> delegate = Mockito.mock(Map.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);

        String presentKey = "presentKey";
        String expectedValue = "expectedValue";

        // When the delegate is asked for the present key, return the mocked ConfigValue
        Mockito.when(delegate.get(presentKey)).thenReturn(configValue);
        // The ConfigValue should return the expected string value
        Mockito.when(configValue.getValue()).thenReturn(expectedValue);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Act & Assert – key is present
        assertEquals("The view should return the ConfigValue's value when the key exists",
                expectedValue, view.get(presentKey));

        // Arrange – key is absent (delegate returns null)
        String absentKey = "absentKey";
        Mockito.when(delegate.get(absentKey)).thenReturn(null);

        // Act & Assert – key is absent
        assertNull("The view should return null when the delegate map returns null",
                view.get(absentKey));
    }
}

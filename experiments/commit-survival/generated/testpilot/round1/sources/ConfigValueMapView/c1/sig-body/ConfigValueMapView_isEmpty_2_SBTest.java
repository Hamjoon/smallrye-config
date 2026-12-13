package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapView_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a mock delegate map
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);

        // Scenario 1: delegate reports empty
        Mockito.when(delegate.isEmpty()).thenReturn(true);
        ConfigValueMapView view = new ConfigValueMapView(delegate);
        assertTrue("isEmpty() should return true when delegate is empty", view.isEmpty());

        // Scenario 2: delegate reports not empty
        Mockito.when(delegate.isEmpty()).thenReturn(false);
        assertFalse("isEmpty() should return false when delegate is not empty", view.isEmpty());
    }
}

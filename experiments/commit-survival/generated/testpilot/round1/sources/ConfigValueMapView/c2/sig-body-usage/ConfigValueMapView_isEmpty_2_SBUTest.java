package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#isEmpty()}.
 */
public class ConfigValueMapView_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a mock delegate map
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = (Map<String, ConfigValue>) Mockito.mock(Map.class);

        // Scenario 1: delegate reports empty
        Mockito.when(delegate.isEmpty()).thenReturn(true);
        ConfigValueMapView viewEmpty = new ConfigValueMapView(delegate);
        assertTrue("isEmpty() should return true when the delegate map is empty", viewEmpty.isEmpty());

        // Scenario 2: delegate reports not empty
        Mockito.when(delegate.isEmpty()).thenReturn(false);
        ConfigValueMapView viewNotEmpty = new ConfigValueMapView(delegate);
        assertFalse("isEmpty() should return false when the delegate map is not empty", viewNotEmpty.isEmpty());

        // Verify that the delegate's isEmpty() method was invoked exactly once per view
        Mockito.verify(delegate, Mockito.times(2)).isEmpty();
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#containsKey(Object)}.
 */
public class ConfigValueMapView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Mock the delegate map that ConfigValueMapView wraps
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> delegate = Mockito.mock(Map.class);

        // Create the view with the mocked delegate
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Define behaviour of the mock
        Mockito.when(delegate.containsKey("present")).thenReturn(true);
        Mockito.when(delegate.containsKey("absent")).thenReturn(false);

        // Verify that the view forwards the call correctly
        assertTrue("Key 'present' should be reported as present", view.containsKey("present"));
        assertFalse("Key 'absent' should be reported as absent", view.containsKey("absent"));

        // Verify that the delegate's containsKey method was invoked with the exact arguments
        Mockito.verify(delegate).containsKey("present");
        Mockito.verify(delegate).containsKey("absent");
    }
}

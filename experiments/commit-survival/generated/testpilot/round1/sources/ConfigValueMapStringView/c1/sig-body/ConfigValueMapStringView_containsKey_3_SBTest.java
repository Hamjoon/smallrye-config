package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigValueMapStringView_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Mock the delegate map
        @SuppressWarnings("unchecked")
        Map<String, Object> delegate = Mockito.mock(Map.class);

        // Define behavior for specific keys
        Mockito.when(delegate.containsKey("present")).thenReturn(true);
        Mockito.when(delegate.containsKey("absent")).thenReturn(false);
        Mockito.when(delegate.containsKey(42)).thenReturn(true); // non‑String key

        // Create the view that delegates to the mocked map
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate);

        // Verify that containsKey correctly forwards to the delegate
        assertTrue("Key 'present' should be reported as present", view.containsKey("present"));
        assertFalse("Key 'absent' should be reported as absent", view.containsKey("absent"));
        assertTrue("Non‑String key 42 should be reported as present", view.containsKey(42));
    }
}

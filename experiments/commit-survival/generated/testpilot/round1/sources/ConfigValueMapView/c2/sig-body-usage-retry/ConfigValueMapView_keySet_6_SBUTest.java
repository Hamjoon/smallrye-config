package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_SBUTest {

    @Test
    public void testKeySet() {
        // Arrange: create a delegate map with a couple of entries
        Map<String, ConfigValue> delegate = new HashMap<>();
        ConfigValue valueA = Mockito.mock(ConfigValue.class);
        ConfigValue valueB = Mockito.mock(ConfigValue.class);
        delegate.put("alpha", valueA);
        delegate.put("beta", valueB);

        // Act: create the view and obtain its key set
        ConfigValueMapView view = new ConfigValueMapView(delegate);
        Set<String> keySetFromView = view.keySet();

        // Assert: the key set contains exactly the keys we put in the delegate
        assertEquals("Key set size should match delegate size", delegate.size(), keySetFromView.size());
        assertTrue("Key set should contain 'alpha'", keySetFromView.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySetFromView.contains("beta"));

        // Assert: the returned set is equal to the delegate's key set (instance identity is not required)
        assertEquals("keySet() should return a set equal to the delegate's key set", delegate.keySet(), keySetFromView);

        // Additional sanity check: modifications to the returned set (if supported) affect the delegate.
        // Since the implementation may return an unmodifiable view, we guard against
        // UnsupportedOperationException.
        try {
            keySetFromView.remove("alpha");
            // If removal succeeded, the delegate must reflect the change.
            assertFalse("Delegate should no longer contain 'alpha' after removal via view's keySet",
                    delegate.containsKey("alpha"));
            assertFalse("View's keySet should no longer contain 'alpha' after removal",
                    view.keySet().contains("alpha"));
        } catch (UnsupportedOperationException ignored) {
            // The view may return an unmodifiable set; in that case we simply verify that the
            // delegate still contains the original keys.
            assertTrue("Delegate should still contain 'alpha' when keySet is unmodifiable", delegate.containsKey("alpha"));
        }
    }
}

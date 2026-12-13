package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#size()}.
 */
public class ConfigValueMapView_size_1_SBTest {

    @Test
    public void testSize() {
        // Prepare a delegate map with two entries
        Map<String, ConfigValue> delegate = new HashMap<>();
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        delegate.put("first", mockValue);
        delegate.put("second", mockValue);

        // Create the view wrapping the delegate
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // Verify that size() reflects the delegate's size
        assertEquals("Initial size should match delegate size", 2, view.size());

        // Add another entry to the delegate and verify the view sees the change
        delegate.put("third", mockValue);
        assertEquals("Size should update after delegate modification", 3, view.size());
    }
}

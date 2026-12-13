package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_keySet_6_SBTest {

    @Test
    public void testKeySet() {
        // Arrange: create a delegate map with a few entries
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("first", Mockito.mock(ConfigValue.class));
        delegate.put("second", Mockito.mock(ConfigValue.class));

        // Act: create the view (prefix = empty string, ordinal = 0) and obtain its key set
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);
        Set<String> keySetFromView = view.keySet();

        // Assert: the key set should be equal to the delegate's key set
        assertEquals("Key set size should match delegate size",
                delegate.keySet().size(), keySetFromView.size());
        assertTrue("Key set should contain 'first'", keySetFromView.contains("first"));
        assertTrue("Key set should contain 'second'", keySetFromView.contains("second"));

        // The view should return the exact same Set instance as the delegate (no copy)
        assertSame("keySet() should return the delegate's key set instance",
                delegate.keySet(), keySetFromView);
    }
}

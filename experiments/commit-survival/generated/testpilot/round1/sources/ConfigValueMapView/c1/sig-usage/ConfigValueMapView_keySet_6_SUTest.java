package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.Arrays;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValueMapView#keySet()}.
 */
public class ConfigValueMapView_keySet_6_SUTest {

    @Test
    public void testKeySet() {
        // Arrange – create a backing map with two distinct keys
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("first.key", Mockito.mock(ConfigValue.class));
        backingMap.put("second.key", Mockito.mock(ConfigValue.class));

        // Act – create the view and obtain its key set
        ConfigValueMapView view = new ConfigValueMapView(backingMap);
        Set<String> keySet = view.keySet();

        // Assert – the key set reflects exactly the keys of the backing map
        assertEquals("The key set should contain exactly two entries", 2, keySet.size());
        assertTrue("The key set should contain 'first.key'", keySet.contains("first.key"));
        assertTrue("The key set should contain 'second.key'", keySet.contains("second.key"));
        assertTrue("The key set should contain only the expected keys",
                keySet.containsAll(Arrays.asList("first.key", "second.key")));
    }
}

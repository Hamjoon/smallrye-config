package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.ConfigValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#containsKey(Object)}.
 */
public class ConfigValueMapView_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a map that knows about a single property "existing"
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("existing", mockValue); // present key
        // "missing" key is simply not put into the map

        // Act: create the map view backed by the prepared map
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Assert: the view reports the presence of the known key and the absence of an unknown key
        assertTrue("containsKey should return true for a key that exists in the Config",
                view.containsKey("existing"));
        assertFalse("containsKey should return false for a key that does not exist in the Config",
                view.containsKey("missing"));
    }
}

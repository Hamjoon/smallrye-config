package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class ConfigValueMapView_keySet_6_SUTest {

    @Test
    public void testKeySet() {
        // Arrange – create a backing map with two entries
        Map<String, ConfigValue> backing = new HashMap<>();
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        backing.put("first", cv1);
        backing.put("second", cv2);

        // Act – create the view and obtain its key set
        ConfigValueMapView view = new ConfigValueMapView(backing);
        Set<String> keys = view.keySet();

        // Assert – the key set contains exactly the expected keys
        assertThat(keys, containsInAnyOrder("first", "second"));
        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("first", "second")));
    }
}

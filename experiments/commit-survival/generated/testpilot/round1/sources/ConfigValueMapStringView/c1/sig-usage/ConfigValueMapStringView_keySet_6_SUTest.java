package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigValueMapStringView#keySet()}.
 */
public class ConfigValueMapStringView_keySet_6_SUTest {

    @Test
    public void testKeySet() {
        // Prepare a backing map with mocked ConfigValue instances
        Map<String, ConfigValue> backing = new HashMap<>();

        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");
        backing.put("key1", cv1);

        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn("value2");
        backing.put("key2", cv2);

        // Create the view under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);

        // Retrieve the key set from the view
        Set<String> keySet = view.keySet();

        // Verify that the key set contains exactly the keys we put in the backing map
        assertThat(keySet, Matchers.containsInAnyOrder("key1", "key2"));

        // Verify that the returned set is equal to the backing map's key set
        assertEquals(backing.keySet(), keySet);
    }
}

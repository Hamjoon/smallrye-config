package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigValueMapView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // Mock the Config and ConfigValue objects
        Config config = mock(Config.class);
        ConfigValue cv1 = mock(ConfigValue.class);
        ConfigValue cv2 = mock(ConfigValue.class);

        // Define the behaviour of the ConfigValue mocks
        when(cv1.getName()).thenReturn("key1");
        when(cv1.getValue()).thenReturn("value1");
        when(cv2.getName()).thenReturn("key2");
        when(cv2.getValue()).thenReturn("value2");

        // Define the behaviour of the Config mock
        Set<String> propertyNames = new HashSet<>(Arrays.asList("key1", "key2"));
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("key1")).thenReturn(cv1);
        when(config.getConfigValue("key2")).thenReturn(cv2);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(config);

        // Exercise entrySet()
        Set<Map.Entry<String, String>> entrySet = view.entrySet();

        // Verify the set size
        assertEquals(2, entrySet.size());

        // Verify that the set contains the expected entries (order‑independent)
        assertThat(entrySet, containsInAnyOrder(
                allOf(hasProperty("key", equalTo("key1")), hasProperty("value", equalTo("value1"))),
                allOf(hasProperty("key", equalTo("key2")), hasProperty("value", equalTo("value2")))
        ));

        // Verify that the underlying Config mock was queried as expected
        verify(config).getPropertyNames();
        verify(config).getConfigValue("key1");
        verify(config).getConfigValue("key2");
        verifyNoMoreInteractions(config);
    }
}

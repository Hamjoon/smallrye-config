package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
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
        // Mock the ConfigValue objects
        ConfigValue cv1 = mock(ConfigValue.class);
        ConfigValue cv2 = mock(ConfigValue.class);

        // Define the behaviour of the ConfigValue mocks
        when(cv1.getName()).thenReturn("key1");
        when(cv1.getValue()).thenReturn("value1");
        when(cv2.getName()).thenReturn("key2");
        when(cv2.getValue()).thenReturn("value2");

        // Build the map that the view will wrap
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("key1", cv1);
        backingMap.put("key2", cv2);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Exercise entrySet()
        Set<Map.Entry<String, String>> entrySet = view.entrySet();

        // Verify the set size
        assertEquals(2, entrySet.size());

        // Verify that the set contains the expected entries (order‑independent)
        assertThat(entrySet, containsInAnyOrder(
                allOf(hasProperty("key", equalTo("key1")), hasProperty("value", equalTo("value1"))),
                allOf(hasProperty("key", equalTo("key2")), hasProperty("value", equalTo("value2")))
        ));

        // Verify that the ConfigValue mocks were queried as expected
        verify(cv1).getValue();
        verify(cv2).getValue();
        verifyNoMoreInteractions(cv1, cv2);
    }
}

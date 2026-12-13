package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests for {@link ConfigValueMapView#entrySet()}.
 */
public class ConfigValueMapView_entrySet_7_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create mock ConfigValue objects with distinct values
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");
        Mockito.when(cv2.getValue()).thenReturn("value2");

        // Underlying map that the view will wrap
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("key1", cv1);
        backingMap.put("key2", cv2);

        // Create the view
        ConfigValueMapView view = new ConfigValueMapView(backingMap);

        // Act: obtain the entry set from the view
        Set<Map.Entry<String, String>> entrySet = view.entrySet();

        // Assert: the entry set reflects the underlying map correctly
        assertThat(entrySet, Matchers.hasSize(2));

        // Convert the entry set to a regular map for easy verification
        Map<String, String> resultMap = entrySet.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // Expected map
        Map<String, String> expected = new HashMap<>();
        expected.put("key1", "value1");
        expected.put("key2", "value2");

        assertEquals("The entrySet should contain the correct key‑value pairs", expected, resultMap);

        // Verify that the entry set is backed by the original map (changes are reflected)
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv3.getValue()).thenReturn("value3");
        backingMap.put("key3", cv3);

        // The view should now see the new entry
        assertThat(view.entrySet(), Matchers.hasSize(3));
        assertEquals("value3", view.get("key3"));
    }
}

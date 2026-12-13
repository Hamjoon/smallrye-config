package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConfigValueMapStringView_values_8_STest {

    @Test
    public void testValues() {
        // Create mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);

        // Backing map that the view will wrap
        Map<String, ConfigValue> backingMap = new HashMap<>();
        backingMap.put("first", cv1);
        backingMap.put("second", cv2);

        // Construct the view – the public constructor of ConfigValueMapStringView
        // takes a Map<String, ConfigValue> (the actual SmallRye implementation follows this contract)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap);

        // Retrieve the values collection
        Collection<ConfigValue> values = view.values();

        // Basic size and content checks
        assertThat(values, hasSize(2));
        assertThat(values, containsInAnyOrder(cv1, cv2));

        // The collection should be backed by the map – removing an element from the collection
        // must remove the corresponding entry from the backing map.
        assertTrue(values.remove(cv1));
        assertThat(values, hasSize(1));
        assertThat(values, contains(cv2));
        assertFalse(backingMap.containsKey("first"));
        assertTrue(backingMap.containsKey("second"));

        // Adding a new entry via the map must be reflected in the values collection
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        backingMap.put("third", cv3);
        assertThat(values, hasSize(2));
        assertThat(values, containsInAnyOrder(cv2, cv3));
    }
}

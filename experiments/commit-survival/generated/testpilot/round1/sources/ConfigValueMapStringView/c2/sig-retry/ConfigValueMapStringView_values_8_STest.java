package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConfigValueMapStringView_values_8_STest {

    @Test
    public void testValues() {
        // Backing map that the view will wrap – it stores raw String values
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("first", "v1");
        backingMap.put("second", "v2");

        // Construct the view – the public constructor expects (Map<String,String>, String prefix, int index)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backingMap, "", 0);

        // Retrieve the values collection
        Collection<ConfigValue> values = view.values();

        // Basic size and content checks (compare the underlying values)
        assertThat(values, hasSize(2));
        List<String> rawValues = values.stream()
                .map(ConfigValue::getValue)
                .collect(Collectors.toList());
        assertThat(rawValues, containsInAnyOrder("v1", "v2"));

        // The collection should be backed by the map – removing an element from the collection
        // must remove the corresponding entry from the backing map.
        ConfigValue toRemove = values.stream()
                .filter(cv -> "v1".equals(cv.getValue()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected value not found"));
        assertTrue(values.remove(toRemove));
        assertThat(values, hasSize(1));
        List<String> remaining = values.stream()
                .map(ConfigValue::getValue)
                .collect(Collectors.toList());
        assertThat(remaining, contains("v2"));
        assertFalse(backingMap.containsKey("first"));
        assertTrue(backingMap.containsKey("second"));

        // Adding a new entry via the map must be reflected in the values collection
        backingMap.put("third", "v3");
        assertThat(values, hasSize(2));
        List<String> afterAdd = values.stream()
                .map(ConfigValue::getValue)
                .collect(Collectors.toList());
        assertThat(afterAdd, containsInAnyOrder("v2", "v3"));
    }
}

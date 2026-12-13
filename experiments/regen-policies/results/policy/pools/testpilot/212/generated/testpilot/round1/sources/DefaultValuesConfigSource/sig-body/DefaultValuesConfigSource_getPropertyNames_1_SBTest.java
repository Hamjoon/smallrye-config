package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.Arrays;

public class DefaultValuesConfigSource_getPropertyNames_1_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with known entries
        Map<String, String> props = new HashMap<>();
        props.put("first.key", "firstValue");
        props.put("second.key", "secondValue");
        props.put("third.key", "thirdValue");

        // Act: instantiate the config source and retrieve the property names
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(props);
        Set<String> propertyNames = configSource.getPropertyNames();

        // Assert: the returned set contains exactly the keys we supplied
        assertEquals("The size of the property name set should match the map size", props.size(), propertyNames.size());
        assertTrue("The property name set should contain all expected keys",
                propertyNames.containsAll(Arrays.asList("first.key", "second.key", "third.key")));
        // Also ensure no unexpected keys are present
        assertTrue("The property name set should not contain unknown keys",
                !propertyNames.contains("unknown.key"));
    }
}

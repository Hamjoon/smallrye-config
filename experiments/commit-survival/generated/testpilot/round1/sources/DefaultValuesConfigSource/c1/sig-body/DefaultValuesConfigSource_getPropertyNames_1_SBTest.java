package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DefaultValuesConfigSource_getPropertyNames_1_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a few entries
        Map<String, String> props = new HashMap<>();
        props.put("first.key", "firstValue");
        props.put("second.key", "secondValue");
        props.put("third.key", "thirdValue");

        // Act: create the config source and retrieve the property names
        DefaultValuesConfigSource configSource = new DefaultValuesConfigSource(props);
        Set<String> propertyNames = configSource.getPropertyNames();

        // Assert: the returned set contains exactly the keys we supplied
        assertEquals("The size of the property name set should match the map size", props.size(),
                propertyNames.size());
        assertTrue("The property name set should contain all keys from the original map",
                propertyNames.containsAll(props.keySet()));

        // Additionally verify that the returned set is a view of the internal key set
        // (i.e., changes to the original map after construction should not affect the source)
        props.put("new.key", "newValue");
        assertFalse("Adding a new entry to the original map should not appear in the source's key set",
                propertyNames.contains("new.key"));
    }
}

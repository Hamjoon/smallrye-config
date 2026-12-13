package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a few entries
        Map<String, String> props = new HashMap<>();
        props.put("first.key", "firstValue");
        props.put("second.key", "secondValue");
        props.put("third.key", "thirdValue");

        // Act: create the config source and retrieve the property names
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(props);
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the returned set matches the keys of the original map
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The set size must match the number of keys", 3, propertyNames.size());
        assertThat("The set must contain exactly the map keys",
                propertyNames,
                Matchers.containsInAnyOrder("first.key", "second.key", "third.key"));
    }
}

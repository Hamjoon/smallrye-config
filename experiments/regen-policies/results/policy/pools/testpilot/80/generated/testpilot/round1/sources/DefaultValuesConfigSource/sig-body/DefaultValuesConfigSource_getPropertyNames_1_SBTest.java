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
        // Prepare a map with a few entries
        Map<String, String> props = new HashMap<>();
        props.put("first.key", "firstValue");
        props.put("second.key", "secondValue");
        props.put("third.key", "thirdValue");

        // Create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(props);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set matches the original map's key set
        assertEquals("The returned set should be exactly the map's key set", props.keySet(), propertyNames);
        // Additionally, use a Hamcrest matcher for clearer failure messages
        assertThat(propertyNames, Matchers.containsInAnyOrder("first.key", "second.key", "third.key"));
    }
}

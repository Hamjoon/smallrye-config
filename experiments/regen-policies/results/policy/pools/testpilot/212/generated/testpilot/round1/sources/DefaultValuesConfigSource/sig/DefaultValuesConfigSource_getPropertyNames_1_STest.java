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
public class DefaultValuesConfigSource_getPropertyNames_1_STest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a few default properties
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "valueOne");
        defaults.put("my.prop.two", "valueTwo");
        defaults.put("my.prop.three", "valueThree");

        // Act: instantiate the config source and retrieve the property names
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the set contains exactly the keys we supplied
        assertEquals("Unexpected number of property names", 3, propertyNames.size());
        assertThat(propertyNames, Matchers.containsInAnyOrder(
                "my.prop.one", "my.prop.two", "my.prop.three"));

        // Additionally verify that the returned set is unmodifiable
        try {
            propertyNames.add("new.prop");
            fail("Expected UnsupportedOperationException when modifying the returned set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

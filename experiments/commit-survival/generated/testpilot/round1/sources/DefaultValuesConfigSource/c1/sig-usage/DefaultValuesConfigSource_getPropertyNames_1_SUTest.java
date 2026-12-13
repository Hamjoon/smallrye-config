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
public class DefaultValuesConfigSource_getPropertyNames_1_SUTest {

    @Test
    public void testGetPropertyNames() {
        // ------------------------------------------------------------
        // Arrange – create a source with a known set of default values
        // ------------------------------------------------------------
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "value1");
        defaults.put("my.prop.two", "value2");
        defaults.put("my.prop.three", "value3");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // ------------------------------------------------------------
        // Act – obtain the property names from the source
        // ------------------------------------------------------------
        Set<String> propertyNames = source.getPropertyNames();

        // ------------------------------------------------------------
        // Assert – the set contains exactly the keys we supplied
        // ------------------------------------------------------------
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The set must contain exactly three entries", 3, propertyNames.size());
        assertThat("The set must contain the expected property names",
                propertyNames, Matchers.containsInAnyOrder("my.prop.one", "my.prop.two", "my.prop.three"));

        // ------------------------------------------------------------
        // Additional contract checks – the returned set should be immutable
        // ------------------------------------------------------------
        try {
            propertyNames.add("another.prop");
            fail("The set returned by getPropertyNames() is expected to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the source still reports the original names after the failed mutation
        assertThat("The source must still report the original property names after an attempted mutation",
                source.getPropertyNames(),
                Matchers.containsInAnyOrder("my.prop.one", "my.prop.two", "my.prop.three"));
    }
}

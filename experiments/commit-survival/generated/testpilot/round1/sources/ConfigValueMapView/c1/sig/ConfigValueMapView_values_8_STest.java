package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#values()}.
 */
public class ConfigValueMapView_values_8_STest {

    @Test
    public void testValues() {
        // Prepare a deterministic backing map
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("first", "one");
        backing.put("second", "two");

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(backing);

        // Obtain the values collection
        Collection<String> values = view.values();

        // Verify the collection reflects the backing map's values
        assertEquals("Unexpected number of values", 2, values.size());
        assertThat("Values are not as expected", values, Matchers.contains("one", "two"));

        // The collection returned by values() should be unmodifiable
        try {
            values.add("three");
            fail("Expected UnsupportedOperationException when modifying the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

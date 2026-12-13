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
        // Prepare a backing map with a deterministic iteration order
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("first", "one");
        backing.put("second", "two");

        // Create the view – the constructor that accepts a Map is package‑private,
        // but the test class lives in the same package, so we can access it.
        ConfigValueMapView view = new ConfigValueMapView(backing);

        // The values collection should reflect the current state of the backing map
        Collection<String> values = view.values();

        // Verify that the collection contains exactly the values we put in the map
        assertThat(values, Matchers.containsInAnyOrder("one", "two"));
        assertEquals(backing.size(), values.size());

        // Adding a new entry to the backing map must be visible through the view
        backing.put("third", "three");
        assertTrue(values.contains("three"));
        assertEquals(3, values.size());

        // Removing an entry from the backing map must disappear from the view
        backing.remove("first");
        assertFalse(values.contains("one"));
        assertEquals(2, values.size());

        // The collection returned by values() must be unmodifiable
        try {
            values.add("illegal");
            fail("Expected UnsupportedOperationException when adding to values() collection");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        try {
            values.remove("two");
            fail("Expected UnsupportedOperationException when removing from values() collection");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}

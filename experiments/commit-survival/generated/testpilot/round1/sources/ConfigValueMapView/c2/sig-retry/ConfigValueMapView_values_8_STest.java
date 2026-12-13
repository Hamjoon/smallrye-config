package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValueMapView#values()}.
 */
public class ConfigValueMapView_values_8_STest {

    /**
     * Simple {@link ConfigValue} implementation used only for the purpose of this test.
     */
    private static ConfigValue cv(final String name, final String value) {
        return new ConfigValue() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getValue() {
                return value;
            }

            @Override
            public String getSourceName() {
                return null;
            }

            @Override
            public int getSourceOrdinal() {
                return 0;
            }

            @Override
            public org.eclipse.microprofile.config.spi.ConfigSource getConfigSource() {
                return null;
            }
        };
    }

    @Test
    public void testValues() {
        // Prepare a backing map with a deterministic iteration order
        Map<String, ConfigValue> backing = new LinkedHashMap<>();
        backing.put("first", cv("first", "one"));
        backing.put("second", cv("second", "two"));

        // Create the view – the constructor that accepts a Map is package‑private,
        // but the test class lives in the same package, so we can access it.
        ConfigValueMapView view = new ConfigValueMapView(backing);

        // The values collection should reflect the current state of the backing map
        Collection<String> values = view.values();

        // Verify that the collection contains exactly the values we put in the map
        assertThat(values, containsInAnyOrder("one", "two"));
        assertEquals(backing.size(), values.size());

        // Adding a new entry to the backing map must be visible through the view
        backing.put("third", cv("third", "three"));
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

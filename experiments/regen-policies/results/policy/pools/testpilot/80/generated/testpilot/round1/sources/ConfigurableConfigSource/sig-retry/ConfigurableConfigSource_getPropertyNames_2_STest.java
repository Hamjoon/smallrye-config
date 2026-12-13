package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Test that verifies the {@code getPropertyNames()} implementation of a
 * {@link ConfigurableConfigSource}.  The test uses a minimal in‑memory
 * subclass of {@link ConfigurableConfigSource} that stores its data in a
 * {@link HashMap}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_STest {

    /**
     * A minimal in‑memory implementation of {@link ConfigurableConfigSource}
     * that stores properties in a {@link HashMap}.  Extending the abstract
     * {@code ConfigurableConfigSource} (instead of implementing it) matches
     * the actual API where {@code ConfigurableConfigSource} is a class, not
     * an interface.
     */
    private static class SimpleConfigSource extends ConfigurableConfigSource {
        private final Map<String, String> data = new HashMap<>();

        @Override
        public Set<String> getPropertyNames() {
            // Return an unmodifiable view to mimic typical ConfigSource behaviour
            return Collections.unmodifiableSet(data.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return data.get(propertyName);
        }

        @Override
        public void setProperty(String name, String value) {
            if (value == null) {
                data.remove(name);
            } else {
                data.put(name, value);
            }
        }

        @Override
        public String getName() {
            return "simple";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testGetPropertyNames() {
        ConfigurableConfigSource source = new SimpleConfigSource();

        // Populate the source with three distinct properties
        source.setProperty("alpha", "1");
        source.setProperty("beta", "2");
        source.setProperty("gamma", "3");

        // Retrieve the property names and verify they match the inserted keys
        Set<String> names = source.getPropertyNames();
        assertEquals("Expected three property names", 3, names.size());
        assertTrue("Missing expected property name 'alpha'", names.contains("alpha"));
        assertTrue("Missing expected property name 'beta'", names.contains("beta"));
        assertTrue("Missing expected property name 'gamma'", names.contains("gamma"));

        // Remove one property and ensure the change is reflected
        source.setProperty("beta", null);
        Set<String> afterRemoval = source.getPropertyNames();
        assertEquals("Expected two property names after removal", 2, afterRemoval.size());
        assertFalse("Property name 'beta' should have been removed", afterRemoval.contains("beta"));
        assertTrue("Missing expected property name 'alpha' after removal", afterRemoval.contains("alpha"));
        assertTrue("Missing expected property name 'gamma' after removal", afterRemoval.contains("gamma"));
    }
}

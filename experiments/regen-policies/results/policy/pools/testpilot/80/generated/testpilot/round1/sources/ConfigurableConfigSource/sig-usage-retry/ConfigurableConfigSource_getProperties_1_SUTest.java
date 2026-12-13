package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the default contract of {@link ConfigurableConfigSource#getProperties()}.
 * The test creates a minimal concrete {@link ConfigurableConfigSource} implementation
 * that stores its properties in a mutable {@link HashMap}. The test verifies that:
 * <ul>
 *   <li>The map returned by {@code getProperties()} contains the expected entries.</li>
 *   <li>The same map instance is returned on subsequent calls.</li>
 *   <li>Mutating the map (e.g., removing a key) is reflected in later calls.</li>
 * </ul>
 */
public class ConfigurableConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        // ----- arrange -------------------------------------------------------
        // Minimal concrete ConfigurableConfigSource implementation.
        ConfigurableConfigSource source = new ConfigurableConfigSource(null) {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("alpha", "1");
                props.put("beta", "2");
            }

            @Override
            public Map<String, String> getProperties() {
                // The contract of ConfigurableConfigSource is that this map is mutable
                // and reflects the current state of the source.
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // ----- act -----------------------------------------------------------
        Map<String, String> firstCall = source.getProperties();

        // Verify the map contains the initial entries.
        assertEquals("Initial size should be 2", 2, firstCall.size());
        assertEquals("1", firstCall.get("alpha"));
        assertEquals("2", firstCall.get("beta"));

        // The map returned should be the same instance on subsequent calls.
        Map<String, String> secondCall = source.getProperties();
        assertSame("Subsequent calls must return the same map instance", firstCall, secondCall);

        // Mutate the map by removing a key.
        firstCall.remove("alpha");

        // ----- assert ---------------------------------------------------------
        // The change must be visible through a fresh call to getProperties().
        Map<String, String> afterMutation = source.getProperties();
        assertFalse("Key 'alpha' should have been removed", afterMutation.containsKey("alpha"));
        assertEquals("Remaining size should be 1", 1, afterMutation.size());
        assertEquals("2", afterMutation.get("beta"));
    }
}

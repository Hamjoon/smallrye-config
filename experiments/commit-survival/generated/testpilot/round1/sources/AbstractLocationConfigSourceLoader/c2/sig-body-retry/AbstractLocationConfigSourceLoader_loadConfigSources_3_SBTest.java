package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_3_SBTest {

    /**
     * Concrete test implementation that records the arguments passed to the
     * {@code loadConfigSources(String[], int, ClassLoader)} overload.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        String[] receivedLocations;
        int receivedOrdinal;
        ClassLoader receivedClassLoader;

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            this.receivedLocations = locations;
            this.receivedOrdinal = ordinal;
            this.receivedClassLoader = classLoader;
            // The actual ConfigSource objects are irrelevant for this test
            return Collections.emptyList();
        }
    }

    @Test
    public void testLoadConfigSources() {
        // Create the concrete subclass instance
        TestLoader loader = new TestLoader();

        // ---- Scenario 1: non‑null location ----
        String location = "test-location.properties";
        int ordinal = 123;
        ClassLoader cl = getClass().getClassLoader();

        List<ConfigSource> result1 = loader.loadConfigSources(location, ordinal, cl);
        // The method should delegate to the array overload and return the list from that overload
        assertNotNull("Result list must not be null", result1);
        assertTrue("Result list should be empty", result1.isEmpty());

        // Verify that the array overload received the correct arguments
        assertNotNull("Locations array must not be null for non‑null location", loader.receivedLocations);
        assertEquals("Locations array must contain exactly one element", 1, loader.receivedLocations.length);
        assertEquals("Location element must match the supplied location", location, loader.receivedLocations[0]);
        assertEquals("Ordinal must be passed unchanged", ordinal, loader.receivedOrdinal);
        assertSame("ClassLoader must be passed unchanged", cl, loader.receivedClassLoader);

        // ---- Scenario 2: null location ----
        loader.receivedLocations = null; // reset
        loader.receivedOrdinal = -1;
        loader.receivedClassLoader = null;

        List<ConfigSource> result2 = loader.loadConfigSources(null, ordinal, cl);
        assertNotNull("Result list must not be null when location is null", result2);
        assertTrue("Result list should be empty when location is null", result2.isEmpty());

        // For a null location the array overload should receive a null array
        assertNull("Locations array must be null when supplied location is null", loader.receivedLocations);
        assertEquals("Ordinal must still be passed unchanged", ordinal, loader.receivedOrdinal);
        assertSame("ClassLoader must still be passed unchanged", cl, loader.receivedClassLoader);
    }
}

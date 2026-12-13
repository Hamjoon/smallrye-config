package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code loadConfigSources(String, int)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test verifies that the method
 * correctly delegates to {@code loadConfigSources(String[], int)} and that it
 * handles both a non‑null and a {@code null} location argument.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_SBTest {

    @Test
    public void testLoadConfigSources() {
        // A concrete subclass that records the arguments received by the array‑based method
        class TestLoader extends AbstractLocationConfigSourceLoader {
            String[] receivedLocations;
            int receivedOrdinal;

            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                this.receivedLocations = locations;
                this.receivedOrdinal = ordinal;
                // Return a list containing a dummy ConfigSource so the caller gets a non‑empty result
                ConfigSource dummy = Mockito.mock(ConfigSource.class);
                return Collections.singletonList(dummy);
            }

            // The abstract method required by AbstractLocationConfigSourceLoader
            @Override
            protected List<ConfigSource> loadConfigSource(URL url, int ordinal) {
                // Not needed for this test – return an empty list
                return Collections.emptyList();
            }
        }

        TestLoader loader = new TestLoader();

        // -------------------------------------------------
        // 1. Non‑null location – should be wrapped in a single‑element array
        // -------------------------------------------------
        List<ConfigSource> result = loader.loadConfigSources("myLocation", 123);
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list must contain exactly one ConfigSource", 1, result.size());

        // Verify that the array‑based method received the expected arguments
        assertThat("Array argument should contain the supplied location",
                loader.receivedLocations, Matchers.arrayContaining("myLocation"));
        assertEquals("Ordinal should be passed unchanged", 123, loader.receivedOrdinal);

        // -------------------------------------------------
        // 2. Null location – should result in a null array argument
        // -------------------------------------------------
        // Reset captured values
        loader.receivedLocations = null;
        loader.receivedOrdinal = -1;

        // Cast null to String to disambiguate the overload
        List<ConfigSource> nullResult = loader.loadConfigSources((String) null, 456);
        assertNotNull("Result list must not be null when location is null", nullResult);
        assertEquals("Result list must still contain exactly one ConfigSource", 1, nullResult.size());

        // The array‑based method should receive a null array when the location is null
        assertNull("Array argument must be null when location is null", loader.receivedLocations);
        assertEquals("Ordinal should be passed unchanged for null location", 456, loader.receivedOrdinal);
    }
}

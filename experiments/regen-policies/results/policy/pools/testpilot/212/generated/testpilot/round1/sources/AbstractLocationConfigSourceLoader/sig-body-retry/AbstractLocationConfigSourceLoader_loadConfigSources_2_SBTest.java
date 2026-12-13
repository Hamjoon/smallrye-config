package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.net.URL;
import org.mockito.Mockito;

/**
 * Tests the protected {@code loadConfigSources(String, int)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test verifies that the method
 * correctly delegates to the {@code loadConfigSources(String[], int)} overload,
 * passing a single‑element array when the location is non‑null and {@code null}
 * when the location itself is {@code null}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_2_SBTest {

    /**
     * Concrete subclass exposing the protected method and capturing the arguments
     * passed to the array‑based overload.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a dummy ConfigSource list so the caller receives a non‑null result.
            ConfigSource dummy = Mockito.mock(ConfigSource.class);
            return Collections.singletonList(dummy);
        }

        // The abstract method required by AbstractLocationConfigSourceLoader.
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not needed for this test – return null.
            return null;
        }

        /** Exposes the protected single‑argument overload for testing. */
        List<ConfigSource> invoke(String location, int ordinal) {
            return super.loadConfigSources(location, ordinal);
        }
    }

    @Test
    public void testLoadConfigSources() {
        TestLoader loader = new TestLoader();

        // 1. Non‑null location should be wrapped in a single‑element array.
        List<ConfigSource> result1 = loader.invoke("myLocation", 123);
        assertNotNull("Result list must not be null", result1);
        assertEquals("Result list size", 1, result1.size());
        assertNotNull("Captured locations array must not be null", loader.capturedLocations);
        assertEquals("Captured locations length", 1, loader.capturedLocations.length);
        assertEquals("Captured location value", "myLocation", loader.capturedLocations[0]);
        assertEquals("Captured ordinal", 123, loader.capturedOrdinal);

        // 2. Null location should result in a null array being passed.
        List<ConfigSource> result2 = loader.invoke(null, 456);
        assertNotNull("Result list must not be null", result2);
        assertEquals("Result list size", 1, result2.size());
        assertNull("Captured locations array must be null when location is null", loader.capturedLocations);
        assertEquals("Captured ordinal for null location", 456, loader.capturedOrdinal);
    }
}

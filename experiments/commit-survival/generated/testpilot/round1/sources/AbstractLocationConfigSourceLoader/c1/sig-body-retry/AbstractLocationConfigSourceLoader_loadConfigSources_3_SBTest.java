package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_3_SBTest {

    /**
     * Concrete subclass that records the arguments received by the
     * {@code loadConfigSources(String[],int,ClassLoader)} implementation
     * and returns an empty list.  The abstract methods required by
     * {@link AbstractLocationConfigSourceLoader} are stubbed with minimal
     * implementations.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        String[] capturedLocations;
        int capturedOrdinal;
        ClassLoader capturedClassLoader;

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            this.capturedClassLoader = classLoader;
            // The actual ConfigSource objects are irrelevant for this test.
            return Collections.emptyList();
        }

        // -----------------------------------------------------------------
        // Stub implementations for the abstract members of the parent class.
        // -----------------------------------------------------------------
        @Override
        protected String getFileExtension() {
            // Not used by the protected method we are testing.
            return "test";
        }

        @Override
        protected ConfigSource loadConfigSource(String location, int ordinal, ClassLoader classLoader) {
            // Return a dummy ConfigSource – the concrete value is never inspected.
            return Mockito.mock(ConfigSource.class);
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Return a dummy ConfigSource – the concrete value is never inspected.
            return Mockito.mock(ConfigSource.class);
        }

        /**
         * Public wrapper that simply forwards to the protected method under test.
         */
        public List<ConfigSource> invokeLoad(String location, int ordinal, ClassLoader classLoader) {
            return super.loadConfigSources(location, ordinal, classLoader);
        }
    }

    @Test
    public void testLoadConfigSources() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // --------------------------------------------------------------
        // 1. Non‑null location – the method must wrap it into a single‑element array.
        // --------------------------------------------------------------
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.invokeLoad("myLocation", 123, cl);

        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty (stub implementation)", result.isEmpty());

        assertNotNull("Captured locations array must not be null for non‑null input", loader.capturedLocations);
        assertEquals("Captured locations array must contain exactly one element", 1, loader.capturedLocations.length);
        assertEquals("The single captured location must match the supplied value", "myLocation", loader.capturedLocations[0]);
        assertEquals("Ordinal must be forwarded unchanged", 123, loader.capturedOrdinal);
        assertSame("ClassLoader must be forwarded unchanged", cl, loader.capturedClassLoader);

        // --------------------------------------------------------------
        // 2. Null location – the method must pass a null array to the delegate.
        // --------------------------------------------------------------
        loader = new TestLoader(); // reset captured state
        result = loader.invokeLoad(null, 456, cl);

        assertNotNull("Result list must not be null when location is null", result);
        assertTrue("Result list should still be empty (stub implementation)", result.isEmpty());

        assertNull("Captured locations array must be null when input location is null", loader.capturedLocations);
        assertEquals("Ordinal must be forwarded unchanged for null location", 456, loader.capturedOrdinal);
        assertSame("ClassLoader must be forwarded unchanged for null location", cl, loader.capturedClassLoader);
    }
}

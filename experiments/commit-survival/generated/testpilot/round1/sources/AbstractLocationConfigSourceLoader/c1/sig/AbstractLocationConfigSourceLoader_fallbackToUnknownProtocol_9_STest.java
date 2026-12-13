package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code fallbackToUnknownProtocol}
     * method for testing.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        public Iterable<ConfigSource> loadConfigSources(ClassLoader classLoader) {
            // not needed for this test
            return null;
        }

        @Override
        public Iterable<ConfigSource> loadConfigSources(URI uri, int ordinal, ClassLoader classLoader) {
            // not needed for this test
            return null;
        }

        List<ConfigSource> invokeFallback(URI uri, int ordinal, ClassLoader classLoader) {
            return fallbackToUnknownProtocol(uri, ordinal, classLoader);
        }
    }

    @Test
    public void testFallbackToUnknownProtocol() {
        // GIVEN an URI with a protocol that the loader does not recognise
        URI unknownUri = URI.create("unknown://some/path");
        int ordinal = 123;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        // WHEN the fallback method is invoked
        List<ConfigSource> result = new TestLoader().invokeFallback(unknownUri, ordinal, cl);

        // THEN it should return a non‑null, empty list (no ConfigSource can be created)
        assertNotNull("Result must not be null", result);
        assertTrue("Result list must be empty for an unknown protocol", result.isEmpty());
    }
}

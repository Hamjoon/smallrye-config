package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceFactoryContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code tryHttpResource(URI, int)} method of {@link AbstractLocationConfigSourceLoader}.
 * The test verifies that when a non‑HTTP URI is supplied the method returns an empty list,
 * which is the expected behaviour for unsupported schemes.
 */
public class AbstractLocationConfigSourceLoader_tryHttpResource_10_STest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that simply exposes the protected {@code tryHttpResource} method for testing.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public List<ConfigSource> loadConfigSources(ConfigSourceFactoryContext context) {
            // Not needed for this test – return an empty list.
            return Collections.emptyList();
        }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        public List<ConfigSource> invokeTryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }
    }

    @Test
    public void testTryHttpResource() {
        // Arrange: a URI with a scheme that is not HTTP (e.g., "file").
        URI nonHttpUri = URI.create("file:/does/not/exist.properties");
        int ordinal = 100;

        TestLoader loader = new TestLoader();

        // Act: invoke the method under test.
        List<ConfigSource> result = loader.invokeTryHttpResource(nonHttpUri, ordinal);

        // Assert: the method should return an empty list for non‑HTTP URIs.
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty for a non‑HTTP URI", result.isEmpty());
    }
}

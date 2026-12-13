package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tryClassPath(URI,int,ClassLoader)} method of {@link AbstractLocationConfigSourceLoader}.
 * The test forces an {@link IllegalArgumentException} inside {@code consumeAsPaths} by providing a
 * resource name that does not match the expected file extension, and verifies that the loader falls back
 * to {@code fallbackToUnknownProtocol} and returns the fallback {@link ConfigSource}.
 */
public class AbstractLocationConfigSourceLoader_tryClassPath_7_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}.
     * It does **not** override {@code consumeAsPaths}; instead it relies on the default
     * implementation which throws {@link IllegalArgumentException} when the supplied
     * path does not end with the expected file extension.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final ConfigSource fallbackSource;

        TestLoader(ConfigSource fallbackSource) {
            this.fallbackSource = fallbackSource;
        }

        // Provide a deterministic fallback list
        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri,
                                                               int ordinal,
                                                               ClassLoader classLoader) {
            return Collections.singletonList(fallbackSource);
        }

        // The following abstract methods are not exercised by this test; simple stubs are sufficient.
        @Override
        protected String getFileExtension() {
            return "properties";
        }

        @Override
        protected ConfigSource createConfigSource(String name,
                                                   int ordinal,
                                                   java.nio.file.Path path) {
            // Not used in this test
            return null;
        }
    }

    @Test
    public void testTryClassPath() throws Exception {
        // Arrange: a mock ConfigSource that will be returned from the fallback method
        ConfigSource mockFallback = Mockito.mock(ConfigSource.class);
        TestLoader loader = new TestLoader(mockFallback);

        // Use a URI whose path does NOT end with the expected ".properties" extension.
        // This forces the default {@code consumeAsPaths} implementation to throw
        // IllegalArgumentException, triggering the fallback logic.
        URI uri = new URI("classpath:/dummy.txt");

        // Act: invoke the protected method via the concrete subclass
        List<ConfigSource> result = loader.tryClassPath(uri, 123, null);

        // Assert: the result should contain exactly the fallback ConfigSource
        assertEquals("Exactly one ConfigSource should be returned", 1, result.size());
        assertThat("The returned ConfigSource must be the fallback one", result, contains(mockFallback));
    }
}

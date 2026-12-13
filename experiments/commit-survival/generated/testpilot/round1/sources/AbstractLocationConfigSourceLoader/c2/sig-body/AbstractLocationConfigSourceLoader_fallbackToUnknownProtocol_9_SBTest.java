package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_SBTest {

    /**
     * Concrete test implementation of {@link AbstractLocationConfigSourceLoader} that
     * overrides the abstract/extension points so that the behaviour of
     * {@code fallbackToUnknownProtocol} can be exercised in isolation.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        // Captured values for verification
        URI capturedUri;
        int capturedOrdinal;
        URL capturedUrl;

        @Override
        protected boolean validExtension(String file) {
            // Accept any file name for the test
            return true;
        }

        @Override
        protected ConfigSource addConfigSource(URL url, int ordinal, List<ConfigSource> configSources) {
            // Record the parameters so the test can assert they are correct
            this.capturedUrl = url;
            this.capturedOrdinal = ordinal;
            // Return a simple mock ConfigSource with the supplied ordinal
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            Mockito.when(mock.getOrdinal()).thenReturn(ordinal);
            return mock;
        }

        @Override
        protected List<String> getFileExtensions() {
            // No profile extensions – we only want to test the main‑source path
            return Collections.emptyList();
        }

        @Override
        protected URI addProfileName(URI uri, String profile, String fileExtension) {
            // Not used in this test because getFileExtensions() is empty
            return uri;
        }

        @Override
        protected void addProfileConfigSource(URL url, int ordinal, List<ConfigSource> profileSources) {
            // No‑op – profile handling is out of scope for this test
        }
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock a ClassLoader that returns a single URL resource
        // ------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL dummyUrl = new URL("file:/test.properties");
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(dummyUrl));
        // The loader will call getResources with the exact string representation of the URI
        Mockito.when(mockClassLoader.getResources("myresource")).thenReturn(resources);

        // ------------------------------------------------------------
        // Act – invoke the protected method via a concrete subclass
        // ------------------------------------------------------------
        TestLoader loader = new TestLoader();
        URI uri = new URI("myresource"); // unknown protocol, just a plain string
        int ordinal = 123;
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, ordinal, mockClassLoader);

        // ------------------------------------------------------------
        // Assert – verify the method behaved as expected
        // ------------------------------------------------------------
        // The method should return a list containing exactly one ConfigSource
        assertNotNull("Result list must not be null", result);
        assertEquals("Exactly one ConfigSource should be returned", 1, result.size());

        // The returned ConfigSource is a ConfigurableConfigSource (inner class of the loader)
        ConfigSource returned = result.get(0);
        assertTrue("Returned ConfigSource should be a ConfigurableConfigSource",
                returned.getClass().getSimpleName().contains("ConfigurableConfigSource"));

        // Verify that addConfigSource was called with the correct URL and ordinal
        assertEquals("URL passed to addConfigSource should be the dummy URL", dummyUrl, loader.capturedUrl);
        assertEquals("Ordinal passed to addConfigSource should match the supplied ordinal", ordinal, loader.capturedOrdinal);
        assertEquals("URI captured inside the loader should match the input URI", uri, loader.capturedUri);
    }

    // -------------------------------------------------------------------------
    // Helper – we need to capture the URI argument that the loader receives.
    // The original AbstractLocationConfigSourceLoader does not expose it,
    // so we override the method that uses it to store the value.
    // -------------------------------------------------------------------------
    static abstract class AbstractLocationConfigSourceLoaderWithCapture extends AbstractLocationConfigSourceLoader {
        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(final URI uri, final int ordinal, final ClassLoader classLoader) {
            // Store the URI for later verification and delegate to the original implementation
            ((TestLoader) this).capturedUri = uri;
            return super.fallbackToUnknownProtocol(uri, ordinal, classLoader);
        }
    }
}

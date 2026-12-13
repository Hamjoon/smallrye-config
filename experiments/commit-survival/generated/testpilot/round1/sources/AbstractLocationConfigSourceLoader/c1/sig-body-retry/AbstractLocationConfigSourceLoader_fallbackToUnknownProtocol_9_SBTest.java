package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigurableConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the {@code fallbackToUnknownProtocol} method of {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that provides stubbed behaviour for the abstract methods used by
     * {@code fallbackToUnknownProtocol}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        // remember the URL passed to addConfigSource for verification
        URL addedUrl;
        int addedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // we only accept ".properties" files in this test
            return new String[] { "properties" };
        }

        @Override
        protected boolean validExtension(String file) {
            // simple check based on the file name
            return file != null && file.endsWith(".properties");
        }

        @Override
        protected ConfigSource addConfigSource(URL url, int ordinal, List<ConfigSource> configSources) {
            // record the parameters so the test can assert they were used
            this.addedUrl = url;
            this.addedOrdinal = ordinal;

            // create a very small mock ConfigSource that returns the supplied ordinal
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            Mockito.when(mock.getOrdinal()).thenReturn(ordinal);
            // the loader itself adds the ConfigurableConfigSource wrapper, so we just
            // return the mock here (the wrapper will be the element in the returned list)
            return mock;
        }

        @Override
        protected void addProfileConfigSource(URL url, int ordinal, List<ConfigSource> profileSources) {
            // No profile handling needed for this test
        }

        @Override
        protected URI addProfileName(URI uri, String profile, String fileExtension) {
            // No profile handling needed for this test – return the original URI
            return uri;
        }
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock a ClassLoader that will return a single URL
        // ------------------------------------------------------------
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL mockUrl = Mockito.mock(URL.class);
        // The resource name used by the loader is the URI's toString()
        String resourceName = "config.properties";

        Mockito.when(mockUrl.getFile()).thenReturn(resourceName);
        Mockito.when(mockUrl.toString()).thenReturn(resourceName);

        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(mockUrl));
        Mockito.when(mockClassLoader.getResources(resourceName)).thenReturn(resources);

        // ------------------------------------------------------------
        // Act – invoke the protected method via a concrete subclass
        // ------------------------------------------------------------
        TestLoader loader = new TestLoader();
        URI uri = new URI(resourceName);
        int ordinal = 123; // arbitrary ordinal for the test

        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, ordinal, mockClassLoader);

        // ------------------------------------------------------------
        // Assert – verify the behaviour
        // ------------------------------------------------------------
        // The method should have returned exactly one ConfigSource (the wrapper)
        assertNotNull("Result list must not be null", result);
        assertEquals("Exactly one ConfigSource should be returned", 1, result.size());

        // The element must be the ConfigurableConfigSource wrapper
        assertThat("Returned ConfigSource should be a ConfigurableConfigSource",
                result.get(0), instanceOf(ConfigurableConfigSource.class));

        // The loader's addConfigSource should have been called with the mock URL
        assertSame("addConfigSource should have received the mock URL", mockUrl, loader.addedUrl);
        assertEquals("addConfigSource should have received the supplied ordinal", ordinal, loader.addedOrdinal);
    }
}

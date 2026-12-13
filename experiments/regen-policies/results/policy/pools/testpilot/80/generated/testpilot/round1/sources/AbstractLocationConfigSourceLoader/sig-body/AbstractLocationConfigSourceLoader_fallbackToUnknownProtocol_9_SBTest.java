package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;

public class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_9_SBTest {

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // ----- Arrange -------------------------------------------------------
        URI uri = new URI("myconfig.properties");
        int ordinal = 100;

        // Mock a ClassLoader that returns a single URL resource for the given URI string
        ClassLoader mockCl = Mockito.mock(ClassLoader.class);
        URL resourceUrl = new URL("file:/tmp/myconfig.properties");
        Enumeration<URL> resourcesEnum = Collections.enumeration(Collections.singletonList(resourceUrl));
        Mockito.when(mockCl.getResources(uri.toString())).thenReturn(resourcesEnum);

        // Concrete loader with the minimal behaviour required for the test
        TestLoader loader = new TestLoader();

        // ----- Act -----------------------------------------------------------
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, ordinal, mockCl);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Result list must not be null", result);
        assertThat("Exactly one ConfigSource should be produced", result, Matchers.hasSize(1));

        ConfigSource cs = result.get(0);
        assertNotNull("The ConfigSource in the list must not be null", cs);

        // The implementation wraps the main source in a ConfigurableConfigSource
        // (the concrete class name contains the word “Configurable”)
        assertTrue("Returned ConfigSource should be a ConfigurableConfigSource",
                cs.getClass().getSimpleName().contains("Configurable"));

        // Verify that the class loader was asked for the resource
        Mockito.verify(mockCl).getResources(uri.toString());
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that supplies just enough behaviour for the {@code fallbackToUnknownProtocol}
     * method to run.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected Set<String> getFileExtensions() {
            // Accept only ".properties" files for this test
            return Collections.singleton(".properties");
        }

        @Override
        protected boolean validExtension(String file) {
            return file != null && file.endsWith(".properties");
        }

        @Override
        protected ConfigSource addConfigSource(URL url, int ordinal, List<ConfigSource> configSources) throws IOException {
            // Return a mock ConfigSource whose ordinal matches the supplied one
            ConfigSource mockSource = Mockito.mock(ConfigSource.class);
            Mockito.when(mockSource.getOrdinal()).thenReturn(ordinal);
            return mockSource;
        }

        @Override
        protected void addProfileConfigSource(URL url, int ordinal, List<ConfigSource> profileSources) throws IOException {
            // No profile handling needed for this test
        }

        @Override
        protected URI addProfileName(URI uri, String profile, String fileExtension) {
            // Simplest implementation – just return the original URI
            return uri;
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.*;

public class AbstractLocationConfigSourceLoader_tryProfiles_11_STest {

    /**
     * Concrete loader used only for the test. It records every URI it is asked to load
     * and returns a dummy {@link ConfigSource} for each call.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        final List<URI> loadedUris = new ArrayList<>();

        /**
         * The abstract method defined in {@link AbstractLocationConfigSourceLoader}.
         * It creates a dummy {@link ConfigSource} for the supplied URL.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Record the URI that corresponds to the URL
            loadedUris.add(URI.create(url.toString()));
            return new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String key) {
                    return null;
                }

                @Override
                public String getName() {
                    return "dummy-" + url;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
        }

        /**
         * Helper that delegates to {@link #loadConfigSource(URL, int)} – this mirrors the
         * behaviour of the real loader which ultimately ends up calling the abstract
         * {@code loadConfigSource(URL,int)} method.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(URI uri) {
            try {
                URL url = uri.toURL();
                ConfigSource cs = loadConfigSource(url, 100);
                return Collections.singletonList(cs);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    @Test
    public void testTryProfiles() {
        // Arrange – a loader that records the URIs it tries to load
        TestLoader loader = new TestLoader();

        // Mock the main ConfigSource to return a single profile named "dev"
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mainSource.getValue("profile")).thenReturn("dev");

        // Base location (the one that does NOT contain a profile)
        URI baseUri = URI.create("file:/config/application.properties");

        // Act – invoke the protected method via reflection (it is protected in the class)
        List<ConfigSource> result = loader.tryProfiles(baseUri, mainSource);

        // Assert – the loader should have attempted to load the profile‑specific URI
        URI expectedProfileUri = URI.create("file:/config/application-dev.properties");
        assertTrue("The loader should have tried the profile URI",
                loader.loadedUris.contains(expectedProfileUri));

        // The result list must contain the dummy ConfigSource produced for the profile URI
        assertEquals("Exactly one profile ConfigSource should be returned", 1, result.size());
        ConfigSource returned = result.get(0);
        assertEquals("The returned ConfigSource must be the dummy one for the profile URI",
                "dummy-" + expectedProfileUri, returned.getName());
    }
}

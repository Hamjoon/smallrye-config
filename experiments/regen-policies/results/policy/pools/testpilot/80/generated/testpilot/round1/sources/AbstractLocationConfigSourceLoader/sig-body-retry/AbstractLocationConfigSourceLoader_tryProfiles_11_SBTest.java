package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryProfiles_11_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that records calls to {@code addProfileConfigSource} so that the test can verify
     * the correct URLs and ordinals are produced by {@code tryProfiles}.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /** Captured arguments from {@link #addProfileConfigSource(URL, int, List)}. */
        static class Capture {
            final URL url;
            final int ordinal;

            Capture(URL url, int ordinal) {
                this.url = url;
                this.ordinal = ordinal;
            }
        }

        final List<Capture> captures = new ArrayList<>();

        @Override
        protected List<String> getFileExtensions() {
            // single extension to keep the test simple
            return Collections.singletonList(".properties");
        }

        @Override
        protected void addProfileConfigSource(URL url, int ordinal, List<ConfigSource> profileSources) {
            // Record the call and add a dummy ConfigSource to the supplied list
            captures.add(new Capture(url, ordinal));
            profileSources.add(new ConfigSource() {
                @Override
                public String getName() {
                    return "dummy-" + url;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public Iterable<String> getPropertyNames() {
                    return Collections.emptyList();
                }
            });
        }

        @Override
        protected URI addProfileName(URI uri, String profile, String fileExtension) {
            // Very simple implementation: insert the profile name before the extension
            // e.g. file:/path/config.properties + profile=dev => file:/path/config-dev.properties
            String s = uri.toString();
            int idx = s.lastIndexOf('.');
            if (idx == -1) {
                return URI.create(s + "-" + profile + fileExtension);
            }
            String base = s.substring(0, idx);
            return URI.create(base + "-" + profile + fileExtension);
        }

        @Override
        protected URL toURL(URI uri) {
            try {
                return uri.toURL();
            } catch (Exception e) {
                throw ConfigMessages.msg.unableToConvertToURL(uri, e);
            }
        }
    }

    @Test
    public void testTryProfiles() throws Exception {
        // Arrange
        TestLoader loader = new TestLoader();
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mainSource.getOrdinal()).thenReturn(100);
        URI baseUri = new URI("file:/tmp/application.properties");

        // Act – invoke the method under test
        List<ConfigSource> result = loader.tryProfiles(baseUri, mainSource);

        // Assert – the method must return a single ConfigurableConfigSource wrapper
        assertNotNull(result);
        assertEquals(1, result.size());
        ConfigSource wrapper = result.get(0);
        assertNotNull(wrapper);
        // The wrapper is an instance of the private inner class ConfigurableConfigSource
        // but we only need to reach its factory to trigger profile handling.
        Field factoryField = wrapper.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(wrapper);

        // The factory implements ProfileConfigSourceFactory; invoke getProfileConfigSources
        @SuppressWarnings("unchecked")
        List<ConfigSource> profileSources = ((AbstractLocationConfigSourceLoader.ProfileConfigSourceFactory) factory)
                .getProfileConfigSources(List.of("dev", "test"));

        // Verify that the factory produced the expected number of profile sources
        assertEquals(2, profileSources.size());

        // Verify that addProfileConfigSource was called with the correct URLs and ordinals
        // Expected order: profiles processed in reverse (test, then dev)
        assertEquals(2, loader.captures.size());

        // First call – profile "test"
        TestLoader.Capture first = loader.captures.get(0);
        assertEquals(101, first.ordinal);
        assertTrue(first.url.toString().endsWith("-test.properties"));

        // Second call – profile "dev"
        TestLoader.Capture second = loader.captures.get(1);
        assertEquals(102, second.ordinal);
        assertTrue(second.url.toString().endsWith("-dev.properties"));

        // Verify that the factory's priority matches the main source ordinal
        OptionalInt priority = ((AbstractLocationConfigSourceLoader.ProfileConfigSourceFactory) factory).getPriority();
        assertTrue(priority.isPresent());
        assertEquals(100, priority.getAsInt());
    }
}

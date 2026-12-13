package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ProfileConfigSourceFactory;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.OptionalInt;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoader_tryProfiles_11_SBTest {

    // -----------------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------------
    /** Minimal concrete loader that records the profile config sources that are added. */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /** Keep the URLs that were added – useful for debugging if needed. */
        final List<URL> addedUrls = new ArrayList<>();

        @Override
        protected Set<String> getFileExtensions() {
            // Only one extension is needed for the test.
            return Collections.singleton("properties");
        }

        @Override
        protected URI addProfileName(final URI uri, final String profile, final String fileExtension) {
            // Very simple implementation: insert the profile name before the extension.
            // Example: file:/config/application.properties  + dev  ->  file:/config/application-dev.properties
            String path = uri.getPath();
            int idx = path.lastIndexOf('.');
            String base = (idx == -1) ? path : path.substring(0, idx);
            String newPath = base + "-" + profile + "." + fileExtension;
            try {
                return new URI(uri.getScheme(), uri.getAuthority(), newPath, uri.getQuery(), uri.getFragment());
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        protected void addProfileConfigSource(final URL url, final int ordinal, final List<ConfigSource> list) {
            // Record the URL for possible inspection.
            addedUrls.add(url);
            // Add a simple ConfigSource that reports the supplied ordinal.
            list.add(new SimpleConfigSource(ordinal));
        }

        @Override
        protected URL toURL(final URI uri) {
            try {
                return uri.toURL();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** Very small ConfigSource implementation that only exposes its ordinal. */
    static class SimpleConfigSource implements ConfigSource {
        private final int ordinal;

        SimpleConfigSource(final int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "simple-" + ordinal;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(final String key) {
            return null;
        }

        @Override
        public String getValue(final String key, final String defaultValue) {
            return defaultValue;
        }
    }

    // -----------------------------------------------------------------------
    // The actual test
    // -----------------------------------------------------------------------
    @Test
    public void testTryProfiles() throws Exception {
        // Mock the main ConfigSource – its ordinal is used throughout the algorithm.
        ConfigSource mainSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mainSource.getOrdinal()).thenReturn(100);

        // Base URI that would normally point to the “application” config file.
        URI baseUri = new URI("file:/config/application.properties");

        // Use the concrete TestLoader.
        TestLoader loader = new TestLoader();

        // -------------------------------------------------------------------
        // 1. Invoke the method under test.
        // -------------------------------------------------------------------
        List<ConfigSource> result = loader.tryProfiles(baseUri, mainSource);

        // -------------------------------------------------------------------
        // 2. Verify that a single ConfigurableConfigSource is returned.
        // -------------------------------------------------------------------
        assertThat("Result list size", result, hasSize(1));
        assertTrue("Element should be a ConfigurableConfigSource",
                result.get(0) instanceof ConfigurableConfigSource);
        ConfigurableConfigSource configurable = (ConfigurableConfigSource) result.get(0);

        // -------------------------------------------------------------------
        // 3. Extract the factory that was passed to the ConfigurableConfigSource.
        // -------------------------------------------------------------------
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(configurable);
        assertTrue("Factory should implement ProfileConfigSourceFactory",
                factoryObj instanceof ProfileConfigSourceFactory);
        ProfileConfigSourceFactory factory = (ProfileConfigSourceFactory) factoryObj;

        // -------------------------------------------------------------------
        // 4. Verify that the factory reports the correct priority (main source ordinal).
        // -------------------------------------------------------------------
        OptionalInt priority = factory.getPriority();
        assertEquals("Factory priority must match main source ordinal", OptionalInt.of(100), priority);

        // -------------------------------------------------------------------
        // 5. Ask the factory for profile config sources for a couple of profiles.
        // -------------------------------------------------------------------
        List<String> profiles = Arrays.asList("dev", "test");
        List<ConfigSource> profileSources = factory.getProfileConfigSources(profiles);

        // The factory should have produced two profile sources.
        assertThat("Number of profile sources", profileSources, hasSize(2));

        // Ordinals are calculated as: mainOrdinal + profiles.size() - i
        // For profiles ["dev","test"] (size = 2):
        // i = 1 (test) -> ordinal = 100 + 2 - 1 = 101
        // i = 0 (dev)  -> ordinal = 100 + 2 - 0 = 102
        List<Integer> ordinals = profileSources.stream()
                .map(ConfigSource::getOrdinal)
                .collect(Collectors.toList());

        // The order of addition is reverse (test first, then dev).
        assertThat("Profile source ordinals in insertion order", ordinals, contains(101, 102));
    }
}

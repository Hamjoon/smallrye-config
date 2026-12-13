package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_4_STest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that supplies a dummy {@link ConfigSource} class. The dummy class only exists
     * to satisfy the abstract contract – the test does not rely on any actual
     * resource loading.
     */
    static class DummyLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected Class<? extends ConfigSource> getConfigSourceClass() {
            // No real ConfigSource will be instantiated because the test supplies
            // an empty location array, therefore returning any class is sufficient.
            return DummyConfigSource.class;
        }

        /**
         * The abstract method that {@link AbstractLocationConfigSourceLoader}
         * requires subclasses to implement. It simply creates a new
         * {@link DummyConfigSource} instance.
         */
        @Override
        protected ConfigSource loadConfigSource(final URL url, final int ordinal) {
            return new DummyConfigSource(url, ordinal);
        }

        /**
         * Exposes the protected {@code loadConfigSources} method for testing.
         */
        List<ConfigSource> exposeLoadConfigSources(final String[] locations, final int ordinal) {
            return super.loadConfigSources(locations, ordinal);
        }
    }

    /**
     * A trivial {@link ConfigSource} implementation required by {@link DummyLoader}.
     * It simply returns the supplied ordinal and a constant name/value.
     */
    public static class DummyConfigSource implements ConfigSource {
        private final int ordinal;

        public DummyConfigSource(final URL url, final int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public String getValue(final String propertyName) {
            return null;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            // The test does not need any properties, so return an empty set.
            return Collections.emptySet();
        }
    }

    @Test
    public void testLoadConfigSources() {
        DummyLoader loader = new DummyLoader();

        // Case 1: empty locations array – should yield an empty list
        String[] emptyLocations = new String[0];
        List<ConfigSource> result = loader.exposeLoadConfigSources(emptyLocations, 123);
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when no locations are supplied", result.isEmpty());

        // Case 2: null locations array – the contract of the method is to treat it as empty
        // (the implementation guards against NPE). The test verifies that no exception is thrown
        // and an empty list is returned.
        List<ConfigSource> nullResult = loader.exposeLoadConfigSources(null, 456);
        assertNotNull("Result must never be null even for null locations", nullResult);
        assertTrue("Result should be empty when null locations are supplied", nullResult.isEmpty());
    }
}

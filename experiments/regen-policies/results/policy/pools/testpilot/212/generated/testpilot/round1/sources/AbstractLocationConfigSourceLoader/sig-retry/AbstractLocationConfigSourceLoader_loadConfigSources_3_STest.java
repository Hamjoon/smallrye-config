package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_loadConfigSources_3_STest {

    /**
     * A minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that supplies a dummy file‑extension and a stub {@code loadConfigSource}
     * implementation.  The loader’s {@code loadConfigSources} implementation will try
     * to locate resources with the given location; because the test supplies a
     * location that does not exist, the method should return an empty list without
     * throwing any exception.
     */
    static class DummyLocationConfigSourceLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String getFileExtension() {
            // The concrete loader expects a file extension; the value is irrelevant for the test
            return "properties";
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // This method will never be called in the current test because the location does not exist.
            // Returning null satisfies the abstract contract.
            return null;
        }
    }

    @Test
    public void testLoadConfigSources() {
        // Arrange: create the loader and a location that is guaranteed not to exist
        DummyLocationConfigSourceLoader loader = new DummyLocationConfigSourceLoader();
        String nonExistentLocation = "META-INF/does-not-exist-" + System.nanoTime() + ".properties";
        int ordinal = 200;
        ClassLoader classLoader = getClass().getClassLoader();

        // Act: invoke the protected method via the concrete subclass
        List<ConfigSource> configSources = loader.loadConfigSources(nonExistentLocation, ordinal, classLoader);

        // Assert: the result must be a non‑null, empty list
        assertNotNull("The returned list must not be null", configSources);
        assertTrue("The list should be empty when the location cannot be found", configSources.isEmpty());
    }
}

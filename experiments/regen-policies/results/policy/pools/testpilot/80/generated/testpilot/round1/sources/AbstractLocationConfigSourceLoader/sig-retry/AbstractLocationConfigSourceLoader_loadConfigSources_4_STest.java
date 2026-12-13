package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests the protected {@code loadConfigSources(String[],int)} method of
 * {@link AbstractLocationConfigSourceLoader}.
 *
 * The test creates a concrete subclass that overrides {@code getLocation(String)}
 * and {@code loadConfigSource(URL,int)} so we can control the returned
 * {@link ConfigSource} objects without touching the real file‑system or
 * class‑path resources.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_STest {

    /** Simple concrete loader that supplies a mock {@link ConfigSource}. */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String expectedLocation;
        private final ConfigSource mockSource;

        TestLoader(String expectedLocation, ConfigSource mockSource) {
            this.expectedLocation = expectedLocation;
            this.mockSource = mockSource;
        }

        /**
         * Returns a dummy {@link URL} for the expected location and {@code null}
         * for any other location, mimicking a “resource found / not found”
         * situation.
         */
        @Override
        protected URL getLocation(String location) {
            if (expectedLocation.equals(location)) {
                try {
                    // a simple file‑URL; the exact protocol does not matter for the test
                    return new URL("file:" + location);
                } catch (MalformedURLException e) {
                    throw new IllegalStateException(e);
                }
            }
            return null; // simulate “resource not found”
        }

        /**
         * Returns the supplied mock {@link ConfigSource}, configuring it to
         * report the ordinal and name that the loader would normally set.
         */
        @Override
        protected ConfigSource loadConfigSource(URL location, int ordinal) {
            // make the mock behave like a real ConfigSource
            Mockito.when(mockSource.getOrdinal()).thenReturn(ordinal);
            // use the path part of the URL so the name matches the original string
            Mockito.when(mockSource.getName()).thenReturn(location.getPath());
            return mockSource;
        }
    }

    @Test
    public void testLoadConfigSources() {
        // Arrange
        String validLocation = "valid-location";
        String invalidLocation = "invalid-location";
        int ordinal = 123;

        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        TestLoader loader = new TestLoader(validLocation, mockSource);

        // Act
        List<ConfigSource> result = loader.loadConfigSources(
                new String[] { validLocation, invalidLocation }, ordinal);

        // Assert
        assertNotNull("Result list must not be null", result);
        assertEquals("Only the valid location should produce a ConfigSource", 1, result.size());

        ConfigSource returned = result.get(0);
        assertSame("The returned ConfigSource should be the mock we supplied", mockSource, returned);
        assertEquals("Ordinal should be the one supplied to loadConfigSources", ordinal, returned.getOrdinal());
        assertEquals("Name should match the location string", validLocation, returned.getName());
    }
}

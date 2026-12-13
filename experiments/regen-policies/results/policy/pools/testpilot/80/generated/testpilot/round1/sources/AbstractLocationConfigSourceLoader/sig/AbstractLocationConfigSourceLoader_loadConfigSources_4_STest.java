package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests the protected {@code loadConfigSources(String[],int)} method of
 * {@link AbstractLocationConfigSourceLoader}.
 *
 * The test creates a concrete subclass that overrides {@code loadConfigSource}
 * so we can control the returned {@link ConfigSource} objects without touching
 * the real file‑system or class‑path resources.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_STest {

    /** Simple concrete loader that delegates to a mock {@link ConfigSource}. */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String expectedLocation;
        private final ConfigSource mockSource;
        private final int expectedOrdinal;

        TestLoader(String expectedLocation, ConfigSource mockSource, int expectedOrdinal) {
            this.expectedLocation = expectedLocation;
            this.mockSource = mockSource;
            this.expectedOrdinal = expectedOrdinal;
        }

        @Override
        protected ConfigSource loadConfigSource(String location, int ordinal) {
            // Return the mock only for the location we consider “valid”.
            if (expectedLocation.equals(location)) {
                // Ensure the mock reports the ordinal we passed in.
                Mockito.when(mockSource.getOrdinal()).thenReturn(ordinal);
                Mockito.when(mockSource.getName()).thenReturn(location);
                return mockSource;
            }
            // Simulate “resource not found” by returning null.
            return null;
        }
    }

    @Test
    public void testLoadConfigSources() {
        // Arrange
        String validLocation = "valid-location";
        String invalidLocation = "invalid-location";
        int ordinal = 123;

        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        TestLoader loader = new TestLoader(validLocation, mockSource, ordinal);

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

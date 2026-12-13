package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryHttpResource_Test {

    @Mock
    ConfigSource // Mocked ConfigSource returned by the loader.
    mockConfigSource;

    private TestLoader loader;

    /**
     * Concrete test implementation of the abstract loader.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final ConfigSource mockSource;

        private final String[] extensions;

        // can be null
        private final Exception loadException;

        // records the ordinal passed to loadConfigSource
        private int capturedOrdinal;

        TestLoader(ConfigSource mockSource, String[] extensions, Exception loadException) {
            this.mockSource = mockSource;
            this.extensions = extensions;
            this.loadException = loadException;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Record the ordinal for verification.
            this.capturedOrdinal = ordinal;
            if (loadException != null) {
                // Throw the configured exception (may be checked or unchecked).
                if (loadException instanceof IOException) {
                    throw (IOException) loadException;
                }
                if (loadException instanceof RuntimeException) {
                    throw (RuntimeException) loadException;
                }
                // Wrap any other checked exception in an IOException.
                throw new IOException(loadException);
            }
            return mockSource;
        }

        /**
         * Exposes the protected {@code tryHttpResource} method for the test.
         */
        List<ConfigSource> invokeTryHttpResource(URI uri, int ordinal) {
            return tryHttpResource(uri, ordinal);
        }

        /**
         * Helper to retrieve the ordinal captured by {@link #loadConfigSource(URL, int)}.
         */
        int getCapturedOrdinal() {
            return capturedOrdinal;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock returns a deterministic ordinal – the value itself is not important for the test.
        when(mockConfigSource.getOrdinal()).thenReturn(100);
        loader = defaultLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(mockConfigSource);
        reset(mockConfigSource);
    }

    /**
     * Builds a {@link TestLoader} with the default ".properties" extension and no exception.
     */
    private TestLoader defaultLoader() {
        when(mockConfigSource.getOrdinal()).thenReturn(100);
        return new TestLoader(mockConfigSource, new String[] { "properties" }, null);
    }

    /**
     * Builds a loader that returns the supplied extensions (may be empty).
     */
    private TestLoader loaderWithExtensions(String[] extensions) {
        when(mockConfigSource.getOrdinal()).thenReturn(100);
        return new TestLoader(mockConfigSource, extensions, null);
    }

    /**
     * Builds a loader that throws the given exception from {@code loadConfigSource}.
     */
    private TestLoader loaderThrowing(RuntimeException exception) {
        // Ordinal of the mock source is irrelevant when an exception is thrown.
        when(mockConfigSource.getOrdinal()).thenReturn(100);
        return new TestLoader(mockConfigSource, new String[] { "properties" }, exception);
    }

    @Test
    void tryHttpResource_withValidExtension_returnsMainAndProfileSources() {
        // GIVEN a URI whose path ends with a supported ".properties" extension
        URI uri = URI.create("http://example.com/config.properties");
        int ordinal = 200;
        // WHEN the loader attempts to load the HTTP resource
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        // THEN two ConfigSources are returned:
        //   - the first is the mock main source,
        //   - the second is the profile source (implementation‑specific, but non‑null).
        assertNotNull(result, "Result list must not be null");
        assertEquals(2, result.size(), "Exactly two ConfigSources should be returned for a valid extension");
        ConfigSource main = result.get(0);
        ConfigSource profile = result.get(1);
        assertSame(mockConfigSource, main, "The first ConfigSource should be the mocked main source");
        assertNotNull(profile, "The profile ConfigSource should not be null");
        // The profile source ordinal is derived from the main source; we simply verify it is a ConfigSource.
        assertTrue(profile instanceof ConfigSource, "Profile source must implement ConfigSource");
    }

    @Test
    void tryHttpResource_withInvalidExtension_returnsEmptyList() {
        // GIVEN a URI whose path does NOT end with a supported extension
        URI uri = URI.create("http://example.com/config.yaml");
        int ordinal = 200;
        // WHEN the loader attempts to load the HTTP resource
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        // THEN no ConfigSources are returned.
        assertNotNull(result, "Result list must not be null");
        assertTrue(result.isEmpty(), "Result list should be empty for an unsupported extension");
    }

    @Test
    void ordinalPropagation_isPreservedForMainAndProfileSources() {
        when(mockConfigSource.getOrdinal()).thenReturn(300);
        loader = defaultLoader();
        URI uri = URI.create("http://example.com/app.properties");
        int ordinal = 300;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertEquals(2, result.size());
        ConfigSource main = result.get(0);
        ConfigSource profile = result.get(1);
        assertEquals(ordinal, main.getOrdinal(), "Main source ordinal must be propagated");
        assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must be propagated");
        assertEquals(ordinal, loader.getCapturedOrdinal(), "Ordinal passed to loadConfigSource must be the supplied value");
    }

    @Test
    void tryHttpResource_withValidExtensionAndQuery_returnsMainAndProfileSources() {
        loader = defaultLoader();
        URI uri = URI.create("http://example.com/config.properties?env=dev");
        int ordinal = 120;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertEquals(2, result.size());
        ConfigSource profile = result.get(1);
        assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal should match supplied ordinal even with query string");
    }

    @Test
    void tryHttpResource_caseInsensitiveExtension_isAccepted() {
        // Loader supports "yaml" (lower‑case) but URI uses upper‑case ".YAML"
        when(mockConfigSource.getOrdinal()).thenReturn(250);
        loader = new TestLoader(mockConfigSource, new String[] { "yaml" }, null);
        URI uri = URI.create("http://example.com/CONFIG.YAML");
        int ordinal = 250;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertEquals(2, result.size());
        ConfigSource profile = result.get(1);
        assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must match supplied ordinal for case‑insensitive match");
    }

    @Test
    void tryHttpResource_withEmptyPath_returnsEmptyList() {
        loader = defaultLoader();
        // no path component
        URI uri = URI.create("http://example.com");
        int ordinal = 180;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Empty path should yield no ConfigSources");
    }

    @Test
    void tryHttpResource_extremeOrdinalValues_minValue() {
        when(mockConfigSource.getOrdinal()).thenReturn(Integer.MIN_VALUE);
        loader = defaultLoader();
        URI uri = URI.create("http://example.com/app.properties");
        int ordinal = Integer.MIN_VALUE;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertEquals(2, result.size());
        ConfigSource profile = result.get(1);
        assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must preserve Integer.MIN_VALUE");
    }

    @Test
    void tryHttpResource_extremeOrdinalValues_maxValue() {
        when(mockConfigSource.getOrdinal()).thenReturn(Integer.MAX_VALUE);
        loader = defaultLoader();
        URI uri = URI.create("http://example.com/app.yaml");
        int ordinal = Integer.MAX_VALUE;
        // The loader supports both "properties" and "yaml" for this test.
        loader = new TestLoader(mockConfigSource, new String[] { "yaml", "properties" }, null);
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertEquals(2, result.size());
        ConfigSource profile = result.get(1);
        assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must preserve Integer.MAX_VALUE");
    }

    @Test
    void tryHttpResource_nullUri_throwsNullPointerException() {
        loader = defaultLoader();
        assertThrows(NullPointerException.class, () -> loader.invokeTryHttpResource(null, 100), "Passing null URI should result in NPE");
    }

    @Test
    void tryHttpResource_noSupportedExtensionsConfigured_returnsEmptyList() {
        // Loader reports no extensions at all.
        loader = loaderWithExtensions(new String[0]);
        URI uri = URI.create("http://example.com/config.properties");
        int ordinal = 130;
        List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
        assertTrue(result.isEmpty(), "When getFileExtensions() returns an empty array, no resources should be loaded");
    }

    @Test
    void tryHttpResource_uriPathNull_throwsNullPointerException() throws Exception {
        loader = defaultLoader();
        // Build a URI with a null path component.
        URI uri = new URI("http", "example.com", null, null);
        assertNull(uri.getPath(), "Path component of the constructed URI must be null for the test");
        assertThrows(NullPointerException.class, () -> loader.invokeTryHttpResource(uri, 100), "A null path should cause NPE inside tryHttpResource");
    }

//     @Test
//     void tryHttpResource_loadConfigSourceThrowsIOException_propagatesException() {
//         loader = loaderThrowing(new IOException("simulated IO failure"));
//         URI uri = URI.create("http://example.com/config.properties");
//         int ordinal = 150;
//         IOException ex = assertThrows(IOException.class, () -> loader.invokeTryHttpResource(uri, ordinal), "IOException from loadConfigSource should propagate");
//         assertEquals("simulated IO failure", ex.getMessage());
//     }

//     @Test
//     void tryHttpResource_loadConfigSourceThrowsMalformedURLException_propagatesException() {
//         loader = loaderThrowing(new MalformedURLException("bad URL"));
//         URI uri = URI.create("http://example.com/invalid%zzconfig.properties");
//         int ordinal = 200;
//         MalformedURLException ex = assertThrows(MalformedURLException.class, () -> loader.invokeTryHttpResource(uri, ordinal), "MalformedURLException should propagate");
//         assertEquals("bad URL", ex.getMessage());
//     }

    @Test
    void tryHttpResource_loadConfigSourceThrowsIllegalArgumentException_propagatesException() {
        loader = loaderThrowing(new IllegalArgumentException("unsupported scheme"));
        URI uri = URI.create("ftp://example.com/config.properties");
        int ordinal = 250;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> loader.invokeTryHttpResource(uri, ordinal), "IllegalArgumentException should propagate");
        assertEquals("unsupported scheme", ex.getMessage());
    }
}
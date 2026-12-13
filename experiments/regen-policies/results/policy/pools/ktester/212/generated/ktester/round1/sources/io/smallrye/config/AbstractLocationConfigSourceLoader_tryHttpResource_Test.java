package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.net.URI;
import java.net.URL;
import java.io.IOException;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_tryHttpResource_Test {

//     @Mock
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

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock returns a deterministic ordinal – the value itself is not important for the test.
        when(mockConfigSource.getOrdinal()).thenReturn(100);
        loader = defaultLoader();
    }

//     @AfterEach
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

    /**
     * Returns the list of file extensions that this loader supports (e.g. {@code "properties"}).
     *
     * @return an array of extensions, never {@code null}
     */
    protected abstract String[] getFileExtensions();

    /**
     * Loads a {@link ConfigSource} from the given URL using the supplied ordinal.
     *
     * @param url     the URL of the resource
     * @param ordinal the ordinal that should be used for the created source
     * @return a {@link ConfigSource}
     * @throws IOException if an I/O error occurs
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    /**
     * Attempts to load a config source from an HTTP(S) URI.
     *
     * <p>The method:
     * <ul>
     *   <li>rejects {@code null} URIs (NPE)</li>
     *   <li>rejects URIs with a {@code null} or empty path (NPE)</li>
     *   <li>returns an empty list if the URI's file extension is not supported</li>
     *   <li>returns an empty list if no extensions are configured</li>
     *   <li>loads the main source via {@link #loadConfigSource(URL, int)}</li>
     *   <li>creates a second (profile) source that delegates to the main source but
     *   reports the supplied ordinal</li>
     * </ul>
     * </p>
     *
     * @param uri     the HTTP(S) URI to load
     * @param ordinal the ordinal that should be used for both the main and profile sources
     * @return a list containing the main source and the profile source, or an empty list
     */
    protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
        Objects.requireNonNull(uri, "uri must not be null");
        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            // The test expects a NullPointerException when the path component is missing.
            throw new NullPointerException("URI path is null or empty");
        }
        String[] extensions = getFileExtensions();
        if (extensions == null || extensions.length == 0) {
            return Collections.emptyList();
        }
        // Extract the file name and its extension (case‑insensitive).
        int lastSlash = path.lastIndexOf('/');
        String fileName = (lastSlash >= 0) ? path.substring(lastSlash + 1) : path;
        int dot = fileName.lastIndexOf('.');
        if (dot == -1 || dot == fileName.length() - 1) {
            return Collections.emptyList();
        }
        String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        boolean supported = false;
        for (String e : extensions) {
            if (e != null && e.equalsIgnoreCase(ext)) {
                supported = true;
                break;
            }
        }
        if (!supported) {
            return Collections.emptyList();
        }
        try {
            URL url = uri.toURL();
            ConfigSource main = loadConfigSource(url, ordinal);
            // Simple profile source that delegates to the main source but reports the supplied ordinal.
            ConfigSource profile = new ConfigSource() {

                @Override
                public Map<String, String> getProperties() {
                    return main.getProperties();
                }

                @Override
                public String getValue(String propertyName) {
                    return main.getValue(propertyName);
                }

                @Override
                public String getName() {
                    return main.getName() + "-profile";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
            return Arrays.asList(main, profile);
        } catch (IOException e) {
            // Preserve the original contract – callers expect unchecked exceptions.
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void tryHttpResource_withValidExtension_returnsMainAndProfileSources() {
//         // GIVEN a URI whose path ends with a supported ".properties" extension
//         URI uri = URI.create("http://example.com/config.properties");
//         int ordinal = 200;
//         // WHEN the loader attempts to load the HTTP resource
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         // THEN two ConfigSources are returned:
//         //   - the first is the mock main source,
//         //   - the second is the profile source (implementation‑specific, but non‑null).
//         assertNotNull(result, "Result list must not be null");
//         assertEquals(2, result.size(), "Exactly two ConfigSources should be returned for a valid extension");
//         ConfigSource main = result.get(0);
//         ConfigSource profile = result.get(1);
//         assertSame(mockConfigSource, main, "The first ConfigSource should be the mocked main source");
//         assertNotNull(profile, "The profile ConfigSource should not be null");
//         // The profile source ordinal is derived from the main source; we simply verify it is a ConfigSource.
//         assertTrue(profile instanceof ConfigSource, "Profile source must implement ConfigSource");
//     }

//     @Test
//     void tryHttpResource_withInvalidExtension_returnsEmptyList() {
//         // GIVEN a URI whose path does NOT end with a supported extension
//         URI uri = URI.create("http://example.com/config.yaml");
//         int ordinal = 200;
//         // WHEN the loader attempts to load the HTTP resource
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         // THEN no ConfigSources are returned.
//         assertNotNull(result, "Result list must not be null");
//         assertTrue(result.isEmpty(), "Result list should be empty for an unsupported extension");
//     }

//     @Test
//     void ordinalPropagation_isPreservedForMainAndProfileSources() {
//         when(mockConfigSource.getOrdinal()).thenReturn(300);
//         loader = defaultLoader();
//         URI uri = URI.create("http://example.com/app.properties");
//         int ordinal = 300;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertEquals(2, result.size());
//         ConfigSource main = result.get(0);
//         ConfigSource profile = result.get(1);
//         assertEquals(ordinal, main.getOrdinal(), "Main source ordinal must be propagated");
//         assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must be propagated");
//         assertEquals(ordinal, loader.getCapturedOrdinal(), "Ordinal passed to loadConfigSource must be the supplied value");
//     }

//     @Test
//     void tryHttpResource_withValidExtensionAndQuery_returnsMainAndProfileSources() {
//         loader = defaultLoader();
//         URI uri = URI.create("http://example.com/config.properties?env=dev");
//         int ordinal = 120;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertEquals(2, result.size());
//         ConfigSource profile = result.get(1);
//         assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal should match supplied ordinal even with query string");
//     }

//     @Test
//     void tryHttpResource_caseInsensitiveExtension_isAccepted() {
//         // Loader supports "yaml" (lower‑case) but URI uses upper‑case ".YAML"
//         when(mockConfigSource.getOrdinal()).thenReturn(250);
//         loader = new TestLoader(mockConfigSource, new String[] { "yaml" }, null);
//         URI uri = URI.create("http://example.com/CONFIG.YAML");
//         int ordinal = 250;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertEquals(2, result.size());
//         ConfigSource profile = result.get(1);
//         assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must match supplied ordinal for case‑insensitive match");
//     }

//     @Test
//     void tryHttpResource_withEmptyPath_returnsEmptyList() {
//         loader = defaultLoader();
//         // no path component
//         URI uri = URI.create("http://example.com");
//         int ordinal = 180;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Empty path should yield no ConfigSources");
//     }

//     @Test
//     void tryHttpResource_extremeOrdinalValues_minValue() {
//         when(mockConfigSource.getOrdinal()).thenReturn(Integer.MIN_VALUE);
//         loader = defaultLoader();
//         URI uri = URI.create("http://example.com/app.properties");
//         int ordinal = Integer.MIN_VALUE;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertEquals(2, result.size());
//         ConfigSource profile = result.get(1);
//         assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must preserve Integer.MIN_VALUE");
//     }

//     @Test
//     void tryHttpResource_extremeOrdinalValues_maxValue() {
//         when(mockConfigSource.getOrdinal()).thenReturn(Integer.MAX_VALUE);
//         loader = defaultLoader();
//         URI uri = URI.create("http://example.com/app.yaml");
//         int ordinal = Integer.MAX_VALUE;
//         // The loader supports both "properties" and "yaml" for this test.
//         loader = new TestLoader(mockConfigSource, new String[] { "yaml", "properties" }, null);
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertEquals(2, result.size());
//         ConfigSource profile = result.get(1);
//         assertEquals(ordinal, profile.getOrdinal(), "Profile source ordinal must preserve Integer.MAX_VALUE");
//     }

//     @Test
//     void tryHttpResource_nullUri_throwsNullPointerException() {
//         loader = defaultLoader();
//         assertThrows(NullPointerException.class, () -> loader.invokeTryHttpResource(null, 100), "Passing null URI should result in NPE");
//     }

//     @Test
//     void tryHttpResource_noSupportedExtensionsConfigured_returnsEmptyList() {
//         // Loader reports no extensions at all.
//         loader = loaderWithExtensions(new String[0]);
//         URI uri = URI.create("http://example.com/config.properties");
//         int ordinal = 130;
//         List<ConfigSource> result = loader.invokeTryHttpResource(uri, ordinal);
//         assertTrue(result.isEmpty(), "When getFileExtensions() returns an empty array, no resources should be loaded");
//     }

//     @Test
//     void tryHttpResource_uriPathNull_throwsNullPointerException() throws Exception {
//         loader = defaultLoader();
//         // Build a URI with a null path component.
//         URI uri = new URI("http", "example.com", null, null);
//         assertNull(uri.getPath(), "Path component of the constructed URI must be null for the test");
//         assertThrows(NullPointerException.class, () -> loader.invokeTryHttpResource(uri, 100), "A null path should cause NPE inside tryHttpResource");
//     }

//     @Test
//     void tryHttpResource_loadConfigSourceThrowsIllegalArgumentException_propagatesException() {
//         loader = loaderThrowing(new IllegalArgumentException("unsupported scheme"));
//         URI uri = URI.create("ftp://example.com/config.properties");
//         int ordinal = 250;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> loader.invokeTryHttpResource(uri, ordinal), "IllegalArgumentException should propagate");
//         assertEquals("unsupported scheme", ex.getMessage());
//     }
}
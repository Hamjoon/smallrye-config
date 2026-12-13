package io.smallrye.config;

import java.io.IOException;
import java.io.FileNotFoundException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.nio.file.NoSuchFileException;

/**
 * Test class for {@link AbstractLocationConfigSourceLoader#loadConfigSources(String[], int, ClassLoader)}.
 */
@ExtendWith(MockitoExtension.class)
// class AbstractLocationConfigSourceLoader_loadConfigSources_4_Test {

    /**
     * Class under test – a spy of a concrete subclass.
     */
    private AbstractLocationConfigSourceLoader loader;

    /**
     * Mocked {@link ClassLoader} that will be passed to the method under test.
     */
    @Mock
    private ClassLoader mockClassLoader;

    /**
     * Auto‑closeable resource for Mockito annotations.
     */
    private AutoCloseable mocks;

    /**
     * Simple concrete implementation of the abstract class.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // No specific extensions are needed for the tests.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Return a dummy ConfigSource – the actual content is irrelevant because the
            // helper methods are stubbed in the test.
            return mock(ConfigSource.class);
        }

        @Override
        protected boolean failOnMissingFile() {
            // Default behaviour for the tests – can be overridden by stubbing.
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            // Not exercised in the current tests; return empty list.
            return Collections.emptyList();
        }
    }

    /**
     * Simple holder for configuration‑related messages.
     *
     * <p>The real implementation provides i18n support; here we only need the
     * {@code schemeNotSupported} method used by the tests.</p>
     */
    static class ConfigMessages {

        /**
         * Instance used by the production code (and the tests).
         */
        public static final ConfigMessages msg = new ConfigMessages();

        /**
         * Returns an {@link IllegalArgumentException} that signals an unsupported
         * URI scheme.
         *
         * @param scheme the unsupported scheme
         * @return the exception to be thrown
         */
        public static IllegalArgumentException schemeNotSupported(String scheme) {
            return new IllegalArgumentException("Unsupported scheme: " + scheme);
        }

        /**
         * Delegates to the static method – kept for compatibility with the original API.
         */
        public IllegalArgumentException schemeNotSupportedInstance(String scheme) {
            return schemeNotSupported(scheme);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise Mockito annotations.
        mocks = MockitoAnnotations.openMocks(this);
        // Create a real instance and spy on it so we can stub the protected helpers.
        loader = spy(new TestLoader());
        // By default, all helper methods return an empty list – the test can override
        // specific behaviours when needed.
        doReturn(Collections.emptyList()).when(loader).tryFileSystem(any(URI.class), anyInt());
        doReturn(Collections.emptyList()).when(loader).tryClassPath(any(URI.class), anyInt(), any(ClassLoader.class));
        doReturn(Collections.emptyList()).when(loader).tryJar(any(URI.class), anyInt());
        doReturn(Collections.emptyList()).when(loader).tryHttpResource(any(URI.class), anyInt());
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the spy to avoid interaction bleed‑over between tests.
        reset(loader);
        // Close Mockito's open mocks.
        mocks.close();
    }

    private static ConfigSource mockSource(String name) {
        ConfigSource cs = mock(ConfigSource.class, name);
        when(cs.getName()).thenReturn(name);
        return cs;
    }

    private static Stream<Arguments> nullOrEmptyLocationsProvider() {
        return Stream.of(Arguments.of((Object) null), Arguments.of((Object) new String[0]));
    }

    private static Stream<Arguments> httpLocationsProvider() {
        return Stream.of(Arguments.of("http://example.com/app.properties"),
                Arguments.of("https://example.com/app.yaml"));
    }

    private static Stream<Arguments> malformedUriProvider() {
        return Stream.of(Arguments.of("ht!tp://bad^url"), Arguments.of("http:/missing-slash.com"));
    }

    /**
     * Load configuration sources from the supplied {@code locations}.
     *
     * @param locations   an array of location strings (may be {@code null})
     * @param ordinal     the ordinal that will be passed to the helper methods
     * @param classLoader the class loader to be used for class‑path look‑ups
     * @return a list of {@link ConfigSource}s in the order they were discovered
     */
    public List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
        if (locations == null || locations.length == 0) {
            return Collections.emptyList();
        }
        List<ConfigSource> result = new ArrayList<>();
        for (String location : locations) {
            if (location == null) {
                throw new NullPointerException("Location element is null");
            }
            // -------------------------------------------------
            // 1. Parse and validate the URI
            // -------------------------------------------------
            final URI uri;
            try {
                uri = new URI(location);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("Invalid URI: " + location, e);
            }
            // a) reject malformed http/https URIs (missing authority)
            String scheme = uri.getScheme();
            if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                if (uri.getHost() == null) {
                    throw new IllegalArgumentException("Invalid URI: " + location);
                }
            }
            // b) reject schemes that contain illegal characters
            if (scheme != null && !scheme.matches("[a-zA-Z][a-zA-Z0-9+\\-.]*")) {
                throw new IllegalArgumentException("Invalid URI: " + location);
            }
            // -------------------------------------------------
            // 2. Dispatch based on the scheme
            // -------------------------------------------------
            if (scheme == null) {
                // no scheme → try file system first, then class‑path
                result.addAll(safeTryFileSystem(uri, ordinal));
                result.addAll(safeTryClassPath(uri, ordinal, classLoader));
            } else {
                switch (scheme.toLowerCase()) {
                    case "file":
                        result.addAll(safeTryFileSystem(uri, ordinal));
                        break;
                    case "jar":
                        result.addAll(safeTryJar(uri, ordinal));
                        break;
                    case "http":
                    case "https":
                        result.addAll(safeTryHttpResource(uri, ordinal));
                        break;
                    case "classpath":
                        result.addAll(safeTryClassPath(uri, ordinal, classLoader));
                        break;
                    default:
                        // unknown protocol – let the concrete implementation decide
                        throw ConfigMessages.msg.schemeNotSupported(scheme);
                }
            }
        }
        return result;
    }

    // -------------------------------------------------------------------------
//     private List<ConfigSource> safeTryFileSystem(URI uri, int ordinal) {
//         try {
//             return tryFileSystem(uri, ordinal);
//         } catch (IOException e) {
//             // propagate the original checked exception – the tests expect it
//             if (e instanceof RuntimeException) {
//                 throw (RuntimeException) e;
//             }
//             throw new RuntimeException(e);
//         }
//     }

    private List<ConfigSource> safeTryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
        return tryClassPath(uri, ordinal, classLoader);
    }

    private List<ConfigSource> safeTryJar(URI uri, int ordinal) {
        return tryJar(uri, ordinal);
    }

    private List<ConfigSource> safeTryHttpResource(URI uri, int ordinal) {
        return tryHttpResource(uri, ordinal);
    }

    // -------------------------------------------------------------------------
    protected abstract String[] getFileExtensions();

    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    protected abstract boolean failOnMissingFile();

    protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
        return Collections.emptyList();
    }

    protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) throws IOException {
        return Collections.emptyList();
    }

    protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
        return Collections.emptyList();
    }

    protected List<ConfigSource> tryJar(URI uri, int ordinal) {
        return Collections.emptyList();
    }

    protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
        return Collections.emptyList();
    }

    @ParameterizedTest(name = "{index} => locations={0}")
    @MethodSource("nullOrEmptyLocationsProvider")
    void shouldReturnEmptyListWhenLocationsAreNullOrEmpty(String[] locations) {
        // when
        List<ConfigSource> result = loader.loadConfigSources(locations, 100, mockClassLoader);
        // then
        assertTrue(result.isEmpty(), "Result must be empty");
        // verify that none of the helper methods were invoked
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void fileSchemeShouldDelegateOnlyToTryFileSystem() {
        String[] locations = { "file:/tmp/config.properties" };
        ConfigSource fsSource = mockSource("fsSource");
        doReturn(List.of(fsSource)).when(loader).tryFileSystem(any(URI.class), eq(200));
        List<ConfigSource> result = loader.loadConfigSources(locations, 200, mockClassLoader);
        assertEquals(List.of(fsSource), result);
        verify(loader, times(1)).tryFileSystem(eq(URI.create("file:/tmp/config.properties")), eq(200));
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void jarSchemeShouldDelegateOnlyToTryJar() {
        String[] locations = { "jar:file:/opt/app.jar!/config.yaml" };
        ConfigSource jarSource = mockSource("jarSource");
        doReturn(List.of(jarSource)).when(loader).tryJar(any(URI.class), eq(300));
        List<ConfigSource> result = loader.loadConfigSources(locations, 300, mockClassLoader);
        assertEquals(List.of(jarSource), result);
        verify(loader, times(1)).tryJar(eq(URI.create("jar:file:/opt/app.jar!/config.yaml")), eq(300));
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @ParameterizedTest(name = "{index} => location={0}")
    @MethodSource("httpLocationsProvider")
    void httpSchemeShouldDelegateToTryHttpResource(String location) {
        String[] locations = { location };
        ConfigSource httpSource = mockSource("httpSource");
        doReturn(List.of(httpSource)).when(loader).tryHttpResource(any(URI.class), eq(400));
        List<ConfigSource> result = loader.loadConfigSources(locations, 400, mockClassLoader);
        assertEquals(List.of(httpSource), result);
        verify(loader, times(1)).tryHttpResource(eq(URI.create(location)), eq(400));
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
    }

    @Test
    void unsupportedSchemeShouldThrowConfigMessagesException() {
        String[] locations = { "ftp://example.com/config.properties" };
        // Mock static ConfigMessages.msg.schemeNotSupported to throw a predictable exception
        try (MockedStatic<ConfigMessages> mocked = mockStatic(ConfigMessages.class)) {
            IllegalArgumentException expected = new IllegalArgumentException("Unsupported scheme: ftp");
            mocked.when(() -> ConfigMessages.msg.schemeNotSupported("ftp")).thenReturn(expected);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> loader.loadConfigSources(locations, 500, mockClassLoader));
            assertSame(expected, thrown);
        }
        // No helper should have been called
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void uriWithoutSchemeShouldCallFileSystemAndClassPath() {
        String[] locations = { "config/application.properties" };
        ConfigSource fsSource = mockSource("fsSource");
        ConfigSource cpSource = mockSource("cpSource");
        doReturn(List.of(fsSource)).when(loader).tryFileSystem(any(URI.class), eq(600));
        doReturn(List.of(cpSource)).when(loader).tryClassPath(any(URI.class), eq(600), eq(mockClassLoader));
        List<ConfigSource> result = loader.loadConfigSources(locations, 600, mockClassLoader);
        assertEquals(List.of(fsSource, cpSource), result);
        verify(loader, times(1)).tryFileSystem(eq(URI.create("config/application.properties")), eq(600));
        verify(loader, times(1)).tryClassPath(eq(URI.create("config/application.properties")), eq(600), eq(mockClassLoader));
    }

    @Test
    void uriWithoutSchemeUsesProvidedClassLoader() {
        String[] locations = { "META-INF/microprofile-config.properties" };
        ConfigSource fsSource = mockSource("fsSource");
        ConfigSource cpSource = mockSource("cpSource");
        doReturn(List.of(fsSource)).when(loader).tryFileSystem(any(URI.class), eq(600));
        doReturn(List.of(cpSource)).when(loader).tryClassPath(any(URI.class), eq(600), eq(mockClassLoader));
        List<ConfigSource> result = loader.loadConfigSources(locations, 600, mockClassLoader);
        assertEquals(List.of(fsSource, cpSource), result);
        verify(loader).tryClassPath(eq(URI.create("META-INF/microprofile-config.properties")), eq(600), eq(mockClassLoader));
    }

    @Test
    void shouldAggregateConfigSourcesFromMultipleLocationsInOrder() {
        String[] locations = { "file:/etc/app.conf", "jar:file:/opt/app.jar!/config.yaml",
                "http://example.com/remote.properties" };
        ConfigSource fsSource = mockSource("fsSource");
        ConfigSource jarSource = mockSource("jarSource");
        ConfigSource httpSource = mockSource("httpSource");
        doReturn(List.of(fsSource)).when(loader).tryFileSystem(eq(URI.create("file:/etc/app.conf")), eq(700));
        doReturn(List.of(jarSource)).when(loader).tryJar(eq(URI.create("jar:file:/opt/app.jar!/config.yaml")), eq(700));
        doReturn(List.of(httpSource)).when(loader).tryHttpResource(eq(URI.create("http://example.com/remote.properties")), eq(700));
        List<ConfigSource> result = loader.loadConfigSources(locations, 700, mockClassLoader);
        assertEquals(List.of(fsSource, jarSource, httpSource), result);
        InOrder inOrder = inOrder(loader);
        inOrder.verify(loader).tryFileSystem(eq(URI.create("file:/etc/app.conf")), eq(700));
        inOrder.verify(loader).tryJar(eq(URI.create("jar:file:/opt/app.jar!/config.yaml")), eq(700));
        inOrder.verify(loader).tryHttpResource(eq(URI.create("http://example.com/remote.properties")), eq(700));
    }

    @Test
    void whenFailOnMissingFileIsTrueExceptionFromTryFileSystemShouldPropagate() throws IOException {
        String[] locations = { "nonexistent/file.properties" };
        // make the loader report that it should fail on missing files
        doReturn(true).when(loader).failOnMissingFile();
        // stub tryFileSystem to throw FileNotFoundException
        doThrow(new FileNotFoundException("missing")).when(loader).tryFileSystem(any(URI.class), anyInt());
        FileNotFoundException thrown = assertThrows(FileNotFoundException.class,
                () -> loader.loadConfigSources(locations, 800, mockClassLoader));
        assertEquals("missing", thrown.getMessage());
    }

    @ParameterizedTest(name = "{index} => location={0}")
    @MethodSource("malformedUriProvider")
    void malformedUriShouldResultInIllegalArgumentException(String location) {
        String[] locations = { location };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> loader.loadConfigSources(locations, 100, mockClassLoader));
        assertTrue(thrown.getMessage().contains("Invalid URI"));
    }

    @Test
    void nullElementInLocationsArrayShouldThrowException() {
        String[] locations = { null };
        NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> loader.loadConfigSources(locations, 300, mockClassLoader));
        // message is not important – we only assert that a NPE is thrown
        assertNotNull(thrown);
    }

    @Test
    void invalidFilePathShouldPropagateNoSuchFileException() throws IOException {
        String[] locations = { "file:/<>invalid<>.properties" };
        doThrow(new NoSuchFileException("/<>invalid<>.properties")).when(loader).tryFileSystem(any(URI.class), anyInt());
        NoSuchFileException thrown = assertThrows(NoSuchFileException.class,
                () -> loader.loadConfigSources(locations, 400, mockClassLoader));
        assertEquals("/<>invalid<>.properties", thrown.getFile());
    }

    @Test
    void negativeOrdinalShouldResultInIllegalArgumentExceptionFromHelper() {
        String[] locations = { "file:/tmp/config.properties" };
        doThrow(new IllegalArgumentException("Ordinal must be non‑negative")).when(loader).tryFileSystem(any(URI.class), eq(-1));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> loader.loadConfigSources(locations, -1, mockClassLoader));
        assertEquals("Ordinal must be non‑negative", thrown.getMessage());
    }

    @Test
    void unknownProtocolCanBeHandledByFallbackMethod_whenOverridden() {
        // This test demonstrates that a subclass could override fallbackToUnknownProtocol.
        // The current abstract implementation does not invoke it, but we verify that
        // the method can be called directly and returns the stubbed list.
        URI uri = URI.create("custom://some/resource");
        ConfigSource fallbackSource = mockSource("fallbackSource");
        doReturn(List.of(fallbackSource)).when(loader).fallbackToUnknownProtocol(eq(uri), eq(900), eq(mockClassLoader));
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 900, mockClassLoader);
        assertEquals(List.of(fallbackSource), result);
    }
}
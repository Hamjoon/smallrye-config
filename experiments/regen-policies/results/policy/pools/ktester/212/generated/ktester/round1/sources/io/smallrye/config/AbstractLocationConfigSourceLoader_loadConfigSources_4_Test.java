package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.URI;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_4_Test {

    @Mock
    ClassLoader mockClassLoader;

    /**
     * Spy of the concrete test loader – we stub the protected “try*” methods.
     */
    TestLoader loaderSpy;

    /**
     * Dummy ConfigSource objects used in the various stubs.
     */
    ConfigSource fileSystemSource;

    ConfigSource classPathSource;

    ConfigSource jarSource;

    ConfigSource httpSource;

    /**
     * Concrete subclass used only for testing – the abstract methods are given trivial implementations.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws java.io.IOException {
            // Not used in the tests that exercise the protected “try*” methods.
            return null;
        }

        // expose the protected methods for easier stubbing in the test class
        @Override
        protected List<ConfigSource> tryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        @Override
        protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader) {
            return super.tryClassPath(uri, ordinal, classLoader);
        }

        @Override
        protected List<ConfigSource> tryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        @Override
        protected List<ConfigSource> tryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so that we can stub protected methods.
        TestLoader realLoader = new TestLoader();
        loaderSpy = Mockito.spy(realLoader);
        // Create simple mock ConfigSource instances.
        fileSystemSource = mock(ConfigSource.class);
        classPathSource = mock(ConfigSource.class);
        jarSource = mock(ConfigSource.class);
        httpSource = mock(ConfigSource.class);
        // Lenient stubbing – the helpers may or may not be called depending on the test.
        lenient().doReturn(Collections.singletonList(fileSystemSource)).when(loaderSpy).tryFileSystem(any(URI.class), anyInt());
        lenient().doReturn(Collections.singletonList(classPathSource)).when(loaderSpy).tryClassPath(any(URI.class), anyInt(), nullable(ClassLoader.class));
        lenient().doReturn(Collections.singletonList(jarSource)).when(loaderSpy).tryJar(any(URI.class), anyInt());
        lenient().doReturn(Collections.singletonList(httpSource)).when(loaderSpy).tryHttpResource(any(URI.class), anyInt());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test independent.
        clearInvocations(loaderSpy);
    }

    @Test
    void whenLocationsIsNullOrEmpty_thenReturnsEmptyList() {
        assertTrue(loaderSpy.loadConfigSources((String[]) null, 100, mockClassLoader).isEmpty(), "null locations should yield an empty list");
        assertTrue(loaderSpy.loadConfigSources(new String[0], 100, mockClassLoader).isEmpty(), "empty locations array should yield an empty list");
    }

    @Test
    void whenLocationHasNoScheme_thenTryFileSystemAndClassPathAreInvoked() {
        String[] locations = { "config.properties" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 200, mockClassLoader);
        assertEquals(2, result.size());
        assertSame(fileSystemSource, result.get(0));
        assertSame(classPathSource, result.get(1));
        verify(loaderSpy, times(1)).tryFileSystem(any(URI.class), eq(200));
        verify(loaderSpy, times(1)).tryClassPath(any(URI.class), eq(200), eq(mockClassLoader));
        verify(loaderSpy, never()).tryJar(any(), anyInt());
        verify(loaderSpy, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void whenLocationSchemeIsFile_thenOnlyTryFileSystemIsInvoked() {
        String[] locations = { "file:/tmp/config.properties" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 300, mockClassLoader);
        assertEquals(1, result.size());
        assertSame(fileSystemSource, result.get(0));
        verify(loaderSpy, times(1)).tryFileSystem(any(URI.class), eq(300));
        verify(loaderSpy, never()).tryClassPath(any(), anyInt(), any());
        verify(loaderSpy, never()).tryJar(any(), anyInt());
        verify(loaderSpy, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void whenLocationSchemeIsJar_thenOnlyTryJarIsInvoked() {
        String[] locations = { "jar:file:/tmp/app.jar!/config.properties" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 400, mockClassLoader);
        assertEquals(1, result.size());
        assertSame(jarSource, result.get(0));
        verify(loaderSpy, times(1)).tryJar(any(URI.class), eq(400));
        verify(loaderSpy, never()).tryFileSystem(any(), anyInt());
        verify(loaderSpy, never()).tryClassPath(any(), anyInt(), any());
        verify(loaderSpy, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void whenLocationSchemeIsHttp_thenOnlyTryHttpResourceIsInvoked() {
        String[] locations = { "http://example.com/config.properties" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 500, mockClassLoader);
        assertEquals(1, result.size());
        assertSame(httpSource, result.get(0));
        verify(loaderSpy, times(1)).tryHttpResource(any(URI.class), eq(500));
        verify(loaderSpy, never()).tryFileSystem(any(), anyInt());
        verify(loaderSpy, never()).tryClassPath(any(), anyInt(), any());
        verify(loaderSpy, never()).tryJar(any(), anyInt());
    }

    @Test
    void whenLocationSchemeIsUnsupported_thenThrowsException() {
        String[] locations = { "ftp://example.com/config.properties" };
        assertThrows(RuntimeException.class, () -> loaderSpy.loadConfigSources(locations, 600, mockClassLoader), "Unsupported scheme should cause a RuntimeException");
    }

    @ParameterizedTest
    @ValueSource(strings = { "http://example.com/config.yaml", "https://example.com/config.yaml" })
    void whenLocationSchemeIsHttpOrHttps_thenTryHttpResourceInvoked(String uri) {
        String[] locations = { uri };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 550, mockClassLoader);
        assertEquals(1, result.size());
        assertSame(httpSource, result.get(0));
        verify(loaderSpy, times(1)).tryHttpResource(any(URI.class), eq(550));
        verify(loaderSpy, never()).tryFileSystem(any(), anyInt());
        verify(loaderSpy, never()).tryClassPath(any(), anyInt(), any());
        verify(loaderSpy, never()).tryJar(any(), anyInt());
    }

    @Test
    void whenLocationIsEmptyString_thenTreatedAsNoScheme() {
        String[] locations = { "" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 210, mockClassLoader);
        assertEquals(2, result.size());
        assertSame(fileSystemSource, result.get(0));
        assertSame(classPathSource, result.get(1));
        verify(loaderSpy).tryFileSystem(any(URI.class), eq(210));
        verify(loaderSpy).tryClassPath(any(URI.class), eq(210), eq(mockClassLoader));
    }

    @Test
    void whenLocationIsInvalidUriString_thenExceptionPropagates() {
        String[] locations = { "::invalid::uri::" };
        assertThrows(IllegalArgumentException.class, () -> loaderSpy.loadConfigSources(locations, 220, mockClassLoader));
    }

    @Test
    void whenArrayContainsNullElement_thenExceptionIsThrown() {
        String[] locations = { null, "config.properties" };
        assertThrows(NullPointerException.class, () -> loaderSpy.loadConfigSources(locations, 100, mockClassLoader));
    }

    @Test
    void whenMultipleLocationsMixedIncludingUnsupported_thenExceptionAfterProcessingPrevious() {
        String[] locations = { // no scheme
        "config-no-scheme.properties", // file
        "file:/tmp/only-file.yaml", // jar
        "jar:file:/tmp/jar.jar!/inner.properties", // http
        "http://example.com/remote.conf", // unsupported
        "ftp://example.com/unsupported.conf" };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loaderSpy.loadConfigSources(locations, 700, mockClassLoader));
        // The first four entries should each trigger exactly one helper call.
        // no‑scheme + file
        verify(loaderSpy, times(2)).tryFileSystem(any(URI.class), eq(700));
        verify(loaderSpy, times(1)).tryClassPath(any(URI.class), eq(700), eq(mockClassLoader));
        verify(loaderSpy, times(1)).tryJar(any(URI.class), eq(700));
        verify(loaderSpy, times(1)).tryHttpResource(any(URI.class), eq(700));
    }

    @Test
    void whenDuplicateLocations_thenEachOccurrenceIsProcessedIndependently() {
        // Override the default stubs so that each call returns a *different* mock.
        doAnswer(invocation -> Collections.singletonList(mock(ConfigSource.class))).when(loaderSpy).tryFileSystem(any(URI.class), anyInt());
        doAnswer(invocation -> Collections.singletonList(mock(ConfigSource.class))).when(loaderSpy).tryClassPath(any(URI.class), anyInt(), any(ClassLoader.class));
        String[] locations = { "config.properties", "config.properties" };
        List<ConfigSource> result = loaderSpy.loadConfigSources(locations, 250, mockClassLoader);
        assertEquals(4, result.size());
        Set<ConfigSource> distinct = new HashSet<>(result);
        assertEquals(4, distinct.size(), "Each helper call should return a distinct ConfigSource");
        verify(loaderSpy, times(2)).tryFileSystem(any(URI.class), eq(250));
        verify(loaderSpy, times(2)).tryClassPath(any(URI.class), eq(250), eq(mockClassLoader));
    }

    @Test
    void ordinalIsPropagatedToSelectedHelper() {
        ArgumentCaptor<Integer> ordinalCaptor = ArgumentCaptor.forClass(Integer.class);
        String[] locations = { "file:/tmp/sample.yaml" };
        loaderSpy.loadConfigSources(locations, 777, mockClassLoader);
        verify(loaderSpy).tryFileSystem(any(URI.class), ordinalCaptor.capture());
        assertEquals(777, ordinalCaptor.getValue(), "Ordinal supplied to loadConfigSources must be forwarded to tryFileSystem");
    }

    @Test
    void classLoaderNullWhenNoScheme_thenClassPathReceivesNull() {
        ArgumentCaptor<ClassLoader> clCaptor = ArgumentCaptor.forClass(ClassLoader.class);
        String[] locations = { "config-no-scheme.properties" };
        loaderSpy.loadConfigSources(locations, 300, null);
        verify(loaderSpy).tryClassPath(any(URI.class), eq(300), clCaptor.capture());
        assertNull(clCaptor.getValue(), "When the caller passes a null ClassLoader, it must be forwarded unchanged");
    }
}

package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.URI;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_4_Test {

    /**
     * Spy of the concrete loader so we can stub the protected helper methods.
     */
    @InjectMocks
    TestLoader loader;

    // provided by the library at runtime.
    private static class ConfigMessagesStub {
    }

    /* --------------------------------------------------------------------- *
     *  Minimal concrete implementation – only the abstract methods that are
     *  not exercised by the tests are stubbed.
     * --------------------------------------------------------------------- */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws java.io.IOException {
            return mock(ConfigSource.class);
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
        // Create a fresh spy for each test to avoid cross‑test interference.
        loader = spy(new TestLoader());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy – not strictly necessary because a new one is created per test.
        clearInvocations(loader);
    }

    /* --------------------------------------------------------------------- *
     *  2. No scheme – both file‑system and class‑path helpers must be invoked
     * --------------------------------------------------------------------- */
    static Stream<Arguments> noSchemeProvider() {
        return Stream.of(Arguments.of("config/application.conf", "mockClassLoader1"), Arguments.of("/absolute/path/to/config.yaml", "mockClassLoader2"));
    }

    /* --------------------------------------------------------------------- *
     *  3. File scheme – only file‑system helper must be used
     * --------------------------------------------------------------------- */
    static Stream<Arguments> fileSchemeProvider() {
        return Stream.of(Arguments.of("file:/tmp/config.properties", 500), Arguments.of("file:///C:/config/settings.yml", 600));
    }

    /* --------------------------------------------------------------------- *
     *  5. HTTP/HTTPS scheme – only tryHttpResource must be used
     * --------------------------------------------------------------------- */
    static Stream<Arguments> httpSchemeProvider() {
        return Stream.of(Arguments.of("http://example.com/config.json", 800), Arguments.of("https://example.org/config.yaml", 900));
    }

    /* --------------------------------------------------------------------- *
     *  6. Unsupported scheme – should throw IllegalArgumentException
     * --------------------------------------------------------------------- */
    static Stream<Arguments> unsupportedSchemeProvider() {
        return Stream.of(Arguments.of("ftp://example.com/config.ini"), Arguments.of("customscheme:/path/to/resource"));
    }

    /* --------------------------------------------------------------------- *
     * 11. Malformed URI strings – conversion should throw IllegalArgumentException
     * --------------------------------------------------------------------- */
    static Stream<Arguments> malformedUriProvider() {
        return Stream.of(Arguments.of("http://[invalid-uri]"), Arguments.of("jar:file:/path with spaces.jar!/config.properties"));
    }

    @Test
    void testLoadConfigSources_NullOrEmptyLocations_ReturnsEmptyList() {
        // null locations
        List<ConfigSource> resultNull = loader.loadConfigSources((String[]) null, 100, Thread.currentThread().getContextClassLoader());
        assertTrue(resultNull.isEmpty(), "Result should be empty for null locations");
        // empty array
        List<ConfigSource> resultEmpty = loader.loadConfigSources(new String[0], 100, Thread.currentThread().getContextClassLoader());
        assertTrue(resultEmpty.isEmpty(), "Result should be empty for empty locations");
    }

    @Test
    void testLoadConfigSources_UnsupportedScheme_ThrowsException() {
        String[] locations = new String[] { "ftp://example.com/config.properties" };
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ConfigMessagesStub messages = mock(ConfigMessagesStub.class);
        // The actual exception is thrown by ConfigMessages.msg.schemeNotSupported(...).
        // We cannot easily replace the static call, but we can assert that an
        // IllegalArgumentException (the type used by the generated message) is thrown.
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 200, cl));
    }

    @Test
    void testLoadConfigSources_NoScheme_InvokesFileSystemAndClassPath() {
        // no scheme – treated as relative path
        String location = "myapp.conf";
        String[] locations = new String[] { location };
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ConfigSource fsSource = mock(ConfigSource.class);
        ConfigSource cpSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        doReturn(Collections.singletonList(cpSource)).when(loader).tryClassPath(any(URI.class), anyInt(), eq(cl));
        List<ConfigSource> result = loader.loadConfigSources(locations, 300, cl);
        assertEquals(2, result.size(), "Both file‑system and class‑path sources should be returned");
        assertTrue(result.containsAll(Arrays.asList(fsSource, cpSource)));
        // verify the helpers were called exactly once with the expected URI
        verify(loader, times(1)).tryFileSystem(argThat(uri -> uri.getScheme() == null), eq(300));
        verify(loader, times(1)).tryClassPath(argThat(uri -> uri.getScheme() == null), eq(300), eq(cl));
    }

    @Test
    void testLoadConfigSources_FileScheme_InvokesFileSystemOnly() {
        String location = "file:/tmp/app.conf";
        String[] locations = new String[] { location };
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ConfigSource fsSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        List<ConfigSource> result = loader.loadConfigSources(locations, 400, cl);
        assertEquals(1, result.size());
        assertSame(fsSource, result.get(0));
        verify(loader, times(1)).tryFileSystem(argThat(uri -> "file".equals(uri.getScheme())), eq(400));
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void testLoadConfigSources_JarScheme_InvokesJarOnly() {
        String location = "jar:file:/tmp/app.jar!/config.properties";
        String[] locations = new String[] { location };
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ConfigSource jarSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(jarSource)).when(loader).tryJar(any(URI.class), anyInt());
        List<ConfigSource> result = loader.loadConfigSources(locations, 500, cl);
        assertEquals(1, result.size());
        assertSame(jarSource, result.get(0));
        verify(loader, times(1)).tryJar(argThat(uri -> "jar".equals(uri.getScheme())), eq(500));
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryHttpResource(any(), anyInt());
    }

    @Test
    void testLoadConfigSources_HttpScheme_InvokesHttpOnly() {
        String location = "http://example.com/config.properties";
        String[] locations = new String[] { location };
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ConfigSource httpSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(httpSource)).when(loader).tryHttpResource(any(URI.class), anyInt());
        List<ConfigSource> result = loader.loadConfigSources(locations, 600, cl);
        assertEquals(1, result.size());
        assertSame(httpSource, result.get(0));
        verify(loader, times(1)).tryHttpResource(argThat(uri -> uri.getScheme().startsWith("http")), eq(600));
        verify(loader, never()).tryFileSystem(any(), anyInt());
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
        verify(loader, never()).tryJar(any(), anyInt());
    }

    /* --------------------------------------------------------------------- *
     *  7. Multiple mixed locations – helpers must be called for each and
     *     results concatenated in order.
     * --------------------------------------------------------------------- */
    @Test
    void testLoadConfigSources_MultipleLocationsMixed_AggregatesAllResults() {
        String[] locations = new String[] { // no scheme
        "config/app.properties", // file
        "file:/etc/app.yaml", // jar
        "jar:file:/my.jar!/conf.xml", // http
        "https://example.com/remote.conf" };
        ClassLoader cl = mock(ClassLoader.class, "mixedCL");
        // Prepare distinct mock ConfigSources for each helper
        ConfigSource fsNoScheme = mock(ConfigSource.class, "fsNoScheme");
        ConfigSource cpNoScheme = mock(ConfigSource.class, "cpNoScheme");
        ConfigSource fsFile = mock(ConfigSource.class, "fsFile");
        ConfigSource jar = mock(ConfigSource.class, "jar");
        ConfigSource http = mock(ConfigSource.class, "http");
        // Stubbing helpers
        doReturn(Collections.singletonList(fsNoScheme)).when(loader).tryFileSystem(argThat(uri -> uri.getScheme() == null), anyInt());
        doReturn(Collections.singletonList(cpNoScheme)).when(loader).tryClassPath(argThat(uri -> uri.getScheme() == null), anyInt(), eq(cl));
        doReturn(Collections.singletonList(fsFile)).when(loader).tryFileSystem(argThat(uri -> "file".equals(uri.getScheme())), anyInt());
        doReturn(Collections.singletonList(jar)).when(loader).tryJar(argThat(uri -> "jar".equals(uri.getScheme())), anyInt());
        doReturn(Collections.singletonList(http)).when(loader).tryHttpResource(argThat(uri -> uri.getScheme().startsWith("http")), anyInt());
        List<ConfigSource> result = loader.loadConfigSources(locations, 1200, cl);
        // Expected order: fsNoScheme, cpNoScheme, fsFile, jar, http
        List<ConfigSource> expected = Arrays.asList(fsNoScheme, cpNoScheme, fsFile, jar, http);
        assertEquals(expected, result, "All ConfigSources must be concatenated in processing order");
        // Verify each helper was called exactly once
        verify(loader, times(1)).tryFileSystem(argThat(uri -> uri.getScheme() == null), eq(1200));
        verify(loader, times(1)).tryClassPath(argThat(uri -> uri.getScheme() == null), eq(1200), eq(cl));
        verify(loader, times(1)).tryFileSystem(argThat(uri -> "file".equals(uri.getScheme())), eq(1200));
        verify(loader, times(1)).tryJar(argThat(uri -> "jar".equals(uri.getScheme())), eq(1200));
        verify(loader, times(1)).tryHttpResource(argThat(uri -> uri.getScheme().startsWith("http")), eq(1200));
    }

    /* --------------------------------------------------------------------- *
     *  8. Ordinal propagation – the ordinal argument must be forwarded unchanged
     * --------------------------------------------------------------------- */
    @Test
    void testLoadConfigSources_OrdinalPropagation_FileScheme() {
        String location = "file:/tmp/conf.properties";
        int ordinal = 42;
        ConfigSource fsSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        loader.loadConfigSources(new String[] { location }, ordinal, Thread.currentThread().getContextClassLoader());
        ArgumentCaptor<Integer> ordinalCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(loader).tryFileSystem(any(URI.class), ordinalCaptor.capture());
        assertEquals(ordinal, ordinalCaptor.getValue(), "Ordinal must be passed unchanged to tryFileSystem");
    }

    @Test
    void testLoadConfigSources_OrdinalPropagation_NoScheme() {
        String location = "config/app.conf";
        int ordinal = 999;
        ClassLoader cl = mock(ClassLoader.class);
        ConfigSource fsSource = mock(ConfigSource.class);
        ConfigSource cpSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        doReturn(Collections.singletonList(cpSource)).when(loader).tryClassPath(any(URI.class), anyInt(), eq(cl));
        loader.loadConfigSources(new String[] { location }, ordinal, cl);
        ArgumentCaptor<Integer> ordinalCaptorFs = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> ordinalCaptorCp = ArgumentCaptor.forClass(Integer.class);
        verify(loader).tryFileSystem(any(URI.class), ordinalCaptorFs.capture());
        verify(loader).tryClassPath(any(URI.class), ordinalCaptorCp.capture(), eq(cl));
        assertEquals(ordinal, ordinalCaptorFs.getValue(), "Ordinal must be forwarded to tryFileSystem");
        assertEquals(ordinal, ordinalCaptorCp.getValue(), "Ordinal must be forwarded to tryClassPath");
    }

    /* --------------------------------------------------------------------- *
     *  9. ClassLoader propagation – only relevant for class‑path loading
     * --------------------------------------------------------------------- */
    @Test
    void testLoadConfigSources_ClassLoaderPropagation_NoScheme() {
        String location = "config/app.conf";
        int ordinal = 123;
        ClassLoader customCL = mock(ClassLoader.class);
        ConfigSource fsSource = mock(ConfigSource.class);
        ConfigSource cpSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        doReturn(Collections.singletonList(cpSource)).when(loader).tryClassPath(any(URI.class), anyInt(), eq(customCL));
        loader.loadConfigSources(new String[] { location }, ordinal, customCL);
        verify(loader).tryClassPath(any(URI.class), eq(ordinal), eq(customCL));
    }

    @Test
    void testLoadConfigSources_ClassLoaderPropagation_FileScheme() {
        String location = "file:/tmp/app.conf";
        int ordinal = 456;
        ClassLoader customCL = mock(ClassLoader.class);
        ConfigSource fsSource = mock(ConfigSource.class);
        doReturn(Collections.singletonList(fsSource)).when(loader).tryFileSystem(any(URI.class), anyInt());
        loader.loadConfigSources(new String[] { location }, ordinal, customCL);
        // tryClassPath must never be invoked for a file scheme
        verify(loader, never()).tryClassPath(any(), anyInt(), any());
    }

    /* --------------------------------------------------------------------- *
     * 10. Null element inside locations array – conversion should fail
     * --------------------------------------------------------------------- */
    @Test
    void testLoadConfigSources_NullLocationElement_ThrowsException() {
        String[] locations = new String[] { null, "file:/tmp/config.properties" };
        assertThrows(NullPointerException.class, () -> loader.loadConfigSources(locations, 123, Thread.currentThread().getContextClassLoader()));
    }

    @ParameterizedTest
    @MethodSource("malformedUriProvider")
    void testLoadConfigSources_MalformedUri_ThrowsException(String malformed) {
        String[] locations = new String[] { malformed };
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 456, Thread.currentThread().getContextClassLoader()));
    }
}

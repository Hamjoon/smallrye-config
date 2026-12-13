package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;
import java.net.URL;
import java.net.URI;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_2_Test {

    @Mock
    ConfigSource // supplied by MockitoExtension
    mockConfigSource;

    private TestLoader loader;

    private List<ConfigSource> expectedList;

    /**
     * Minimal concrete implementation – only the abstract members are implemented.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Controls the behaviour of {@link #failOnMissingFile()}.
         */
        private final boolean failOnMissing;

        /**
         * The ordinal that {@link #loadConfigSource(URL,int)} will expose via the mock.
         */
        private final int stubOrdinal;

        /**
         * Result that should be returned by the three‑argument overload used in the first tests.
         */
        private final List<ConfigSource> stubResult;

        /* captured arguments for verification in tests */
        public String[] capturedLocations;

        public int capturedOrdinal;

        public ClassLoader capturedClassLoader;

        /* --------------------------------------------------------------------- */
        /* Constructors                                                          */
        /* --------------------------------------------------------------------- */
        /**
         * Constructor used by the first two tests – returns a predefined list.
         */
        TestLoader(List<ConfigSource> stubResult) {
            this.failOnMissing = false;
            this.stubOrdinal = 0;
            this.stubResult = stubResult;
        }

        /**
         * Constructor used by the majority of tests – enables spying on behaviour.
         */
        TestLoader(boolean failOnMissing, int stubOrdinal) {
            this.failOnMissing = failOnMissing;
            this.stubOrdinal = stubOrdinal;
            // not used when spying
            this.stubResult = Collections.emptyList();
        }

        /**
         * Expose the protected two‑argument overload for the tests.
         */
        List<ConfigSource> invokeLoadConfigSources(String[] locations, int ordinal) {
            return super.loadConfigSources(locations, ordinal);
        }

        /* --------------------------------------------------------------------- */
        /* Capture the three‑argument call so the test can assert on it.         */
        /* --------------------------------------------------------------------- */
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            this.capturedClassLoader = classLoader;
            // When the test was constructed with a stubResult we return it,
            // otherwise we delegate to the real implementation.
            return stubResult.isEmpty() ? super.loadConfigSources(locations, ordinal, classLoader) : stubResult;
        }

        /* --------------------------------------------------------------- */
        /* Abstract contract – simple, deterministic implementations.      */
        /* --------------------------------------------------------------- */
        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//             // Return a mock ConfigSource that reports the supplied ordinal.
//             ConfigSource cs = mock(ConfigSource.class);
//             when(cs.getOrdinal()).thenReturn(ordinal);
//             return cs;
//         }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
        /* --------------------------------------------------------------- */
        /* The remaining helper methods (tryFileSystem, tryClassPath, …)   */
        /* are *not* overridden here – they will be stubbed with Mockito   */
        /* in each test case to avoid any real file/network access.       */
        /* --------------------------------------------------------------- */
    }

    @BeforeEach
    void setupBeforeEach() {
        expectedList = Collections.singletonList(mockConfigSource);
        loader = new TestLoader(expectedList);
    }

    /**
     * Helper that creates a spied loader with the given *failOnMissing* flag.
     */
//     private TestLoader spyLoader(boolean failOnMissing, int ordinal) {
//         TestLoader real = new TestLoader(failOnMissing, ordinal);
//         return spy(real);
//     }

    @Test
    void loadConfigSources_delegatesToThreeArgumentVersion_andReturnsResult() {
        // GIVEN
        String[] locations = { "classpath:/app.properties", "file:/etc/app.properties" };
        int ordinal = 250;
        // WHEN
        List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
        // THEN
        assertSame(expectedList, result, "The result should be the stub list returned by the overridden method");
        assertArrayEquals(locations, loader.capturedLocations, "The locations array should be passed unchanged");
        assertEquals(ordinal, loader.capturedOrdinal, "The ordinal should be passed unchanged");
        assertNotNull(loader.capturedClassLoader, "A non‑null ClassLoader should be supplied");
        // The ClassLoader used by the implementation is the context ClassLoader.
        assertSame(SecuritySupport.getContextClassLoader(), loader.capturedClassLoader, "The ClassLoader must be the context ClassLoader");
    }

    @Test
    void loadConfigSources_nullLocations_returnsEmptyListFromOverride() {
        // GIVEN
        String[] locations = null;
        int ordinal = 100;
        // WHEN
        List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
        // THEN
        assertSame(expectedList, result);
        assertNull(loader.capturedLocations, "Captured locations should be null when null is passed");
        assertEquals(ordinal, loader.capturedOrdinal);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validFileLocation_returnsConfigSource() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/config.properties" };
//         int ordinal = 100;
//         TestLoader loader = spyLoader(false, ordinal);
//         // stub tryFileSystem to return a list with our mock source
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryFileSystem(eq(new URI("file:/tmp/config.properties")), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         assertSame(mockConfigSource, result.get(0));
//         verify(loader).tryFileSystem(any(URI.class), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void missingFile_failOnMissing_true_propagatesException() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/nonexistent/config.properties" };
//         int ordinal = 200;
//         TestLoader loader = spyLoader(true, ordinal);
//         doThrow(new FileNotFoundException("missing")).when(loader).tryFileSystem(eq(new URI("file:/nonexistent/config.properties")), eq(ordinal));
//         // WHEN / THEN
//         assertThrows(FileNotFoundException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//         verify(loader).tryFileSystem(any(URI.class), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void missingFile_failOnMissing_false_returnsEmptyList() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/nonexistent/config.properties" };
//         int ordinal = 300;
//         TestLoader loader = spyLoader(false, ordinal);
//         doReturn(Collections.emptyList()).when(loader).tryFileSystem(eq(new URI("file:/nonexistent/config.properties")), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//         verify(loader).tryFileSystem(any(URI.class), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void unknownProtocol_delegatesToFallback() throws Exception {
//         // GIVEN
//         String[] locations = { "unknown:/some/path" };
//         int ordinal = 400;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("unknown:/some/path");
//         List<ConfigSource> fallbackResult = Collections.singletonList(mockConfigSource);
//         doReturn(fallbackResult).when(loader).fallbackToUnknownProtocol(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertSame(fallbackResult, result);
//         verify(loader).fallbackToUnknownProtocol(eq(uri), eq(ordinal), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void classpathResourceFound_returnsConfigSource() throws Exception {
//         // GIVEN
//         String[] locations = { "classpath:/config/application.properties" };
//         int ordinal = 500;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("classpath:/config/application.properties");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         assertSame(mockConfigSource, result.get(0));
//         verify(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void classpathResourceMissing_returnsEmptyList() throws Exception {
//         // GIVEN
//         String[] locations = { "classpath:/config/missing.properties" };
//         int ordinal = 600;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("classpath:/config/missing.properties");
//         doReturn(Collections.emptyList()).when(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//         verify(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void httpResourceSuccess_returnsConfigSource() throws Exception {
//         // GIVEN
//         String[] locations = { "http://example.com/config.yaml" };
//         int ordinal = 700;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("http://example.com/config.yaml");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryHttpResource(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         assertSame(mockConfigSource, result.get(0));
//         verify(loader).tryHttpResource(eq(uri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void httpResourceFailure_failOnMissing_true_propagates() throws Exception {
//         // GIVEN
//         String[] locations = { "http://example.com/missing.yaml" };
//         int ordinal = 800;
//         TestLoader loader = spyLoader(true, ordinal);
//         URI uri = new URI("http://example.com/missing.yaml");
//         doThrow(new IOException("404")).when(loader).tryHttpResource(eq(uri), eq(ordinal));
//         // WHEN / THEN
//         assertThrows(IOException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//         verify(loader).tryHttpResource(eq(uri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void httpResourceFailure_failOnMissing_false_returnsEmpty() throws Exception {
//         // GIVEN
//         String[] locations = { "http://example.com/missing.yaml" };
//         int ordinal = 800;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("http://example.com/missing.yaml");
//         doReturn(Collections.emptyList()).when(loader).tryHttpResource(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//         verify(loader).tryHttpResource(eq(uri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void jarProtocolSuccess_returnsConfigSource() throws Exception {
//         // GIVEN
//         String[] locations = { "jar:file:/app/lib/config.jar!/config.properties" };
//         int ordinal = 900;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("jar:file:/app/lib/config.jar!/config.properties");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryJar(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         assertSame(mockConfigSource, result.get(0));
//         verify(loader).tryJar(eq(uri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void profileHandling_returnsMainAndProfileSources() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/application.properties" };
//         int ordinal = 1000;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("file:/tmp/application.properties");
//         ConfigSource main = mock(ConfigSource.class);
//         ConfigSource profile = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(ordinal);
//         when(profile.getOrdinal()).thenReturn(ordinal);
//         // tryFileSystem returns the main source
//         doReturn(Collections.singletonList(main)).when(loader).tryFileSystem(eq(uri), eq(ordinal));
//         // tryProfiles returns the profile source
//         doReturn(Collections.singletonList(profile)).when(loader).tryProfiles(eq(uri), eq(main));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(2, result.size());
//         assertTrue(result.containsAll(List.of(main, profile)));
//         verify(loader).tryFileSystem(eq(uri), eq(ordinal));
//         verify(loader).tryProfiles(eq(uri), eq(main));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void multipleLocationsMixed_failOnMissingFalse_ignoresMissing() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/config.properties", "classpath:/config/app.properties", "file:/nonexistent/missing.properties" };
//         int ordinal = 150;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI fileUri = new URI("file:/tmp/config.properties");
//         URI classpathUri = new URI("classpath:/config/app.properties");
//         URI missingUri = new URI("file:/nonexistent/missing.properties");
//         ConfigSource fileCs = mock(ConfigSource.class);
//         ConfigSource cpCs = mock(ConfigSource.class);
//         when(fileCs.getOrdinal()).thenReturn(ordinal);
//         when(cpCs.getOrdinal()).thenReturn(ordinal);
//         doReturn(Collections.singletonList(fileCs)).when(loader).tryFileSystem(eq(fileUri), eq(ordinal));
//         doReturn(Collections.singletonList(cpCs)).when(loader).tryClassPath(eq(classpathUri), eq(ordinal), any(ClassLoader.class));
//         doReturn(Collections.emptyList()).when(loader).tryFileSystem(eq(missingUri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(2, result.size());
//         assertTrue(result.containsAll(List.of(fileCs, cpCs)));
//         verify(loader).tryFileSystem(eq(fileUri), eq(ordinal));
//         verify(loader).tryClassPath(eq(classpathUri), eq(ordinal), any(ClassLoader.class));
//         verify(loader).tryFileSystem(eq(missingUri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void multipleLocationsMissing_failOnMissingTrue_throws() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/config.properties", "file:/nonexistent/missing.properties" };
//         int ordinal = 250;
//         TestLoader loader = spyLoader(true, ordinal);
//         URI goodUri = new URI("file:/tmp/config.properties");
//         URI badUri = new URI("file:/nonexistent/missing.properties");
//         ConfigSource goodCs = mock(ConfigSource.class);
//         when(goodCs.getOrdinal()).thenReturn(ordinal);
//         doReturn(Collections.singletonList(goodCs)).when(loader).tryFileSystem(eq(goodUri), eq(ordinal));
//         doThrow(new FileNotFoundException("missing")).when(loader).tryFileSystem(eq(badUri), eq(ordinal));
//         // WHEN / THEN
//         assertThrows(FileNotFoundException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//         verify(loader).tryFileSystem(eq(goodUri), eq(ordinal));
//         verify(loader).tryFileSystem(eq(badUri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void nullLocationsArray_throwsNullPointerException() {
        // GIVEN
        TestLoader loader = spyLoader(false, 300);
        String[] locations = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> loader.invokeLoadConfigSources(locations, 300));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyLocationsArray_returnsEmptyList() {
        // GIVEN
        TestLoader loader = spyLoader(false, 350);
        String[] locations = {};
        // WHEN
        List<ConfigSource> result = loader.invokeLoadConfigSources(locations, 350);
        // THEN
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void unsupportedFileExtension_returnsEmptyList() throws Exception {
//         // GIVEN
//         // .txt not in getFileExtensions()
//         String[] locations = { "file:/tmp/config.txt" };
//         int ordinal = 400;
//         TestLoader loader = spyLoader(false, ordinal);
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//         verify(loader, never()).tryFileSystem(any(URI.class), anyInt());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void malformedUriString_throwsIllegalArgumentException() {
        // GIVEN
        String[] locations = { "http//missingcolon.com/config.yaml" };
        TestLoader loader = spyLoader(false, 450);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> loader.invokeLoadConfigSources(locations, 450));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void locationWithWhitespace_isTrimmed() throws Exception {
//         // GIVEN
//         String[] locations = { "  file:/tmp/whitespace.properties  " };
//         int ordinal = 500;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI trimmedUri = new URI("file:/tmp/whitespace.properties");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryFileSystem(eq(trimmedUri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         verify(loader).tryFileSystem(eq(trimmedUri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void duplicateLocationStrings_processedIndependently() throws Exception {
//         // GIVEN
//         String[] locations = { "classpath:/config/app.properties", "classpath:/config/app.properties" };
//         int ordinal = 550;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("classpath:/config/app.properties");
//         ConfigSource cs1 = mock(ConfigSource.class);
//         ConfigSource cs2 = mock(ConfigSource.class);
//         when(cs1.getOrdinal()).thenReturn(ordinal);
//         when(cs2.getOrdinal()).thenReturn(ordinal);
//         // First call returns cs1, second call returns cs2
//         doReturn(Collections.singletonList(cs1)).doReturn(Collections.singletonList(cs2)).when(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(2, result.size());
//         assertTrue(result.containsAll(List.of(cs1, cs2)));
//         verify(loader, times(2)).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void fileUriWithQuery_isHandled() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/config.properties?profile=dev" };
//         int ordinal = 600;
//         TestLoader loader = spyLoader(false, ordinal);
//         // The query part is ignored when constructing the Path – the loader should
//         // still call tryFileSystem with the same URI (query retained).
//         URI uri = new URI("file:/tmp/config.properties?profile=dev");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryFileSystem(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         verify(loader).tryFileSystem(eq(uri), eq(ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void classpathUriWithFragment_isHandled() throws Exception {
//         // GIVEN
//         String[] locations = { "classpath:/config/application.properties#v1" };
//         int ordinal = 650;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("classpath:/config/application.properties#v1");
//         doReturn(Collections.singletonList(mockConfigSource)).when(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         verify(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void ordinalPropagation_toConfigSource() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/ordinal-test.properties" };
//         int ordinal = 777;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("file:/tmp/ordinal-test.properties");
//         ConfigSource cs = loader.loadConfigSource(new URL("file:/tmp/ordinal-test.properties"), ordinal);
//         doReturn(Collections.singletonList(cs)).when(loader).tryFileSystem(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertEquals(1, result.size());
//         ConfigSource returned = result.get(0);
//         assertEquals(ordinal, returned.getOrdinal(), "The ConfigSource must expose the same ordinal that was passed to loadConfigSources");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void negativeOrdinal_throwsIllegalArgumentException() {
        // GIVEN
        String[] locations = { "file:/tmp/config.properties" };
        TestLoader loader = spyLoader(false, -1);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> loader.invokeLoadConfigSources(locations, -1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void locationArrayContainsNullElement_throwsNullPointerException() {
        // GIVEN
        String[] locations = { null, "file:/tmp/config.properties" };
        TestLoader loader = spyLoader(false, 100);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> loader.invokeLoadConfigSources(locations, 100));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void locationArrayContainsEmptyString_throwsIllegalArgumentException() {
        // GIVEN
        String[] locations = { " " };
        TestLoader loader = spyLoader(false, 200);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> loader.invokeLoadConfigSources(locations, 200));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void ioExceptionFromLoadConfigSource_failOnMissingTrue_propagates() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/unreadable.properties" };
//         int ordinal = 300;
//         TestLoader loader = spyLoader(true, ordinal);
//         URI uri = new URI("file:/tmp/unreadable.properties");
//         // Simulate tryFileSystem calling loadConfigSource which throws IOException
//         doAnswer(invocation -> {
//             throw new IOException("cannot read");
//         }).when(loader).tryFileSystem(eq(uri), eq(ordinal));
//         // WHEN / THEN
//         assertThrows(IOException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void ioExceptionFromLoadConfigSource_failOnMissingFalse_returnsEmpty() throws Exception {
//         // GIVEN
//         String[] locations = { "file:/tmp/unreadable.properties" };
//         int ordinal = 400;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("file:/tmp/unreadable.properties");
//         doAnswer(invocation -> Collections.emptyList()).when(loader).tryFileSystem(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void fallbackToUnknownProtocolRuntimeException_propagates() throws Exception {
//         // GIVEN
//         String[] locations = { "unknown:/trigger/exception" };
//         int ordinal = 500;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("unknown:/trigger/exception");
//         doThrow(new RuntimeException("boom")).when(loader).fallbackToUnknownProtocol(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void uriWithIllegalCharacters_throwsIllegalArgumentException() {
        // GIVEN
        String[] locations = { "file:/tmp/invalid|name.properties" };
        TestLoader loader = spyLoader(false, 600);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> loader.invokeLoadConfigSources(locations, 600));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void classpathAccessSecurityException_propagates() throws Exception {
//         // GIVEN
//         String[] locations = { "classpath:/secure/config.properties" };
//         int ordinal = 700;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("classpath:/secure/config.properties");
//         doThrow(new SecurityException("access denied")).when(loader).tryClassPath(eq(uri), eq(ordinal), any(ClassLoader.class));
//         // WHEN / THEN
//         assertThrows(SecurityException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void tryJarIOException_failOnMissingTrue_propagates() throws Exception {
//         // GIVEN
//         String[] locations = { "jar:file:/nonexistent.jar!/config.properties" };
//         int ordinal = 800;
//         TestLoader loader = spyLoader(true, ordinal);
//         URI uri = new URI("jar:file:/nonexistent.jar!/config.properties");
//         doThrow(new IOException("jar not found")).when(loader).tryJar(eq(uri), eq(ordinal));
//         // WHEN / THEN
//         assertThrows(IOException.class, () -> loader.invokeLoadConfigSources(locations, ordinal));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void tryJarIOException_failOnMissingFalse_returnsEmpty() throws Exception {
//         // GIVEN
//         String[] locations = { "jar:file:/nonexistent.jar!/config.properties" };
//         int ordinal = 900;
//         TestLoader loader = spyLoader(false, ordinal);
//         URI uri = new URI("jar:file:/nonexistent.jar!/config.properties");
//         doReturn(Collections.emptyList()).when(loader).tryJar(eq(uri), eq(ordinal));
//         // WHEN
//         List<ConfigSource> result = loader.invokeLoadConfigSources(locations, ordinal);
//         // THEN
//         assertTrue(result.isEmpty());
//     }
}
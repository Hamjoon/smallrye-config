package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;
import java.net.URI;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_loadConfigSources_2_Test {

    /**
     * Spy of the concrete loader so we can stub/verify protected delegations.
     */
    @InjectMocks
    TestLoader loader;

    /* -------------------------------------------------------------
     *  Helper concrete implementation used only for the unit tests
     * ------------------------------------------------------------- */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Flag that can be toggled from the test to control {@code failOnMissingFile()}.
         */
        private boolean failOnMissing = false;

        void setFailOnMissingFile(boolean value) {
            this.failOnMissing = value;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties", "yaml", "yml" };
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used – the protected “try…” methods are stubbed in the tests.
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader cl) {
            // Default implementation – will be stubbed in the tests.
            return Collections.emptyList();
        }
        // NOTE:
        // We deliberately do NOT override the array‑based overload
        // {@code loadConfigSources(String[], int, ClassLoader)}.
        // The original implementation in {@link AbstractLocationConfigSourceLoader}
        // already performs the required validation and delegates to the
        // single‑location method {@code loadConfigSources(String, int, ClassLoader)}.
        // Overriding it would bypass Mockito's stubbing (because a call to
        // {@code super.loadConfigSources(...)} is not intercepted), which leads
        // to the {@code PotentialStubbingProblem} observed in the failing tests.
        // By keeping the original implementation we allow the spy to intercept
        // the single‑location method and the tests to verify the correct behaviour.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test to avoid cross‑test interference.
        loader = spy(new TestLoader());
        // Stub the three‑argument variant that the array‑based method ultimately calls.
        // For every location we return a list containing a single mock ConfigSource.
        doAnswer(invocation -> {
            String location = invocation.getArgument(0);
            ConfigSource mockSource = mock(ConfigSource.class, location);
            return Collections.singletonList(mockSource);
        }).when(loader).loadConfigSources(anyString(), anyInt(), any(ClassLoader.class));
        // ----- file protocol -------------------------------------------------
        doAnswer(invocation -> {
            URI uri = invocation.getArgument(0);
            int ordinal = invocation.getArgument(1);
            String path = uri.getPath();
            if (path.contains("existing-config.properties")) {
                ConfigSource cs = mock(ConfigSource.class, "fileExisting");
                when(cs.getOrdinal()).thenReturn(ordinal);
                return Collections.singletonList(cs);
            }
            if (path.contains("missing-config.properties")) {
                if (loader.failOnMissingFile()) {
                    throw new FileNotFoundException("File not found: " + uri);
                }
                return Collections.emptyList();
            }
            return Collections.emptyList();
        }).when(loader).tryFileSystem(any(URI.class), anyInt());
        // ----- classpath protocol -------------------------------------------
        doAnswer(invocation -> {
            URI uri = invocation.getArgument(0);
            int ordinal = invocation.getArgument(1);
            String path = uri.getSchemeSpecificPart();
            if (path.contains("app-config.yaml") || path.contains("app.yaml")) {
                ConfigSource cs = mock(ConfigSource.class, "classpathFound");
                when(cs.getOrdinal()).thenReturn(ordinal);
                return Collections.singletonList(cs);
            }
            // resource not found
            return Collections.emptyList();
        }).when(loader).tryClassPath(any(URI.class), anyInt(), any(ClassLoader.class));
        // ----- HTTP/HTTPS protocol -------------------------------------------
        doAnswer(invocation -> {
            URI uri = invocation.getArgument(0);
            int ordinal = invocation.getArgument(1);
            String path = uri.getPath();
            if (path.contains("config.properties") && !path.contains("missing")) {
                ConfigSource cs = mock(ConfigSource.class, "httpFound");
                when(cs.getOrdinal()).thenReturn(ordinal);
                return Collections.singletonList(cs);
            }
            // 404 or other error
            return Collections.emptyList();
        }).when(loader).tryHttpResource(any(URI.class), anyInt());
        // ----- JAR protocol --------------------------------------------------
        doAnswer(invocation -> {
            URI uri = invocation.getArgument(0);
            int ordinal = invocation.getArgument(1);
            String ssp = uri.getSchemeSpecificPart();
            if (ssp.contains("app.jar") && ssp.contains("config.yaml")) {
                ConfigSource cs = mock(ConfigSource.class, "jarFound");
                when(cs.getOrdinal()).thenReturn(ordinal);
                return Collections.singletonList(cs);
            }
            return Collections.emptyList();
        }).when(loader).tryJar(any(URI.class), anyInt());
        // ----- unknown protocol fallback --------------------------------------
        doAnswer(invocation -> {
            ConfigSource cs = mock(ConfigSource.class, "fallback");
            return Collections.singletonList(cs);
        }).when(loader).fallbackToUnknownProtocol(any(URI.class), anyInt(), any(ClassLoader.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to clear any recorded interactions.
        clearInvocations(loader);
    }

    @Test
    void testNullLocationsReturnsEmptyList() {
        List<ConfigSource> result = loader.loadConfigSources((String[]) null, 100);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null locations");
        verify(loader, never()).loadConfigSources(anyString(), anyInt(), any(ClassLoader.class));
    }

    @Test
    void testEmptyArrayReturnsEmptyList() {
        List<ConfigSource> result = loader.loadConfigSources(new String[0], 200);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be empty for an empty locations array");
        verify(loader, never()).loadConfigSources(anyString(), anyInt(), any(ClassLoader.class));
    }

    @Test
    void testMultipleLocationsDelegateCorrectly() {
        String[] locations = new String[] { "classpath:/app.properties", "file:/tmp/custom.properties" };
        int ordinal = 300;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(locations.length, result.size(), "Result size must equal the number of locations supplied");
        for (String loc : locations) {
            verify(loader, times(1)).loadConfigSources(eq(loc), eq(ordinal), any(ClassLoader.class));
        }
        verifyNoMoreInteractions(loader);
    }

    @Test
    void testNullLocationsThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources((String) null, 100), "null locations array must cause IllegalArgumentException");
    }

    @Test
    void testArrayWithNullElementThrowsIllegalArgumentException() {
        String[] locations = new String[] { "file:/tmp/config.properties", null };
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 300));
    }

    @Test
    void testArrayWithEmptyStringThrowsIllegalArgumentException() {
        String[] locations = new String[] { "" };
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 400));
    }

    @Test
    void testArrayWithMalformedUriThrowsIllegalArgumentException() {
        String[] locations = new String[] { "ht!tp://bad^uri" };
        assertThrows(IllegalArgumentException.class, () -> loader.loadConfigSources(locations, 500));
    }

    @Test
    void testFileProtocolExistingFile() {
        String[] locations = new String[] { "file:/tmp/existing-config.properties" };
        int ordinal = 600;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size(), "Existing file must produce one ConfigSource");
        verify(loader, times(1)).tryFileSystem(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testFileProtocolMissingFileFailTrue() {
        loader.setFailOnMissingFile(true);
        String[] locations = new String[] { "file:/tmp/missing-config.properties" };
        int ordinal = 700;
        assertThrows(FileNotFoundException.class, () -> loader.loadConfigSources(locations, ordinal));
        verify(loader, times(1)).tryFileSystem(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testFileProtocolMissingFileFailFalse() {
        loader.setFailOnMissingFile(false);
        String[] locations = new String[] { "file:/tmp/missing-config.properties" };
        int ordinal = 800;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertTrue(result.isEmpty(), "Missing file should be ignored when failOnMissingFile() is false");
        verify(loader, times(1)).tryFileSystem(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testClasspathProtocolFound() {
        String[] locations = new String[] { "classpath:app-config.yaml" };
        int ordinal = 900;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size(), "Classpath resource must be loaded");
        verify(loader, times(1)).tryClassPath(eq(URI.create(locations[0])), eq(ordinal), any(ClassLoader.class));
    }

    @Test
    void testClasspathProtocolNotFound() {
        String[] locations = new String[] { "classpath:non-existent.yaml" };
        int ordinal = 1000;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertTrue(result.isEmpty(), "Missing class‑path resource should yield an empty list");
        verify(loader, times(1)).tryClassPath(eq(URI.create(locations[0])), eq(ordinal), any(ClassLoader.class));
    }

    @Test
    void testHttpProtocolSuccess() {
        String[] locations = new String[] { "https://example.com/config.properties" };
        int ordinal = 1100;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size(), "Reachable HTTP(S) resource must produce a ConfigSource");
        verify(loader, times(1)).tryHttpResource(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testHttpProtocolNotFound() {
        String[] locations = new String[] { "https://example.com/missing.properties" };
        int ordinal = 1200;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertTrue(result.isEmpty(), "Unreachable HTTP resource should be ignored");
        verify(loader, times(1)).tryHttpResource(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testJarProtocolSuccess() {
        String[] locations = new String[] { "jar:file:/tmp/app.jar!/config.yaml" };
        int ordinal = 1300;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size(), "JAR entry must be loaded");
        verify(loader, times(1)).tryJar(eq(URI.create(locations[0])), eq(ordinal));
    }

    @Test
    void testUnknownProtocolDelegatesToFallback() {
        String[] locations = new String[] { "ftp://example.com/config.properties" };
        int ordinal = 1400;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(1, result.size(), "Fallback should return its own ConfigSource");
        verify(loader, times(1)).fallbackToUnknownProtocol(eq(URI.create(locations[0])), eq(ordinal), any(ClassLoader.class));
    }

    @Test
    void testMultipleLocationsAllSuccess() {
        String[] locations = new String[] { "classpath:app.yaml", "file:/tmp/override.properties", "https://example.com/remote.conf" };
        int ordinal = 1500;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(3, result.size(), "All three locations should yield a ConfigSource each");
        verify(loader, times(1)).tryClassPath(eq(URI.create(locations[0])), eq(ordinal), any(ClassLoader.class));
        verify(loader, times(1)).tryFileSystem(eq(URI.create(locations[1])), eq(ordinal));
        verify(loader, times(1)).tryHttpResource(eq(URI.create(locations[2])), eq(ordinal));
    }

    @Test
    void testMultipleLocationsMixedValidity() {
        loader.setFailOnMissingFile(false);
        String[] locations = new String[] { "classpath:app.yaml", "file:/tmp/missing.properties", "ftp://example.com/unknown" };
        int ordinal = 1600;
        List<ConfigSource> result = loader.loadConfigSources(locations, ordinal);
        assertEquals(2, result.size(), "Only the classpath and fallback results should be present");
        verify(loader, times(1)).tryClassPath(eq(URI.create(locations[0])), eq(ordinal), any(ClassLoader.class));
        verify(loader, times(1)).tryFileSystem(eq(URI.create(locations[1])), eq(ordinal));
        verify(loader, times(1)).fallbackToUnknownProtocol(eq(URI.create(locations[2])), eq(ordinal), any(ClassLoader.class));
    }
}

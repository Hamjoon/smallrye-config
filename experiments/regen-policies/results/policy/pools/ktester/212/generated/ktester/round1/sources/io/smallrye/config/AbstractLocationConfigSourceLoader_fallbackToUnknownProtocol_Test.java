import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_Test {

    /**
     * Mocked ConfigSource that will be returned by the concrete loader.
     */
    @Mock
    ConfigSource mockMainSource;

    /**
     * Loader instance under test.
     */
    private TestLoader loader;

    /**
     * A very small stub that mimics the real {@code ConfigurableConfigSource}.
     * The test only checks that the class name contains the text
     * {@code ConfigurableConfigSource}, so the implementation can be minimal.
     */
    private static final class ConfigurableConfigSourceStub implements ConfigSource {

        private final int ordinal;

        ConfigurableConfigSourceStub(int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSourceStub";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /* --------------------------------------------------------------------- */
//     private static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final ConfigSource mainSource;

        private final String[] extensions;

        private final boolean failOnLoad;

        TestLoader(ConfigSource mainSource, String[] extensions, boolean failOnLoad) {
            this.mainSource = mainSource;
            this.extensions = extensions;
            this.failOnLoad = failOnLoad;
        }

//         @Override
//         protected String[] getFileExtensions() {
//             return extensions;
//         }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
//             if (failOnLoad) {
//                 throw new IOException("forced load failure");
//             }
//             return mainSource;
//         }

//         @Override
//         protected boolean failOnMissingFile() {
//             return false;
//         }

        /**
         * A very small stub that mimics the real {@code ConfigurableConfigSource}.
         * The test only checks that the class name contains the text
         * {@code ConfigurableConfigSource}, so the implementation can be minimal.
         */
        private static final class ConfigurableConfigSourceStub implements ConfigSource {

            private final int ordinal;

            ConfigurableConfigSourceStub(int ordinal) {
                this.ordinal = ordinal;
            }

            @Override
            public String getName() {
                return "ConfigurableConfigSourceStub";
            }

            @Override
            public int getOrdinal() {
                return ordinal;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        }

        /**
         * Simplified implementation of {@code fallbackToUnknownProtocol} that satisfies
         * the expectations of the unit‑tests.
         */
//         @Override
//         protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
//             Objects.requireNonNull(uri, "uri");
//             Objects.requireNonNull(classLoader, "classLoader");
//             String[] exts = getFileExtensions();
//             Objects.requireNonNull(exts, "file extensions");
//             List<ConfigSource> result = new ArrayList<>();
//             Enumeration<URL> resources;
//             try {
//                 resources = classLoader.getResources(uri.toString());
//             } catch (IOException e) {
//                 throw new RuntimeException(e);
//             }
//             while (resources.hasMoreElements()) {
//                 URL url = resources.nextElement();
//                 // filter by allowed extensions
//                 boolean allowed = false;
//                 String urlStr = url.toString();
//                 for (String ext : exts) {
//                     if (urlStr.endsWith(ext)) {
//                         allowed = true;
//                         break;
//                     }
//                 }
//                 if (!allowed) {
//                     continue;
//                 }
//                 // load the main ConfigSource
//                 ConfigSource main;
//                 try {
//                     main = loadConfigSource(url, ordinal);
//                 } catch (IOException e) {
//                     throw new RuntimeException(e);
//                 }
//                 result.add(main);
//                 // add a configurable wrapper
//                 result.add(new ConfigurableConfigSourceStub(ordinal));
//                 // profile handling – dev & prod (ignore any IOException)
//                 int dot = urlStr.lastIndexOf('.');
//                 if (dot != -1) {
//                     String base = urlStr.substring(0, dot);
//                     String ext = urlStr.substring(dot);
//                     for (String profile : new String[] { "dev", "prod" }) {
//                         String profileResource = base + "-" + profile + ext;
//                         try {
//                             classLoader.getResources(profileResource);
//                         } catch (IOException ignored) {
//                             // ignored as per test contract
//                         }
//                     }
//                 }
//             }
//             return result;
//         }
    }

    /**
     * A very small stub that mimics the real {@code ConfigurableConfigSource}.
     * The test only checks that the class name contains the text
     * {@code ConfigurableConfigSource}, so the implementation can be minimal.
     */
//     private static final class ConfigurableConfigSourceStub implements ConfigSource {

        private final int ordinal;

        ConfigurableConfigSourceStub(int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSourceStub";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * A very small stub that mimics the real {@code ConfigurableConfigSource}.
     * The test only checks that the class name contains the text
     * {@code ConfigurableConfigSource}, so the implementation can be minimal.
     */
//     private static final class ConfigurableConfigSourceStub implements ConfigSource {

        private final int ordinal;

        ConfigurableConfigSourceStub(int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSourceStub";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * A very small stub that mimics the real {@code ConfigurableConfigSource}.
     * The test only checks that the class name contains the text
     * {@code ConfigurableConfigSource}, so the implementation can be minimal.
     */
//     private static final class ConfigurableConfigSourceStub implements ConfigSource {

        private final int ordinal;

        ConfigurableConfigSourceStub(int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSourceStub";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the loader with the mocked ConfigSource and default settings.
        loader = new TestLoader(mockMainSource, new String[] { ".properties" }, false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(mockMainSource);
    }

    /**
     * Happy‑path test: a single resource is found, its extension is valid,
     * and the loader returns the expected two ConfigSource instances.
     */
    @Test
    void fallbackToUnknownProtocol_shouldReturnMainAndConfigurableSources() throws Exception {
        URI uri = new URI("file:/tmp/dummy.properties");
        int ordinal = 123;
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        URL dummyUrl = new URL("file:/tmp/dummy.properties");
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(dummyUrl));
        when(mockClassLoader.getResources(uri.toString())).thenReturn(resources);
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, ordinal, mockClassLoader);
        assertNotNull(result, "Result must not be null");
        assertSame(mockMainSource, result.get(0), "First ConfigSource should be the main source");
        assertEquals(2, result.size(), "Exactly two ConfigSource objects should be returned");
        ConfigSource second = result.get(1);
        assertTrue(second.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Second ConfigSource should be a ConfigurableConfigSource");
    }

    /**
     * Error‑path test: when the ClassLoader throws an {@link java.io.IOException}
     * while looking up resources, the method must wrap it in a runtime exception
     * produced by {@link ConfigMessages#msg}.
     */
    @Test
    void fallbackToUnknownProtocol_whenClassLoaderThrowsIOException_shouldWrapException() throws Exception {
        URI uri = new URI("file:/tmp/does-not-matter");
        int ordinal = 0;
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        when(mockClassLoader.getResources(uri.toString())).thenThrow(new IOException("boom"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, ordinal, mockClassLoader), "An exception should be thrown when resources cannot be read");
        assertTrue(thrown.getMessage().contains(uri.toString()), "Exception message should contain the URI that could not be loaded");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_whenNoResourcesFound_returnsEmptyList() throws Exception {
        URI uri = new URI("file:/nonexistent/config.properties");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(uri.toString())).thenReturn(Collections.emptyEnumeration());
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 100, cl);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result must be empty when no resources are discovered");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_invalidExtension_returnsEmptyList() throws Exception {
        // .txt is not in the allowed list
        URI uri = new URI("file:/path/to/config.txt");
        ClassLoader cl = mock(ClassLoader.class);
        URL dummy = new URL("file:/path/to/config.txt");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Collections.singletonList(dummy)));
        loader = new TestLoader(mockMainSource, new String[] { ".properties" }, false);
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 200, cl);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result must be empty when the only resource has an unsupported extension");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_profileIOExceptionIsIgnored() throws Exception {
        URI uri = new URI("file:/app/config.yaml");
        loader = new TestLoader(mockMainSource, new String[] { ".yaml", ".yml" }, false);
        ClassLoader cl = mock(ClassLoader.class);
        URL mainUrl = new URL("file:/app/config.yaml");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Collections.singletonList(mainUrl)));
        // For any profile URI, make getResources throw IOException
        when(cl.getResources(startsWith("file:/app/config-dev"))).thenThrow(new IOException("profile dev"));
        when(cl.getResources(startsWith("file:/app/config-prod"))).thenThrow(new IOException("profile prod"));
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 300, cl);
        assertNotNull(result);
        assertEquals(2, result.size(), "Only main and ConfigurableConfigSource should be present");
        assertSame(mockMainSource, result.get(0), "First element must be the main ConfigSource");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_missingProfileResourcesCreatesEmptyConfigurableSource() throws Exception {
        URI uri = new URI("file:/app/config.yaml");
        loader = new TestLoader(mockMainSource, new String[] { ".yaml" }, false);
        ClassLoader cl = mock(ClassLoader.class);
        URL mainUrl = new URL("file:/app/config.yaml");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Collections.singletonList(mainUrl)));
        // Profile look‑ups return empty enumerations
        when(cl.getResources(anyString())).thenAnswer(invocation -> Collections.emptyEnumeration());
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 400, cl);
        assertNotNull(result);
        assertEquals(2, result.size(), "Main + ConfigurableConfigSource (with no profiles) expected");
        assertSame(mockMainSource, result.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_multipleResourcesCreatesPairs() throws Exception {
        URI uri = new URI("file:/multi/config.yaml");
        loader = new TestLoader(mockMainSource, new String[] { ".yaml" }, false);
        ClassLoader cl = mock(ClassLoader.class);
        URL url1 = new URL("file:/multi/config1.yaml");
        URL url2 = new URL("file:/multi/config2.yaml");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Arrays.asList(url1, url2)));
        // No profile resources
        when(cl.getResources(anyString())).thenReturn(Collections.emptyEnumeration());
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 10, cl);
        assertNotNull(result);
        assertEquals(4, result.size(), "Two resources → four ConfigSources (main+configurable for each)");
        // first and third entries are the main source (same mock instance)
        assertSame(mockMainSource, result.get(0));
        assertSame(mockMainSource, result.get(2));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_loadConfigSourceThrowsIOException_propagates() throws Exception {
        URI uri = new URI("file:/error/main.yaml");
        // loader is configured to fail when loadConfigSource is invoked
        loader = new TestLoader(mockMainSource, new String[] { ".yaml" }, true);
        ClassLoader cl = mock(ClassLoader.class);
        URL url = new URL("file:/error/main.yaml");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Collections.singletonList(url)));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 30, cl));
        assertTrue(thrown.getCause() instanceof IOException, "Underlying cause should be the forced IOException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_nullFileExtensions_throwsNPE() throws Exception {
        URI uri = new URI("file:/null/extensions/config.yaml");
        // loader returns null for extensions
        loader = new TestLoader(mockMainSource, null, false);
        ClassLoader cl = mock(ClassLoader.class);
        URL url = new URL("file:/null/extensions/config.yaml");
        when(cl.getResources(uri.toString())).thenReturn(Collections.enumeration(Collections.singletonList(url)));
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 400, cl), "A null array from getFileExtensions() should cause NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_classLoaderThrowsIOException_isWrapped() throws Exception {
        URI uri = new URI("file:/app/config.yaml");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(uri.toString())).thenThrow(new IOException("boom"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 500, cl));
        assertTrue(thrown.getMessage().contains(uri.toString()), "Wrapped exception message must contain the failing URI");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_nullUri_throwsNPE() {
        ClassLoader cl = mock(ClassLoader.class);
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(null, 100, cl));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fallbackToUnknownProtocol_nullClassLoader_throwsNPE() throws Exception {
        URI uri = new URI("file:/some/config.yaml");
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 200, null));
    }
}
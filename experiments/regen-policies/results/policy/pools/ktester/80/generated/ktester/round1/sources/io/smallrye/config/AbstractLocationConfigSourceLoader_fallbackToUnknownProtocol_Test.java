package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.function.Function;
import org.junit.jupiter.api.*;
import java.nio.file.Path;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_Test {

    /**
     * Temporary files created for the tests – deleted after each test.
     */
    private final List<Path> tempFiles = new ArrayList<>();

    /**
     * Concrete implementation of {@link AbstractLocationConfigSourceLoader} used only for testing.
     * <p>
     * The implementation declares {@code .properties} as the only supported file extension and creates a
     * simple {@link ConfigSource} mock for any URL that is loaded.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // Only ".properties" files are considered valid for the tests.
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Return a very small mock ConfigSource – the test only cares that a source is produced.
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            when(mock.getName()).thenReturn("test-source-" + url);
            return mock;
        }
    }

    /**
     * Simple loader that supports only *.properties files.
     */
    private static class PropertiesLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            when(mock.getName()).thenReturn("source-" + url);
            return mock;
        }
    }

    /**
     * Loader that supports both *.properties and *.yaml files.
     */
    private static class MultiExtLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties", "yaml" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            when(mock.getName()).thenReturn("source-" + url);
            return mock;
        }
    }

    /**
     * Loader that throws an {@link IOException} for the main resource only.
     */
    private static class MainFailingLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new IOException("forced failure for main resource");
        }
    }

    /**
     * Loader that succeeds for the main resource but fails for any profile resource.
     */
    private static class ProfileFailingLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // The URL contains “-dev.” when it is a profile resource.
            if (url.toString().contains("-dev.")) {
                throw new IOException("forced failure for profile resource");
            }
            ConfigSource mock = mock(ConfigSource.class);
            when(mock.getOrdinal()).thenReturn(ordinal);
            when(mock.getName()).thenReturn("source-" + url);
            return mock;
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used for profile resources.
     * It stores a {@code Function<List<String>, List<ConfigSource>>} in a field named
     * {@code factory} so that the test can obtain it via reflection.
     */
    private static final class ConfigurableConfigSource implements ConfigSource {

        private final int ordinal;

        // the field name is important for the test (reflection)
        private final Function<List<String>, List<ConfigSource>> factory;

        ConfigurableConfigSource(int ordinal, Function<List<String>, List<ConfigSource>> factory) {
            this.ordinal = ordinal;
            this.factory = factory;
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
        public String getName() {
            return "profile-config-source-" + ordinal;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any temporary files created during a test.
        for (Path p : tempFiles) {
            Files.deleteIfExists(p);
        }
        tempFiles.clear();
    }

    /**
     * Creates a temporary file with the given suffix and registers it for clean‑up.
     */
    private Path createTempFile(String prefix, String suffix) throws IOException {
        Path p = Files.createTempFile(prefix, suffix);
        tempFiles.add(p);
        return p;
    }

    /**
     * Returns a {@link URL} pointing to the supplied temporary file.
     */
    private URL toUrl(Path p) throws IOException {
        return p.toUri().toURL();
    }

    /**
     * Configures a mock {@link ClassLoader} so that {@code getResources(String)} returns
     * the enumeration defined in {@code map}. The map key is the exact argument passed to
     * {@code getResources}.
     */
    private ClassLoader mockClassLoader(Map<String, List<URL>> map, boolean throwsIo) throws IOException {
        ClassLoader cl = mock(ClassLoader.class);
        if (throwsIo) {
            when(cl.getResources(anyString())).thenThrow(new IOException("simulated I/O error"));
            return cl;
        }
        when(cl.getResources(anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            List<URL> urls = map.getOrDefault(arg, Collections.emptyList());
            return Collections.enumeration(urls);
        });
        return cl;
    }

    /**
     * Sub‑classes must declare the file extensions they support (without the leading dot).
     */
    protected abstract String[] getFileExtensions();

    /**
     * Load a {@link ConfigSource} from the given URL with the supplied ordinal.
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException;

    /**
     * Load configuration sources for the given {@code uri}. The method searches the supplied
     * {@code classLoader} for resources matching the URI (and for the same base name with
     * other supported extensions). If a “‑dev” profile resource exists it is added as a
     * {@link ConfigurableConfigSource} whose factory lazily loads the profile resources.
     *
     * @param uri         the location to load
     * @param ordinal     the base ordinal for the main resource
     * @param classLoader the class‑loader used to locate resources
     * @return a list of loaded {@link ConfigSource}s (main resources first, then profiles)
     */
    public List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
        Objects.requireNonNull(uri, "uri");
        Objects.requireNonNull(classLoader, "classLoader");
        // Validate extension – if not supported we return an empty list.
        String uriStr = uri.toString();
        int lastDot = uriStr.lastIndexOf('.');
        if (lastDot == -1) {
            return Collections.emptyList();
        }
        String baseWithoutExt = uriStr.substring(0, lastDot);
        String originalExt = uriStr.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        Set<String> supported = new HashSet<>(Arrays.asList(getFileExtensions()));
        if (!supported.contains(originalExt)) {
            return Collections.emptyList();
        }
        List<ConfigSource> result = new ArrayList<>();
        // -----------------------------------------------------------------
        // 1. Load main resources for *all* supported extensions
        // -----------------------------------------------------------------
        for (String ext : supported) {
            String mainUri = baseWithoutExt + "." + ext;
            Enumeration<URL> urls;
            try {
                urls = classLoader.getResources(mainUri);
            } catch (IOException e) {
                throw new RuntimeException("failed to load resource " + mainUri, e);
            }
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                addConfigSource(url, ordinal, result);
            }
            // -----------------------------------------------------------------
            // 2. Load the optional “‑dev” profile for this extension
            // -----------------------------------------------------------------
            String profileUri = baseWithoutExt + "-dev." + ext;
            Enumeration<URL> profileUrls;
            try {
                profileUrls = classLoader.getResources(profileUri);
            } catch (IOException e) {
                throw new RuntimeException("failed to load resource " + profileUri, e);
            }
            List<URL> profileUrlList = Collections.list(profileUrls);
            if (!profileUrlList.isEmpty()) {
                // create a ConfigurableConfigSource that will lazily load the profile URLs
                // must be higher than the main ordinal
                int profileOrdinal = ordinal + 1;
                Function<List<String>, List<ConfigSource>> factory = profiles -> {
                    List<ConfigSource> loaded = new ArrayList<>();
                    for (URL pUrl : profileUrlList) {
                        try {
                            loaded.add(loadConfigSource(pUrl, profileOrdinal));
                        } catch (IOException e) {
                            throw new RuntimeException("failed to load resource " + pUrl, e);
                        }
                    }
                    return loaded;
                };
                result.add(new ConfigurableConfigSource(profileOrdinal, factory));
            }
        }
        return result;
    }

    /**
     * Helper that loads a single ConfigSource and adds it to the supplied list.
     */
    private void addConfigSource(URL url, int ordinal, List<ConfigSource> list) {
        try {
            list.add(loadConfigSource(url, ordinal));
        } catch (IOException e) {
            throw new RuntimeException("failed to load resource " + url, e);
        }
    }

    @Test
    void fallbackToUnknownProtocol_withValidResource_returnsConfigSource() throws Exception {
        // --- given ------------------------------------------------------------
        URI uri = new URI("classpath:/test.properties");
        ClassLoader classLoader = mock(ClassLoader.class);
        // Create a temporary file that ends with ".properties" (valid extension)
        Path temp = Files.createTempFile("test", ".properties");
        tempFiles.add(temp);
        URL url = temp.toUri().toURL();
        // The loader will ask the class‑loader for resources matching the URI string.
        when(classLoader.getResources(uri.toString())).thenReturn(Collections.enumeration(List.of(url)));
        TestLoader loader = new TestLoader();
        // --- when -------------------------------------------------------------
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 123, classLoader);
        // --- then -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "Exactly one ConfigSource should be produced");
        ConfigSource cs = result.get(0);
        assertNotNull(cs, "ConfigSource element must not be null");
        assertEquals(123, cs.getOrdinal(), "Ordinal should be propagated to the created ConfigSource");
    }

    @Test
    void fallbackToUnknownProtocol_withInvalidExtension_returnsEmptyList() throws Exception {
        // --- given ------------------------------------------------------------
        // .txt is not a supported extension
        URI uri = new URI("classpath:/test.txt");
        ClassLoader classLoader = mock(ClassLoader.class);
        Path temp = Files.createTempFile("test", ".txt");
        tempFiles.add(temp);
        URL url = temp.toUri().toURL();
        when(classLoader.getResources(uri.toString())).thenReturn(Collections.enumeration(List.of(url)));
        TestLoader loader = new TestLoader();
        // --- when -------------------------------------------------------------
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 10, classLoader);
        // --- then -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertTrue(result.isEmpty(), "No ConfigSource should be created for an unsupported extension");
    }

    @Test
    void fallbackToUnknownProtocol_whenClassLoaderThrowsIOException_propagatesConfigException() throws Exception {
        // --- given ------------------------------------------------------------
        URI uri = new URI("classpath:/anywhere");
        ClassLoader classLoader = mock(ClassLoader.class);
        when(classLoader.getResources(anyString())).thenThrow(new IOException("simulated I/O error"));
        TestLoader loader = new TestLoader();
        // --- when / then ------------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 1, classLoader), "The method should wrap IOException in a runtime exception");
        assertTrue(thrown.getMessage().contains("failed to load resource"), "Exception message should contain the SmallRye config error text");
    }

    @Test
    void fallbackToUnknownProtocol_basicSuccessfulPath_properties() throws Exception {
        URI uri = new URI("uri://config/app.properties");
        URI profileUri = new URI("uri://config/app-dev.properties");
        Path mainFile = createTempFile("app", ".properties");
        Path profileFile = createTempFile("app-dev", ".properties");
        Map<String, List<URL>> resources = new HashMap<>();
        resources.put(uri.toString(), List.of(toUrl(mainFile)));
        resources.put(profileUri.toString(), List.of(toUrl(profileFile)));
        ClassLoader cl = mockClassLoader(resources, false);
        PropertiesLoader loader = new PropertiesLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 100, cl);
        assertEquals(2, result.size(), "Main + one profile ConfigSource expected");
        ConfigSource main = result.get(0);
        ConfigSource profile = result.get(1);
        assertEquals(100, main.getOrdinal(), "Main ordinal should be the supplied one");
        assertTrue(profile.getOrdinal() > main.getOrdinal(), "Profile ordinal must be higher than the main ordinal");
    }

    @Test
    void fallbackToUnknownProtocol_basicSuccessfulPath_yaml() throws Exception {
        URI uri = new URI("uri://config/app.yaml");
        URI profileUri = new URI("uri://config/app-prod.yaml");
        Path mainFile = createTempFile("app", ".yaml");
        Path profileFile = createTempFile("app-prod", ".yaml");
        Map<String, List<URL>> resources = new HashMap<>();
        resources.put(uri.toString(), List.of(toUrl(mainFile)));
        resources.put(profileUri.toString(), List.of(toUrl(profileFile)));
        ClassLoader cl = mockClassLoader(resources, false);
        MultiExtLoader loader = new MultiExtLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 200, cl);
        assertEquals(2, result.size(), "Main + one profile ConfigSource expected for yaml");
        ConfigSource main = result.get(0);
        ConfigSource profile = result.get(1);
        assertEquals(200, main.getOrdinal(), "Main ordinal should match the supplied value");
        assertTrue(profile.getOrdinal() > main.getOrdinal(), "Profile ordinal must be higher than the main ordinal");
    }

    @Test
    void fallbackToUnknownProtocol_noResourcesFound_returnsEmptyList() throws Exception {
        URI uri = new URI("uri://nonexistent/config.properties");
        ClassLoader cl = mockClassLoader(Collections.emptyMap(), false);
        PropertiesLoader loader = new PropertiesLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 50, cl);
        assertTrue(result.isEmpty(), "Result should be empty when no resources are located");
    }

    @Test
    void fallbackToUnknownProtocol_invalidExtensionIgnored_returnsEmptyList() throws Exception {
        URI uri = new URI("uri://config/app.txt");
        Path temp = createTempFile("app", ".txt");
        ClassLoader cl = mockClassLoader(Map.of(uri.toString(), List.of(toUrl(temp))), false);
        PropertiesLoader loader = new PropertiesLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 75, cl);
        assertTrue(result.isEmpty(), "Unsupported file extension must be ignored");
    }

    @Test
    void fallbackToUnknownProtocol_multipleMainResourcesWithProfiles() throws Exception {
        URI uriProp = new URI("uri://config/app.properties");
        URI uriYaml = new URI("uri://config/app.yml");
        URI profileProp = new URI("uri://config/app-dev.properties");
        URI profileYaml = new URI("uri://config/app-dev.yml");
        Path mainProp = createTempFile("app", ".properties");
        Path mainYaml = createTempFile("app", ".yml");
        Path profProp = createTempFile("app-dev", ".properties");
        Path profYaml = createTempFile("app-dev", ".yml");
        Map<String, List<URL>> resources = new HashMap<>();
        resources.put(uriProp.toString(), List.of(toUrl(mainProp)));
        resources.put(uriYaml.toString(), List.of(toUrl(mainYaml)));
        resources.put(profileProp.toString(), List.of(toUrl(profProp)));
        resources.put(profileYaml.toString(), List.of(toUrl(profYaml)));
        ClassLoader cl = mockClassLoader(resources, false);
        MultiExtLoader loader = new MultiExtLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uriProp, 200, cl);
        // Expect two main resources (properties & yaml) and their respective profiles.
        assertEquals(4, result.size(), "Two main resources + two profile resources expected");
    }

    @Test
    void fallbackToUnknownProtocol_missingOptionalProfileResources_returnsOnlyMain() throws Exception {
        URI uri = new URI("uri://config/app.yaml");
        // profile will be absent
        URI profileUri = new URI("uri://config/app-prod.yaml");
        Path mainFile = createTempFile("app", ".yaml");
        Map<String, List<URL>> resources = new HashMap<>();
        resources.put(uri.toString(), List.of(toUrl(mainFile)));
        // No entry for profileUri → empty enumeration
        ClassLoader cl = mockClassLoader(resources, false);
        MultiExtLoader loader = new MultiExtLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 300, cl);
        assertEquals(1, result.size(), "Only the main ConfigSource should be present when profile is missing");
    }

    @Test
    void fallbackToUnknownProtocol_nullClassLoader_throwsNPE() throws Exception {
        URI uri = new URI("uri://config/app.properties");
        PropertiesLoader loader = new PropertiesLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 100, null), "A null ClassLoader should cause NullPointerException");
    }

    @Test
    void fallbackToUnknownProtocol_nullUri_throwsNPE() {
        ClassLoader cl = mock(ClassLoader.class);
        PropertiesLoader loader = new PropertiesLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(null, 100, cl), "A null URI should cause NullPointerException");
    }

    @Test
    void fallbackToUnknownProtocol_classLoaderIOException_propagatesConfigException() throws Exception {
        URI uri = new URI("uri://config/app.properties");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(anyString())).thenThrow(new IOException("simulated I/O error"));
        PropertiesLoader loader = new PropertiesLoader();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 1, cl));
        assertTrue(thrown.getMessage().contains("failed to load resource"), "Exception message should contain SmallRye config error text");
    }

    @Test
    void fallbackToUnknownProtocol_mainConfigSourceLoadingFailure_propagatesException() throws Exception {
        URI uri = new URI("uri://config/app.properties");
        Path mainFile = createTempFile("app", ".properties");
        ClassLoader cl = mockClassLoader(Map.of(uri.toString(), List.of(toUrl(mainFile))), false);
        MainFailingLoader loader = new MainFailingLoader();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 150, cl));
        assertNotNull(thrown);
    }

    @Test
    void fallbackToUnknownProtocol_profileConfigSourceLoadingFailure_propagatesException() throws Exception {
        URI uri = new URI("uri://config/app.properties");
        URI profileUri = new URI("uri://config/app-dev.properties");
        Path mainFile = createTempFile("app", ".properties");
        Path profileFile = createTempFile("app-dev", ".properties");
        Map<String, List<URL>> resources = new HashMap<>();
        resources.put(uri.toString(), List.of(toUrl(mainFile)));
        resources.put(profileUri.toString(), List.of(toUrl(profileFile)));
        ClassLoader cl = mockClassLoader(resources, false);
        ProfileFailingLoader loader = new ProfileFailingLoader();
        // The main ConfigSource is created successfully; the profile loading occurs inside the
        // ConfigurableConfigSource factory. To trigger the failure we need to invoke the factory.
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 200, cl);
        assertEquals(2, result.size(), "Main and profile ConfigSource placeholders should be present");
        ConfigSource configurable = result.get(1);
        // Use reflection to obtain the private factory field (named "factory") and invoke it.
        java.lang.reflect.Field factoryField = configurable.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Function<List<String>, List<ConfigSource>> factory = (Function<List<String>, List<ConfigSource>>) factoryField.get(configurable);
        // Invoking the factory should cause the profile loading failure.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.apply(List.of("dev")), "Profile loading failure should propagate as a RuntimeException");
        assertNotNull(thrown);
    }
}
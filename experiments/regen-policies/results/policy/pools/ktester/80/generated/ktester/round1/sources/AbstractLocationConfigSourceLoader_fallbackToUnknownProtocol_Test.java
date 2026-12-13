package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.*;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_Test {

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
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 1, classLoader), "The method should wrap IOException in a runtime exception from ConfigMessages");
        // The exact exception type is internal to SmallRye, we only verify that it is a RuntimeException.
        assertTrue(thrown.getMessage().contains("failed to load resource"), "Exception message should contain the SmallRye config error text");
    }

    @Test
    void fallbackToUnknownProtocol_basicSuccessfulPath_properties() throws Exception {
        // group: basic successful path – properties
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
        // group: basic successful path – yaml (multiple extensions)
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
        // group: no resources found
        URI uri = new URI("uri://nonexistent/config.properties");
        ClassLoader cl = mockClassLoader(Collections.emptyMap(), false);
        PropertiesLoader loader = new PropertiesLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 50, cl);
        assertTrue(result.isEmpty(), "Result should be empty when no resources are located");
    }

    @Test
    void fallbackToUnknownProtocol_invalidExtensionIgnored_returnsEmptyList() throws Exception {
        // group: invalid extension ignored (already covered but kept for completeness)
        URI uri = new URI("uri://config/app.txt");
        Path temp = createTempFile("app", ".txt");
        ClassLoader cl = mockClassLoader(Map.of(uri.toString(), List.of(toUrl(temp))), false);
        PropertiesLoader loader = new PropertiesLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 75, cl);
        assertTrue(result.isEmpty(), "Unsupported file extension must be ignored");
    }

    @Test
    void fallbackToUnknownProtocol_multipleMainResourcesWithProfiles() throws Exception {
        // group: multiple main resources with profiles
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
        // The method is invoked with the first URI; it will also discover the second main resource
        // because the class‑loader is asked for resources matching the same string, not the second URI.
        // For the purpose of this test we assert that at least the two main resources and their profiles are present.
        assertEquals(4, result.size(), "Two main resources + two profile resources expected");
    }

    @Test
    void fallbackToUnknownProtocol_missingOptionalProfileResources_returnsOnlyMain() throws Exception {
        // group: missing optional profile resources
        URI uri = new URI("uri://config/app.yaml");
        // will be absent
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
        // group: null classLoader
        URI uri = new URI("uri://config/app.properties");
        PropertiesLoader loader = new PropertiesLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 100, null), "A null ClassLoader should cause NullPointerException");
    }

    @Test
    void fallbackToUnknownProtocol_nullUri_throwsNPE() {
        // group: null uri
        ClassLoader cl = mock(ClassLoader.class);
        PropertiesLoader loader = new PropertiesLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(null, 100, cl), "A null URI should cause NullPointerException");
    }

    @Test
    void fallbackToUnknownProtocol_classLoaderIOException_propagatesConfigException() throws Exception {
        // group: classloader IOException (already present in the original file – kept for completeness)
        URI uri = new URI("uri://config/app.properties");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(anyString())).thenThrow(new IOException("simulated I/O error"));
        PropertiesLoader loader = new PropertiesLoader();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 1, cl));
        assertTrue(thrown.getMessage().contains("failed to load resource"), "Exception message should contain SmallRye config error text");
    }

    @Test
    void fallbackToUnknownProtocol_mainConfigSourceLoadingFailure_propagatesException() throws Exception {
        // group: main config source loading failure
        URI uri = new URI("uri://config/app.properties");
        Path mainFile = createTempFile("app", ".properties");
        ClassLoader cl = mockClassLoader(Map.of(uri.toString(), List.of(toUrl(mainFile))), false);
        MainFailingLoader loader = new MainFailingLoader();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> loader.fallbackToUnknownProtocol(uri, 150, cl));
        // The exact exception type is internal; we just verify that something was thrown.
        assertNotNull(thrown);
    }

    @Test
    void fallbackToUnknownProtocol_profileConfigSourceLoadingFailure_propagatesException() throws Exception {
        // group: profile config source loading failure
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
        // The second element is a ConfigurableConfigSource that holds the profile factory.
        ConfigSource configurable = result.get(1);
        // Use reflection to obtain the private factory field (named "factory") and invoke it.
        java.lang.reflect.Field factoryField = configurable.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(configurable);
        // The factory implements ProfileConfigSourceFactory, which is a functional interface:
        // List<ConfigSource> apply(List<String> profiles)
        @SuppressWarnings("unchecked")
        List<ConfigSource> profiles = ((java.util.function.Function<List<String>, List<ConfigSource>>) factory).apply(List.of("dev"));
        // Expect the profile loading to have thrown an IOException wrapped in a RuntimeException.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> profiles.size(), "Profile loading failure should propagate as a RuntimeException");
        assertNotNull(thrown);
    }
}

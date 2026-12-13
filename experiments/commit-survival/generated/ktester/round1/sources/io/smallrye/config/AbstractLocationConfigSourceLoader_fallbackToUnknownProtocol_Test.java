package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// import org.eclipse.microprofile.config.spi.ConfigException;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_fallbackToUnknownProtocol_Test {

    /**
     * Base loader used for the majority of test cases – supports only ".properties".
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            ConfigSource cs = mock(ConfigSource.class);
            when(cs.getOrdinal()).thenReturn(ordinal);
            return cs;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }
    }

    /**
     * Loader that supports both ".yaml" and ".properties".
     */
    static class TestLoaderYaml extends TestLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "yaml", "properties" };
        }
    }

    /**
     * Loader that deliberately throws an unchecked exception from loadConfigSource.
     */
    static class TestLoaderThrowing extends TestLoader {

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            throw new IllegalStateException("boom from loadConfigSource");
        }
    }

    /**
     * Loader that returns {@code null} from loadConfigSource (to trigger NPE later).
     */
    static class TestLoaderNullSource extends TestLoader {

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // simulate broken addConfigSource implementation
            return null;
        }
    }

    /**
     * Loader whose {@code getFileExtensions()} returns {@code null}.
     */
    static class TestLoaderNullExtensions extends TestLoader {

        @Override
        protected String[] getFileExtensions() {
            return null;
        }
    }

    private static Enumeration<URL> enumeration(URL... urls) {
        return Collections.enumeration(List.of(urls));
    }

    /**
     * Creates a mock {@link ClassLoader} that returns the supplied mapping
     *  from the argument of {@code getResources(String)} to an {@code Enumeration<URL>}.
     */
    private static ClassLoader mockClassLoaderWithMapping(java.util.Map<String, Enumeration<URL>> map) throws IOException {
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Enumeration<URL> e = map.get(key);
            return e != null ? e : Collections.emptyEnumeration();
        });
        return cl;
    }

    /**
     * Verify that a single class‑path resource with a supported extension is loaded and wrapped
     * into a {@link ConfigurableConfigSource}. No profile resources are present, so the returned
     * list should contain exactly one element.
     */
    @Test
    void fallbackLoadsSingleResourceWithoutProfiles() throws Exception {
        // Arrange
        URI uri = new URI("classpath:/test.properties");
        int ordinal = 100;
        ClassLoader classLoader = mock(ClassLoader.class);
        URL resourceUrl = new URL("file:/some/path/test.properties");
        Enumeration<URL> resources = Collections.enumeration(List.of(resourceUrl));
        when(classLoader.getResources(uri.toString())).thenReturn(resources);
        TestLoader loader = new TestLoader();
        // Act
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, ordinal, classLoader);
        // Assert
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "Exactly one ConfigSource should be returned");
        ConfigSource cs = result.get(0);
        assertTrue(cs instanceof ConfigurableConfigSource, "Returned ConfigSource should be an instance of ConfigurableConfigSource");
    }

    /**
     * Verify that an {@link IOException} raised while locating resources is translated into the
     * expected {@link ConfigException} produced by {@link ConfigMessages#msg}.
     */
    @Test
    void fallbackPropagatesIOExceptionAsConfigException() throws Exception {
        // Arrange
        URI uri = new URI("classpath:/missing.properties");
        ClassLoader classLoader = mock(ClassLoader.class);
        when(classLoader.getResources(uri.toString())).thenThrow(new IOException("boom"));
        TestLoader loader = new TestLoader();
        // Act & Assert
        ConfigException thrown = assertThrows(ConfigException.class, () -> loader.fallbackToUnknownProtocol(uri, 0, classLoader), "IOException should be wrapped in ConfigException");
        assertTrue(thrown.getMessage().contains("missing.properties"), "Exception message should contain the problematic URI");
    }

    // -----------------------------------------------------------------
    @Test
    void noResourcesFound_returnsEmptyList() throws Exception {
        URI uri = URI.create("classpath:/nonexistent.cfg");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), Collections.emptyEnumeration()));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 100, cl);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result must be empty when no resources are found");
    }

    // -----------------------------------------------------------------
    @Test
    void invalidFileExtension_isIgnored() throws Exception {
        URI uri = URI.create("classpath:/config.invalid");
        URL badUrl = new URL("file:/tmp/config.invalid");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(badUrl)));
        // only "properties" is accepted
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 200, cl);
        assertTrue(result.isEmpty(), "Resources with unsupported extensions must be ignored");
    }

    // -----------------------------------------------------------------
    @Test
    void validResourceWithoutProfiles_returnsConfigurableSource() throws Exception {
        URI uri = URI.create("classpath:/app.properties");
        URL mainUrl = new URL("file:/tmp/app.properties");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(mainUrl)));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 300, cl);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource, "The returned ConfigSource must be a ConfigurableConfigSource");
    }

    // -----------------------------------------------------------------
    @Test
    void validResourceWithProfiles_loadsProfileSources() throws Exception {
        // main resource
        URI uri = URI.create("classpath:/service.yaml");
        URL mainUrl = new URL("file:/tmp/service.yaml");
        // profile resources (dev & prod)
        URL devUrl = new URL("file:/tmp/service-dev.yaml");
        URL prodUrl = new URL("file:/tmp/service-prod.yaml");
        // Build the mapping that the mocked ClassLoader will use.
        java.util.Map<String, Enumeration<URL>> map = new java.util.HashMap<>();
        map.put(uri.toString(), enumeration(mainUrl));
        map.put("classpath:/service-dev.yaml", enumeration(devUrl));
        map.put("classpath:/service-prod.yaml", enumeration(prodUrl));
        ClassLoader cl = mockClassLoaderWithMapping(map);
        // Spy the loader so we can verify how many times loadConfigSource is called.
        TestLoaderYaml loader = spy(new TestLoaderYaml());
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 400, cl);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource, "Result must be a ConfigurableConfigSource");
        // main + 2 profiles = 3 invocations of loadConfigSource
        verify(loader, times(3)).loadConfigSource(any(URL.class), anyInt());
    }

    // -----------------------------------------------------------------
    @Test
    void ioExceptionDuringMainResources_isWrappedInConfigException() throws Exception {
        URI uri = URI.create("classpath:/broken.cfg");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(uri.toString())).thenThrow(new IOException("boom"));
        TestLoader loader = new TestLoader();
        ConfigException ex = assertThrows(ConfigException.class, () -> loader.fallbackToUnknownProtocol(uri, 500, cl));
        assertTrue(ex.getMessage().contains("broken.cfg"));
    }

    // -----------------------------------------------------------------
    @Test
    void ioExceptionDuringProfileLookup_isIgnored() throws Exception {
        URI uri = URI.create("classpath:/app.properties");
        URL mainUrl = new URL("file:/tmp/app.properties");
        URL devUrl = new URL("file:/tmp/app-dev.properties");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(uri.toString())).thenReturn(enumeration(mainUrl));
        when(cl.getResources("classpath:/app-dev.properties")).thenThrow(new IOException("profile lookup failed"));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 600, cl);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource);
    }

    // -----------------------------------------------------------------
    @Test
    void multipleValidResources_eachIsWrapped() throws Exception {
        URI uri = URI.create("classpath:/common.properties");
        URL a = new URL("file:/tmp/a.properties");
        URL b = new URL("file:/tmp/b.properties");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(a, b)));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 10, cl);
        assertEquals(2, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource);
        assertTrue(result.get(1) instanceof ConfigurableConfigSource);
    }

    // -----------------------------------------------------------------
    @Test
    void mixedValidAndInvalidExtensions_filtersCorrectly() throws Exception {
        URI uri = URI.create("classpath:/mixed.cfg");
        URL yaml = new URL("file:/tmp/valid.yaml");
        URL txt = new URL("file:/tmp/invalid.txt");
        URL prop = new URL("file:/tmp/alsoValid.properties");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(yaml, txt, prop)));
        // accepts yaml & properties
        TestLoaderYaml loader = new TestLoaderYaml();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 20, cl);
        assertEquals(2, result.size());
        // both should be ConfigurableConfigSource instances
        result.forEach(cs -> assertTrue(cs instanceof ConfigurableConfigSource));
    }

    // -----------------------------------------------------------------
    @Test
    void duplicateResourceUrls_areBothProcessed() throws Exception {
        URI uri = URI.create("classpath:/duplicate.cfg");
        URL dup = new URL("file:/tmp/dup.properties");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(dup, dup)));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 30, cl);
        assertEquals(2, result.size());
        result.forEach(cs -> assertTrue(cs instanceof ConfigurableConfigSource));
    }

    // -----------------------------------------------------------------
    @Test
    void ordinalEdgeCases_areHandledCorrectly() throws Exception {
        // negative ordinal
        URI negUri = URI.create("classpath:/edge.properties");
        URL negUrl = new URL("file:/tmp/edge.properties");
        ClassLoader clNeg = mockClassLoaderWithMapping(java.util.Map.of(negUri.toString(), enumeration(negUrl)));
        TestLoader loaderNeg = new TestLoader();
        List<ConfigSource> negResult = loaderNeg.fallbackToUnknownProtocol(negUri, -1, clNeg);
        assertEquals(1, negResult.size());
        ConfigSource negCs = negResult.get(0);
        assertEquals(-1, ((ConfigurableConfigSource) negCs).getOrdinal(), "Main ConfigSource ordinal must match the supplied negative value");
        // max int ordinal
        URI maxUri = URI.create("classpath:/maxint.properties");
        URL maxUrl = new URL("file:/tmp/maxint.properties");
        ClassLoader clMax = mockClassLoaderWithMapping(java.util.Map.of(maxUri.toString(), enumeration(maxUrl)));
        TestLoader loaderMax = new TestLoader();
        List<ConfigSource> maxResult = loaderMax.fallbackToUnknownProtocol(maxUri, Integer.MAX_VALUE, clMax);
        assertEquals(1, maxResult.size());
        ConfigSource maxCs = maxResult.get(0);
        assertEquals(Integer.MAX_VALUE, ((ConfigurableConfigSource) maxCs).getOrdinal(), "Main ConfigSource ordinal must be Integer.MAX_VALUE");
    }

    // -----------------------------------------------------------------
    @Test
    void nullUri_throwsNullPointerException() throws Exception {
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Collections.emptyMap());
        TestLoader loader = new TestLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(null, 0, cl));
    }

    // -----------------------------------------------------------------
    @Test
    void nullClassLoader_throwsNullPointerException() throws Exception {
        URI uri = URI.create("classpath:/some.cfg");
        TestLoader loader = new TestLoader();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 0, null));
    }

    // -----------------------------------------------------------------
    @Test
    void urlWithQueryParameters_isAccepted() throws Exception {
        URI uri = URI.create("classpath:/query.cfg");
        URL url = new URL("file:/tmp/config.properties?env=dev");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(url)));
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 50, cl);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource);
    }

    // -----------------------------------------------------------------
    @Test
    void caseInsensitiveExtension_isAccepted() throws Exception {
        URI uri = URI.create("classpath:/case.cfg");
        URL url = new URL("file:/tmp/UpperCase.YAML");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(url)));
        // supports yaml (case‑insensitive)
        TestLoaderYaml loader = new TestLoaderYaml();
        List<ConfigSource> result = loader.fallbackToUnknownProtocol(uri, 60, cl);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof ConfigurableConfigSource);
    }

    // -----------------------------------------------------------------
    @Test
    void uncheckedExceptionFromAddConfigSource_isPropagated() throws Exception {
        URI uri = URI.create("classpath:/throws.cfg");
        URL url = new URL("file:/tmp/throws.cfg");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(url)));
        TestLoaderThrowing loader = new TestLoaderThrowing();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> loader.fallbackToUnknownProtocol(uri, 100, cl));
        assertEquals("boom from loadConfigSource", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void nullMainConfigSource_causesNullPointerException() throws Exception {
        URI uri = URI.create("classpath:/nullsource.cfg");
        URL url = new URL("file:/tmp/nullsource.cfg");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(url)));
        TestLoaderNullSource loader = new TestLoaderNullSource();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 200, cl));
    }

    // -----------------------------------------------------------------
    @Test
    void nullFileExtensionsArray_causesNullPointerException() throws Exception {
        URI uri = URI.create("classpath:/noextensions.cfg");
        URL url = new URL("file:/tmp/noextensions.cfg");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(uri.toString(), enumeration(url)));
        TestLoaderNullExtensions loader = new TestLoaderNullExtensions();
        assertThrows(NullPointerException.class, () -> loader.fallbackToUnknownProtocol(uri, 300, cl));
    }

    // -----------------------------------------------------------------
    @Test
    void uncheckedExceptionFromClassLoader_isPropagated() throws Exception {
        URI uri = URI.create("classpath:/security.cfg");
        ClassLoader cl = mock(ClassLoader.class);
        when(cl.getResources(uri.toString())).thenThrow(new SecurityException("no access"));
        TestLoader loader = new TestLoader();
        assertThrows(SecurityException.class, () -> loader.fallbackToUnknownProtocol(uri, 400, cl));
    }

    // -----------------------------------------------------------------
    @Test
    void exceptionFromAddProfileName_isPropagated() throws Exception {
        // Provide a malformed URI that will cause an internal URISyntaxException when the
        // loader builds the profile URI.
        URI malformed = new URI("classpath:/bad profile.cfg");
        URL mainUrl = new URL("file:/tmp/badprofile.cfg");
        ClassLoader cl = mockClassLoaderWithMapping(java.util.Map.of(malformed.toString(), enumeration(mainUrl)));
        TestLoader loader = new TestLoader();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> loader.fallbackToUnknownProtocol(malformed, 500, cl));
        assertTrue(ex.getMessage().contains("bad profile"));
    }
}
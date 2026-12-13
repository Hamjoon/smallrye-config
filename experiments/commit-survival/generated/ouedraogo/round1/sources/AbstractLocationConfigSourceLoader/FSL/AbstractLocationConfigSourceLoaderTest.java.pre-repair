package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final URL url;
        private final int ordinal;

        DummyConfigSource(URL url, int ordinal) {
            this.url = url;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return url.toString();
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
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete loader used for the tests. It loads only {@code .properties} files.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final boolean failOnMissing;

        TestLoader() {
            this(false);
        }

        TestLoader(boolean failOnMissing) {
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // No real IO is performed – just wrap the URL.
            return new DummyConfigSource(url, ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    /**
     * Custom {@link ClassLoader} that returns a predefined {@link URL} for a given resource name.
     */
    private static class SingleResourceClassLoader extends ClassLoader {
        private final String resourceName;
        private final URL resourceUrl;

        SingleResourceClassLoader(String resourceName, URL resourceUrl) {
            this.resourceName = resourceName;
            this.resourceUrl = resourceUrl;
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            if (name.equals(resourceName)) {
                return Collections.enumeration(Collections.singletonList(resourceUrl));
            }
            return Collections.emptyEnumeration();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the private helper methods                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValidExtensionMatches() throws Exception {
        TestLoader loader = new TestLoader();
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(loader, "application.properties"));
        assertFalse((Boolean) m.invoke(loader, "application.txt"));
    }

    @Test
    public void testValidExtensionWhenNoExtensionsConfigured() throws Exception {
        // Loader that returns an empty extension array
        TestLoader loader = new TestLoader() {
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }
        };
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(loader, "any.file"));
        assertTrue((Boolean) m.invoke(loader, "noextension"));
    }

    @Test
    public void testAddProfileNameWithExtension() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        URI base = new URI("file:/tmp/app.properties");
        URI profileUri = (URI) m.invoke(null, base, "dev", "properties");
        assertEquals("file:/tmp/app-dev.properties", profileUri.toString());
    }

    @Test
    public void testAddProfileNameWithoutExtension() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        URI base = new URI("file:/tmp/app");
        URI profileUri = (URI) m.invoke(null, base, "test", "properties");
        assertEquals("file:/tmp/app-test", profileUri.toString());
    }

    @Test
    public void testAddProfileNameForJarScheme() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        URI jarBase = new URI("jar:file:/tmp/app.jar!/config.properties");
        URI profileUri = (URI) m.invoke(null, jarBase, "prod", "properties");
        assertTrue(profileUri.toString().startsWith("jar:file:/tmp/app.jar!/config-prod.properties"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for public loadConfigSources overloads                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLoadConfigSourcesWithNullLocationReturnsEmpty() {
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testLoadConfigSourcesWithEmptyArrayReturnsEmpty() {
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.loadConfigSources(new String[0], 100);
        assertTrue(result.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadConfigSourcesUnsupportedSchemeThrows() {
        TestLoader loader = new TestLoader();
        loader.loadConfigSources(new String[] { "ftp://example.com/config.properties" }, 100);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for file‑system handling                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTryFileSystemLoadsRegularFile() throws Exception {
        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.tryFileSystem(tempFile.toUri(), 200);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(200, cs.getOrdinal());
        assertEquals(tempFile.toUri().toURL().toString(), cs.getName());
    }

    @Test
    public void testTryFileSystemLoadsDirectoryFilteringByExtension() throws Exception {
        Path dir = Files.createTempDirectory("dirTest");
        dir.toFile().deleteOnExit();

        // matching file
        Path matching = Files.createFile(dir.resolve("match.properties"));
        // non‑matching file
        Path nonMatching = Files.createFile(dir.resolve("ignore.txt"));
        matching.toFile().deleteOnExit();
        nonMatching.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.tryFileSystem(dir.toUri(), 300);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(300, cs.getOrdinal());
        assertEquals(matching.toUri().toURL().toString(), cs.getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTryFileSystemMissingFileWithFailOnMissingThrows() throws Exception {
        Path missing = Paths.get("nonexistent-" + UUID.randomUUID() + ".properties");
        TestLoader loader = new TestLoader(true); // failOnMissingFile = true
        loader.tryFileSystem(missing.toUri(), 400);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for class‑path fallback handling                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFallbackToUnknownProtocolLoadsResourceFromClassLoader() throws Exception {
        // Create a temporary file that will act as the resource.
        Path tempFile = Files.createTempFile("fallback", ".properties");
        tempFile.toFile().deleteOnExit();
        URL resourceUrl = tempFile.toUri().toURL();

        // The resource name used for class‑loader lookup includes the scheme.
        String resourceName = "unknown:/myconfig.properties";

        // Custom class loader that returns the file URL when this name is requested.
        ClassLoader cl = new SingleResourceClassLoader(resourceName, resourceUrl);

        // Build a URI with an unknown scheme to trigger fallback.
        URI unknownUri = new URI("unknown:/myconfig.properties");

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.tryClassPath(unknownUri, 500, cl);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(resourceUrl.toString(), cs.getName());
        assertEquals(500, cs.getOrdinal());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for HTTP handling (treated as generic URL)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTryHttpResourceAddsMainAndProfileConfigSources() throws Exception {
        // Use a well‑formed HTTP URI with a supported extension.
        URI httpUri = new URI("http://localhost/config.properties");

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 600);

        // Main source + the ConfigurableConfigSource that supplies profiles.
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        assertEquals(600, main.getOrdinal());
        assertEquals(httpUri.toURL().toString(), main.getName());

        // The second entry must be a ConfigurableConfigSource (type from the library).
        assertTrue(sources.get(1).getClass().getSimpleName().contains("Configurable"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for profile handling via tryProfiles                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTryProfilesCreatesConfigurableSource() throws Exception {
        URI baseUri = new URI("http://example.com/app.properties");
        TestLoader loader = new TestLoader();

        // Create a dummy main source using the loader's private method.
        java.lang.reflect.Method addMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addConfigSource", URI.class, int.class, List.class);
        addMethod.setAccessible(true);
        List<ConfigSource> dummyList = new ArrayList<>();
        ConfigSource main = (ConfigSource) addMethod.invoke(loader, baseUri, 700, dummyList);

        List<ConfigSource> result = loader.tryProfiles(baseUri, main);
        assertEquals(1, result.size());

        // The returned source must be a ConfigurableConfigSource.
        ConfigSource configurable = result.get(0);
        assertTrue(configurable.getClass().getSimpleName().contains("Configurable"));
    }
}

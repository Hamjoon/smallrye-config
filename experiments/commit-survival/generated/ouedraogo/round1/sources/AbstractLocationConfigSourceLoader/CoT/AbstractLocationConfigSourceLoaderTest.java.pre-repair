package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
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
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete loader used for the tests. It loads only {@code *.properties} files
     * (unless overridden) and returns a {@link SimpleConfigSource}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final boolean failOnMissing;

        TestLoader(String[] extensions, boolean failOnMissing) {
            this.extensions = extensions;
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // No real I/O needed – simply wrap the URL string.
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    /** -----------------------------------------------------------------------
     *  PUBLIC METHODS LIST (extracted from the class)
     *  -----------------------------------------------------------------------
     *  protected boolean failOnMissingFile()
     *  protected abstract String[] getFileExtensions()
     *  protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException
     *  protected List<ConfigSource> loadConfigSources(String location, int ordinal)
     *  protected List<ConfigSource> loadConfigSources(String location, int ordinal, ClassLoader classLoader)
     *  protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal)
     *  protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader)
     *  protected List<ConfigSource> tryFileSystem(URI uri, int ordinal)
     *  protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader classLoader)
     *  protected List<ConfigSource> tryJar(URI uri, int ordinal)
     *  protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader)
     *  protected List<ConfigSource> tryHttpResource(URI uri, int ordinal)
     *  protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource)
     * ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ----------------------------------------------------------------------- */

    @Test
    public void testLoadConfigSources_nullLocation_returnsEmptyList() {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testLoadConfigSources_emptyArray_returnsEmptyList() {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources(new String[]{}, 100);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testLoadConfigSources_fileExists_loadsConfigSource() throws IOException {
        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources(new String[]{tempFile.toUri().toString()}, 200);
        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(tempFile.toUri().toString(), cs.getName());
        assertEquals(200, cs.getOrdinal());
    }

    @Test
    public void testLoadConfigSources_directoryLoadsOnlyValidExtensions() throws IOException {
        Path tempDir = Files.createTempDirectory("configDir");
        tempDir.toFile().deleteOnExit();

        // Valid file
        Path valid = Files.createFile(tempDir.resolve("valid.properties"));
        // Invalid file (different extension)
        Path invalid = Files.createFile(tempDir.resolve("ignore.txt"));
        valid.toFile().deleteOnExit();
        invalid.toFile().deleteOnExit();

        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources(new String[]{tempDir.toUri().toString()}, 300);
        assertEquals(1, result.size());
        assertEquals(valid.toUri().toString(), result.get(0).getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadConfigSources_unsupportedScheme_throws() {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        loader.loadConfigSources(new String[]{"ftp://example.com/config.properties"}, 400);
    }

    @Test
    public void testFailOnMissingFile_true_throwsWhenFileMissing() {
        TestLoader loader = new TestLoader(new String[]{"properties"}, true);
        String missingPath = Paths.get("nonexistent-" + UUID.randomUUID() + ".properties").toUri().toString();

        try {
            loader.loadConfigSources(new String[]{missingPath}, 500);
            fail("Expected IllegalArgumentException due to missing file");
        } catch (IllegalArgumentException e) {
            // Expected – message contains the missing URI
            assertTrue(e.getMessage().contains("nonexistent"));
        }
    }

    /** -----------------------------------------------------------------------
     *  EDGE CASES & EXCEPTION HANDLING
     * ----------------------------------------------------------------------- */

    @Test
    public void testValidExtension_noExtensionsConfigured_allTrue() throws Exception {
        TestLoader loader = new TestLoader(new String[]{}, false);
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("validExtension", String.class);
        method.setAccessible(true);

        assertTrue((Boolean) method.invoke(loader, "anyfile.txt"));
        assertTrue((Boolean) method.invoke(loader, "another.file"));
    }

    @Test
    public void testAddProfileName_fileScheme() throws Exception {
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod(
                "addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        URI original = new URI("file:/config.properties");
        URI result = (URI) method.invoke(null, original, "dev", "properties");
        assertEquals("file:/config-dev.properties", result.toString());
    }

    @Test
    public void testAddProfileName_jarScheme() throws Exception {
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod(
                "addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        URI original = new URI("jar:file:/my.jar!/config.properties");
        URI result = (URI) method.invoke(null, original, "prod", "properties");
        // Expected format: jar:file:/my.jar!/config-prod.properties
        assertEquals("jar:file:/my.jar!/config-prod.properties", result.toString());
    }

    @Test
    public void testFallbackToUnknownProtocol_noResources_returnsEmpty() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        Method fallbackMethod = AbstractLocationConfigSourceLoader.class.getDeclaredMethod(
                "fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
        fallbackMethod.setAccessible(true);

        URI unknown = new URI("unknown:/nonexistent.resource");
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) fallbackMethod.invoke(loader, unknown, 600,
                Thread.currentThread().getContextClassLoader());

        assertTrue(result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  PRIVATE HELPER METHOD ACCESS (via reflection)
     * ----------------------------------------------------------------------- */

    @Test
    public void testValidExtension_pathBased() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties", "yml"}, false);
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("validExtension", String.class);
        method.setAccessible(true);

        assertTrue((Boolean) method.invoke(loader, "app.properties"));
        assertTrue((Boolean) method.invoke(loader, "settings.yml"));
        assertFalse((Boolean) method.invoke(loader, "ignore.txt"));
    }

    /** -----------------------------------------------------------------------
     *  INTERNAL BEHAVIOUR - tryFileSystem on non‑existent file with failOnMissingFile = false
     * ----------------------------------------------------------------------- */
    @Test
    public void testTryFileSystem_missingFile_noExceptionWhenFailOff() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        Method tryFs = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFs.setAccessible(true);

        Path missing = Paths.get("missing-" + UUID.randomUUID() + ".properties");
        URI uri = missing.toUri();

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryFs.invoke(loader, uri, 700);
        assertTrue(result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  INTERNAL BEHAVIOUR - tryFileSystem on directory with mixed extensions
     * ----------------------------------------------------------------------- */
    @Test
    public void testTryFileSystem_directoryMixedExtensions() throws Exception {
        Path dir = Files.createTempDirectory("mixedDir");
        Path p1 = Files.createFile(dir.resolve("a.properties"));
        Path p2 = Files.createFile(dir.resolve("b.yml"));
        Path p3 = Files.createFile(dir.resolve("c.txt"));
        dir.toFile().deleteOnExit();
        p1.toFile().deleteOnExit();
        p2.toFile().deleteOnExit();
        p3.toFile().deleteOnExit();

        TestLoader loader = new TestLoader(new String[]{"properties", "yml"}, false);
        Method tryFs = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFs.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryFs.invoke(loader, dir.toUri(), 800);
        // Expect two config sources (a.properties and b.yml)
        assertEquals(2, result.size());
        List<String> names = new ArrayList<>();
        for (ConfigSource cs : result) {
            names.add(cs.getName());
        }
        assertTrue(names.contains(p1.toUri().toString()));
        assertTrue(names.contains(p2.toUri().toString()));
    }

    /** -----------------------------------------------------------------------
     *  INTERNAL BEHAVIOUR - tryJar with malformed URL (illegal argument)
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testTryJar_malformedUri_throws() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        Method tryJar = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("tryJar", URI.class, int.class);
        tryJar.setAccessible(true);

        // Create a URI that cannot be turned into a URL (missing scheme specific part)
        URI badUri = new URI("jar:bad!://no-such");
        tryJar.invoke(loader, badUri, 900);
    }

    /** -----------------------------------------------------------------------
     *  INTERNAL BEHAVIOUR - tryHttpResource with unsupported extension
     * ----------------------------------------------------------------------- */
    @Test
    public void testTryHttpResource_invalidExtension_returnsEmpty() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        Method tryHttp = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("tryHttpResource", URI.class, int.class);
        tryHttp.setAccessible(true);

        URI httpUri = new URI("http://example.com/config.txt");
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryHttp.invoke(loader, httpUri, 1000);
        assertTrue(result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  INTERNAL BEHAVIOUR - tryHttpResource with valid extension
     * ----------------------------------------------------------------------- */
    @Test
    public void testTryHttpResource_validExtension_createsMainAndProfileSources() throws Exception {
        // The HTTP path handling ultimately delegates to addConfigSource which does not perform real I/O.
        // Therefore we can verify that the main source is present and that a profile wrapper is added.
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        Method tryHttp = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("tryHttpResource", URI.class, int.class);
        tryHttp.setAccessible(true);

        URI httpUri = new URI("http://example.com/app.properties");
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) tryHttp.invoke(loader, httpUri, 1100);
        // Expect 2 entries: the main ConfigSource and the ConfigurableConfigSource wrapper for profiles
        assertEquals(2, result.size());
        assertTrue(result.get(0).getName().contains("http://example.com/app.properties"));
        // The second entry is a ConfigurableConfigSource; we only check that it implements ConfigSource
        assertTrue(result.get(1) instanceof ConfigSource);
    }
}

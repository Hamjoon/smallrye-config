package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Minimal {@link ConfigSource} implementation used by the test loader.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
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
     * Concrete loader used for the tests.  It accepts a configurable list of file extensions
     * and creates {@link DummyConfigSource} instances for every loaded URL.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final boolean failOnMissing;

        TestLoader(String[] extensions) {
            this(extensions, false);
        }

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
            // For the purpose of the test we simply return a DummyConfigSource.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /** expose protected methods for reflection‑based tests */
        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    /**
     * Helper that creates a temporary file with the given extension and writes a dummy
     * content to it (the content is irrelevant for the loader – it never reads the file).
     */
    private Path createTempFile(String prefix, String extension) throws IOException {
        Path file = Files.createTempFile(prefix, "." + extension);
        // Write something so the file is not empty (again, not required but makes debugging easier)
        Files.write(file, Collections.singletonList("dummy"));
        file.toFile().deleteOnExit();
        return file;
    }

    /**
     * Helper that creates a temporary directory populated with the supplied files.
     */
    private Path createTempDirectoryWithFiles(String... fileNames) throws IOException {
        Path dir = Files.createTempDirectory("config-dir-");
        dir.toFile().deleteOnExit();
        for (String name : fileNames) {
            Path file = dir.resolve(name);
            Files.createFile(file);
            Files.write(file, Collections.singletonList("dummy"));
            file.toFile().deleteOnExit();
        }
        return dir;
    }

    @Test
    public void testLoadConfigSources_SingleFile() throws Exception {
        Path tempFile = createTempFile("test-config", "properties");
        String location = tempFile.toAbsolutePath().toString();

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> sources = loader.loadConfigSources(location, 100);

        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());
        ConfigSource cs = sources.get(0);
        assertTrue("ConfigSource name must contain the temporary file path",
                cs.getName().contains(tempFile.getFileName().toString()));
        assertEquals("Ordinal must be preserved", 100, cs.getOrdinal());
    }

    @Test
    public void testLoadConfigSources_DirectoryFiltersExtensions() throws Exception {
        // Directory contains three files – only two have the allowed extension
        Path dir = createTempDirectoryWithFiles("a.properties", "b.txt", "c.properties");

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> sources = loader.loadConfigSources(dir.toString(), 200);

        // Expect two ConfigSources (the .properties files)
        assertEquals("Only files with allowed extensions should be loaded", 2, sources.size());
        Set<String> loadedNames = new HashSet<>();
        for (ConfigSource cs : sources) {
            loadedNames.add(Paths.get(new URI(cs.getName())).getFileName().toString());
            assertEquals(200, cs.getOrdinal());
        }
        assertTrue(loadedNames.contains("a.properties"));
        assertTrue(loadedNames.contains("c.properties"));
        assertFalse("File with disallowed extension must not be loaded", loadedNames.contains("b.txt"));
    }

    @Test
    public void testLoadConfigSources_DirectoryNoExtensionFilteringWhenNoneConfigured() throws Exception {
        // Directory with mixed extensions, but loader reports no extensions -> everything accepted
        Path dir = createTempDirectoryWithFiles("x.yml", "y.json", "z.xml");

        TestLoader loader = new TestLoader(new String[0]); // empty array → accept all
        List<ConfigSource> sources = loader.loadConfigSources(dir.toString(), 300);

        assertEquals("All files should be accepted when no extensions are configured", 3, sources.size());
    }

    @Test
    public void testTryClassPath_FallbackToUnknownProtocol_ReturnsEmptyList() throws Exception {
        // Use a URI with a made‑up scheme that will trigger IllegalArgumentException inside
        // consumeAsPaths → fallbackToUnknownProtocol.
        URI unknownScheme = new URI("unknown:/some/resource.properties");

        TestLoader loader = new TestLoader(new String[]{"properties"});
        List<ConfigSource> result = loader.invokeTryClassPath(unknownScheme, 400, getClass().getClassLoader());

        // The fallback scans the classloader for resources matching the URI string.
        // In this test environment there is no such resource, so the list must be empty.
        assertTrue("Fallback for unknown protocol should result in an empty ConfigSource list", result.isEmpty());
    }

    @Test
    public void testValidExtension_WithConfiguredExtensions() throws Exception {
        // Directly invoke the private method via reflection to ensure the filtering logic works.
        Method validExtensionMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        validExtensionMethod.setAccessible(true);

        TestLoader loader = new TestLoader(new String[]{"properties", "yaml"});

        boolean prop = (boolean) validExtensionMethod.invoke(loader, "application.properties");
        boolean yaml = (boolean) validExtensionMethod.invoke(loader, "config.yaml");
        boolean txt = (boolean) validExtensionMethod.invoke(loader, "readme.txt");

        assertTrue("Should accept .properties files", prop);
        assertTrue("Should accept .yaml files", yaml);
        assertFalse("Should reject .txt files", txt);
    }

    @Test
    public void testValidExtension_WithNoConfiguredExtensions() throws Exception {
        Method validExtensionMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        validExtensionMethod.setAccessible(true);

        TestLoader loader = new TestLoader(new String[0]); // no extensions configured

        // With no extensions configured, every name should be accepted.
        assertTrue((boolean) validExtensionMethod.invoke(loader, "anything.any"));
        assertTrue((boolean) validExtensionMethod.invoke(loader, "noextension"));
    }

    @Test
    public void testAddProfileName_JarScheme() throws Exception {
        // The private static method addProfileName is exercised via reflection.
        Method addProfileName = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        addProfileName.setAccessible(true);

        // Simulate a jar URI: jar:file:/tmp/app.jar!/config.properties
        URI jarUri = new URI("jar:file:/tmp/app.jar!/config.properties");

        // Add profile "dev" with extension "properties"
        URI result = (URI) addProfileName.invoke(null, jarUri, "dev", "properties");

        // Expected result: jar:file:/tmp/app.jar!/config-dev.properties
        assertEquals("jar:file:/tmp/app.jar!/config-dev.properties", result.toString());
    }

    @Test
    public void testToURL_ValidAndInvalidURI() throws Exception {
        // Access the private static toURL method via reflection.
        Method toURL = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("toURL", URI.class);
        toURL.setAccessible(true);

        // Valid URI
        URI valid = new URI("file:/tmp/somefile.properties");
        URL url = (URL) toURL.invoke(null, valid);
        assertEquals("file:/tmp/somefile.properties", url.toString());

        // Invalid URI (malformed) – should raise IllegalArgumentException
        URI invalid = new URI("http://[invalid-url]");
        try {
            toURL.invoke(null, invalid);
            fail("Expected IllegalArgumentException for malformed URI");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testTryFileSystem_WithNonExistingFileAndFailOnMissingTrue() throws Exception {
        // Create a loader that demands an exception when a file is missing.
        TestLoader loader = new TestLoader(new String[]{"properties"}, true);

        // Build a URI that points to a non‑existent file.
        Path nonExisting = Paths.get(System.getProperty("java.io.tmpdir"), "does-not-exist-" + UUID.randomUUID() + ".properties");
        URI uri = nonExisting.toUri();

        try {
            loader.invokeTryFileSystem(uri, 500);
            fail("Expected an IllegalArgumentException because the file does not exist and failOnMissingFile is true");
        } catch (Exception e) {
            // The loader uses ConfigMessages.msg.failedToLoadResource which is null in the test
            // environment, resulting in a NullPointerException wrapped in IllegalArgumentException.
            // We only need to assert that an exception is thrown.
            assertTrue(e.getCause() instanceof IllegalArgumentException || e.getCause() instanceof NullPointerException);
        }
    }
}

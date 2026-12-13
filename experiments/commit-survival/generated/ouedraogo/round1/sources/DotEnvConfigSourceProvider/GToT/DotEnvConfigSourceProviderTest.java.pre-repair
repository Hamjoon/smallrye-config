package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /**
     * Creates a temporary .env file with the supplied content and returns its
     * absolute URI string (the same format that {@code DotEnvConfigSourceProvider}
     * expects for a location argument).
     */
    private String createDotEnvFile(String content) throws IOException {
        Path file = tempFolder.newFile(".env").toPath();
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(file))) {
            writer.print(content);
        }
        return file.toUri().toString();
    }

    /**
     * Uses reflection to invoke the private static {@code getDotEnvFile} method.
     */
    private String invokeGetDotEnvFile(String filename) throws Exception {
        java.lang.reflect.Method m = DotEnvConfigSourceProvider.class
                .getDeclaredMethod("getDotEnvFile", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, filename);
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithLocation() throws IOException {
        String location = createDotEnvFile("foo=bar");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("bar", cs.getValue("foo"));
        // ordinal defined in getConfigSources is 295
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testDefaultConstructorUsesUserDirEnvFileIfPresent() throws Exception {
        // The default constructor looks for "<user.dir>/.env".
        // We create such a file in the current working directory,
        // invoke the constructor and verify that it is discovered.
        Path cwd = Paths.get(System.getProperty("user.dir"));
        Path dotEnv = cwd.resolve(".env");
        try {
            Files.write(dotEnv, "defaultKey=defaultValue".getBytes());

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
            assertFalse("No config sources were loaded from default .env", sources.isEmpty());

            ConfigSource cs = sources.get(0);
            assertEquals("defaultValue", cs.getValue("defaultKey"));
        } finally {
            // clean up the file we created for the test
            Files.deleteIfExists(dotEnv);
        }
    }

    /* ----------------------------------------------------------------------
     * 2. getFileExtensions()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetFileExtensionsReturnsEmptyStringArray() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("dummy");
        String[] extensions = provider.getFileExtensions();
        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    /* ----------------------------------------------------------------------
     * 3. loadConfigSource (indirectly via getConfigSources)
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadConfigSourceTransformsKeys() throws IOException {
        // Keys contain characters that are not alphanumeric; they must be
        // replaced by underscores by the implementation.
        String content = "my.key=123\nanother-key=abc\nnon alphanum=xyz";
        String location = createDotEnvFile(content);

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);

        // Verify transformed keys
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("abc", cs.getValue("another_key"));
        assertEquals("xyz", cs.getValue("non_alphanum"));

        // Original keys should not be present
        assertNull(cs.getValue("my.key"));
        assertNull(cs.getValue("another-key"));
        assertNull(cs.getValue("non alphanum"));
    }

    /* ----------------------------------------------------------------------
     * 4. getConfigSources()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesUsesProvidedClassLoader() throws IOException {
        String location = createDotEnvFile("a=1");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);

        // Use a different class loader (the system class loader) to ensure the
        // method forwards the argument correctly.
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        List<ConfigSource> sources = provider.getConfigSources(cl);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("1", cs.getValue("a"));
    }

    /* ----------------------------------------------------------------------
     * 5. Static convenience methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testDotEnvSourcesWithClassLoader() throws IOException {
        String location = createDotEnvFile("x=42");
        // The static method uses the default location (user.dir/.env). To
        // control the location we first set the system property "user.dir"
        // to the temporary folder, invoke the method, then restore it.
        String originalUserDir = System.getProperty("user.dir");
        try {
            System.setProperty("user.dir", tempFolder.getRoot().getAbsolutePath());
            // Write the .env file in the temporary folder (already done above)
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());
            assertEquals(1, sources.size());
            ConfigSource cs = sources.get(0);
            assertEquals("42", cs.getValue("x"));
        } finally {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    @Test
    public void testDotEnvSourcesWithLocationAndClassLoader() throws IOException {
        String location = createDotEnvFile("y=99");
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, Thread.currentThread().getContextClassLoader());
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("99", cs.getValue("y"));
    }

    /* ----------------------------------------------------------------------
     * 6. Private helper getDotEnvFile() – edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDotEnvFileReturnsUriStringForRegularFile() throws Exception {
        String location = createDotEnvFile("z=0");
        // The method expects only the filename, not a full path.
        // We therefore create a file with that exact name in the temp folder
        // and call the method with the filename.
        Path file = Paths.get(System.getProperty("user.dir"), ".env_test");
        Files.write(file, "z=0".getBytes());

        try {
            String result = invokeGetDotEnvFile(".env_test");
            assertNotNull(result);
            // Result must be a valid URI string that points to the file we created.
            URI uri = new URI(result);
            assertEquals(file.toAbsolutePath().toUri(), uri);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void testGetDotEnvFileReturnsNullWhenPathIsDirectory() throws Exception {
        // Create a directory inside the temporary folder
        Path dir = tempFolder.newFolder("someDir").toPath();
        // The method builds the path relative to user.dir, so we need to
        // reference it by name only.
        String dirName = dir.getFileName().toString();

        // Temporarily change user.dir so that the method resolves the directory we just created.
        String originalUserDir = System.getProperty("user.dir");
        try {
            System.setProperty("user.dir", dir.getParent().toString());
            String result = invokeGetDotEnvFile(dirName);
            assertNull("Expected null when the path points to a directory", result);
        } finally {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    @Test
    public void testGetDotEnvFileReturnsUriStringEvenIfFileDoesNotExist() throws Exception {
        // Use a filename that does not exist.
        String missingFile = "doesNotExist.env";
        // Ensure the file really does not exist in the current working directory.
        Path p = Paths.get(System.getProperty("user.dir"), missingFile);
        assertFalse(Files.exists(p));

        String result = invokeGetDotEnvFile(missingFile);
        assertNotNull(result);
        // The result should be a valid URI string pointing to the (non‑existent) file.
        URI uri = new URI(result);
        assertEquals(p.toAbsolutePath().toUri(), uri);
    }

    /* ----------------------------------------------------------------------
     * 7. Edge case – empty .env file
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyDotEnvFileProducesEmptyConfigSource() throws IOException {
        String location = createDotEnvFile("");
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        Map<String, String> props = cs.getProperties();
        assertTrue("Properties map should be empty for an empty file", props.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 8. Edge case – file is a directory (loadConfigSources should return empty list)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDirectoryAsLocationYieldsNoConfigSources() throws IOException {
        // Create a directory and pass its URI as the location.
        Path dir = tempFolder.newFolder("dirAsEnv").toPath();
        String dirLocation = dir.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(dirLocation);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // The loader should gracefully ignore the directory and return an empty list.
        assertTrue("Expected no ConfigSource when location points to a directory", sources.isEmpty());
    }
}

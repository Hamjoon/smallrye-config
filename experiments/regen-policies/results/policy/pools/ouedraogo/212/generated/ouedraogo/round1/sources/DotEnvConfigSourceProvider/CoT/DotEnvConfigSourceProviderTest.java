package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProviderTest {

    private String originalUserDir;
    private Path tempDir;
    private Path envFile;

    @Before
    public void setUp() throws IOException {
        // Preserve original user.dir
        originalUserDir = System.getProperty("user.dir");

        // Create a temporary directory that will act as the working directory
        tempDir = Files.createTempDirectory("dotenv-test-");
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

        // Create a temporary .env file with a couple of entries
        envFile = Files.createFile(tempDir.resolve(".env"));
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("FOO=bar\n");
            writer.write("BAZ=qux\n");
        }
    }

    @After
    public void tearDown() throws IOException {
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);

        // Cleanup temporary files
        Files.deleteIfExists(envFile);
        Files.deleteIfExists(tempDir);
    }

    /**
     * Helper to create a provider with a custom location.
     */
    private DotEnvConfigSourceProvider providerFor(Path location) {
        return new DotEnvConfigSourceProvider(location.toUri().toString());
    }

    // -------------------------------------------------------------------------
    // 1. Basic tests for public constructors and getConfigSources()
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorLoadsDotEnvFromUserDir() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull("Config sources list must not be null", sources);
        assertEquals("Exactly one ConfigSource is expected", 1, sources.size());

        ConfigSource cs = sources.get(0);
        Map<String, String> props = cs.getProperties();

        assertThat(props, hasEntry("FOO", "bar"));
        assertThat(props, hasEntry("BAZ", "qux"));
        assertEquals("Ordinal must be the one supplied by provider (295)", 295, cs.getOrdinal());

        // Name must contain the URL of the .env file
        assertThat(cs.getName(), containsString(envFile.toUri().toString()));
    }

    @Test
    public void testConstructorWithCustomLocationLoadsProperties() throws IOException {
        // Create another temporary .env file in a sub‑directory
        Path subDir = Files.createDirectory(tempDir.resolve("sub"));
        Path customEnv = Files.createFile(subDir.resolve("custom.env"));
        try (BufferedWriter writer = Files.newBufferedWriter(customEnv)) {
            writer.write("HELLO=world\n");
        }

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(customEnv.toUri().toString());
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        Map<String, String> props = cs.getProperties();

        assertThat(props, hasEntry("HELLO", "world"));
        assertEquals(295, cs.getOrdinal());
        assertThat(cs.getName(), containsString(customEnv.toUri().toString()));
    }

    @Test
    public void testGetConfigSourcesWithNullLocationReturnsEmptyList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertTrue("When location is null, the provider should return an empty list", sources.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 2. Tests for static convenience methods
    // -------------------------------------------------------------------------

    @Test
    public void testStaticDotEnvSources_WithClassLoader() {
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertThat(cs.getProperties(), hasEntry("FOO", "bar"));
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testStaticDotEnvSources_WithLocationAndClassLoader() throws IOException {
        Path otherEnv = Files.createFile(tempDir.resolve("other.env"));
        try (BufferedWriter writer = Files.newBufferedWriter(otherEnv)) {
            writer.write("KEY=value\n");
        }

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(otherEnv.toUri().toString(),
                                                                               getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertThat(cs.getProperties(), hasEntry("KEY", "value"));
        assertEquals(295, cs.getOrdinal());
    }

    // -------------------------------------------------------------------------
    // 3. Protected method getFileExtensions()
    // -------------------------------------------------------------------------

    @Test
    public void testGetFileExtensionsReturnsArrayContainingEmptyString() throws Exception {
        // Use a subclass that exposes the protected method
        class TestableProvider extends DotEnvConfigSourceProvider {
            TestableProvider() { super(); }
            String[] exposeGetFileExtensions() { return getFileExtensions(); }
        }

        TestableProvider provider = new TestableProvider();
        String[] extensions = provider.exposeGetFileExtensions();

        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    // -------------------------------------------------------------------------
    // 4. Protected loadConfigSource() – exercised via reflection
    // -------------------------------------------------------------------------

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectName() throws Exception {
        // Build a URL that points to the temporary .env file
        URL envUrl = envFile.toUri().toURL();

        // Use a subclass to make the protected method accessible
        class TestableProvider extends DotEnvConfigSourceProvider {
            TestableProvider() { super(); }
            ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
                return loadConfigSource(url, ordinal);
            }
        }

        TestableProvider provider = new TestableProvider();
        ConfigSource cs = provider.exposeLoadConfigSource(envUrl, 123);

        assertNotNull(cs);
        assertEquals(123, cs.getOrdinal());
        assertThat(cs.getName(), containsString("[source=" + envUrl + "]"));
        // Verify that the map contains the expected entries from the .env file
        assertThat(cs.getProperties(), hasEntry("FOO", "bar"));
        assertThat(cs.getProperties(), hasEntry("BAZ", "qux"));
    }

    // -------------------------------------------------------------------------
    // 5. Edge case – .env path points to a directory (should be ignored)
    // -------------------------------------------------------------------------

    @Test
    public void testDotEnvPointsToDirectoryResultsInEmptyConfigSources() throws IOException {
        // Create a directory named ".env" (instead of a file)
        Path dirEnv = Files.createDirectory(tempDir.resolve(".env_dir"));
        // Simulate provider being constructed with that directory's URI
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(dirEnv.toUri().toString());

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        // According to getDotEnvFile logic a directory yields null location,
        // but we passed an explicit URI, the loader will treat it as a directory and should return empty.
        assertNotNull(sources);
        assertTrue("When the location points to a directory, no ConfigSource should be loaded", sources.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 6. Edge case – location points to a non‑existent file (should not throw)
    // -------------------------------------------------------------------------

    @Test
    public void testNonExistentFileLocationDoesNotThrowAndReturnsEmptyList() {
        String bogusUri = tempDir.resolve("nonexistent.env").toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(bogusUri);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertTrue("A missing file should result in an empty ConfigSource list, not an exception", sources.isEmpty());
    }
}

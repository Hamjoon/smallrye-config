package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProviderTest {

    private Path tempDir;
    private Path envFile;
    private String originalUserDir;

    @Before
    public void setUp() throws IOException {
        // Preserve original user.dir to restore later
        originalUserDir = System.getProperty("user.dir");
        tempDir = Files.createTempDirectory("dotenv-test");
        // Create a .env file with some sample properties
        envFile = Files.createFile(tempDir.resolve(".env"));
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("my.key=123\n");
            writer.write("another-key=456\n");
            writer.write("plain=plainvalue\n");
        }
        // Point the JVM to the temporary directory for tests that rely on user.dir
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
    }

    @After
    public void tearDown() throws IOException {
        // Restore original user.dir
        System.setProperty("user.dir", originalUserDir);
        // Delete temporary files
        Files.deleteIfExists(envFile);
        Files.deleteIfExists(tempDir);
    }

    /**
     * Helper to invoke protected/private methods via reflection.
     */
    private static Object invoke(Method method, Object instance, Object... args) throws Exception {
        method.setAccessible(true);
        return method.invoke(instance, args);
    }

    @Test
    public void testGetFileExtensionsReturnsEmptyStringExtension() throws Exception {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("dummy");
        Method m = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        String[] extensions = (String[]) invoke(m, provider);
        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    @Test
    public void testLoadConfigSourceTransformsKeysAndSetsOrdinal() throws Exception {
        // Build a URL to the temporary .env file
        URL envUrl = envFile.toUri().toURL();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("dummy");
        Method loadMethod = DotEnvConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        ConfigSource cs = (ConfigSource) invoke(loadMethod, provider, envUrl, 150);

        // Verify ordinal is honoured
        assertEquals(150, cs.getOrdinal());

        // Verify key transformation (non‑alphanumeric -> '_')
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("456", cs.getValue("another_key"));
        assertEquals("plainvalue", cs.getValue("plain"));

        // Verify name contains the source URL
        assertThat(cs.getName(), containsString("[source=" + envUrl + "]"));
    }

    @Test
    public void testGetConfigSourcesLoadsFromProvidedLocation() {
        // Build a location string that points to the temporary .env file
        String location = envFile.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        // Ordinal should be the constant used in getConfigSources (295)
        assertEquals(295, cs.getOrdinal());

        // Verify transformed keys are present
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("456", cs.getValue("another_key"));
        assertEquals("plainvalue", cs.getValue("plain"));

        // Verify name includes the original URL
        assertThat(cs.getName(), containsString("[source=" + envFile.toUri().toURL() + "]"));
    }

    @Test
    public void testStaticDotEnvSourcesDefaultUsesUserDir() {
        // The default constructor will resolve ".env" relative to System.getProperty("user.dir")
        // which we have set to the temporary directory containing the file.
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals(295, cs.getOrdinal());
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("456", cs.getValue("another_key"));
        assertEquals("plainvalue", cs.getValue("plain"));
    }

    @Test
    public void testStaticDotEnvSourcesWithCustomLocation() {
        String location = envFile.toUri().toString();
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals(295, cs.getOrdinal());
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("456", cs.getValue("another_key"));
        assertEquals("plainvalue", cs.getValue("plain"));
    }

    @Test
    public void testGetDotEnvFileReturnsUriForFileAndNullForDirectory() throws Exception {
        // File case – should return a non‑null URI string
        Method getDotEnvFile = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        getDotEnvFile.setAccessible(true);
        String fileResult = (String) getDotEnvFile.invoke(null, ".env");
        assertNotNull(fileResult);
        assertTrue(fileResult.startsWith("file:"));

        // Directory case – create a subdirectory named "subdir" and ask for it
        Path subDir = Files.createDirectory(tempDir.resolve("subdir"));
        // Temporarily change user.dir to the temp directory so the method looks there
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        String dirResult = (String) getDotEnvFile.invoke(null, "subdir");
        assertNull(dirResult);
        Files.deleteIfExists(subDir);
    }
}

package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private String originalUserDir;

    @Before
    public void backupUserDir() {
        originalUserDir = System.getProperty("user.dir");
    }

    @After
    public void restoreUserDir() {
        if (originalUserDir != null) {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    /**
     * Helper that writes a simple .env file with a single key/value pair.
     */
    private Path writeEnvFile(Path directory, String content) throws IOException {
        Path envFile = directory.resolve(".env");
        Files.write(envFile, content.getBytes());
        return envFile;
    }

    @Test
    public void testLoadConfigSourceFromValidDotEnvFile() throws IOException {
        // Create a temporary directory that will act as the project root
        Path tempDir = Files.createTempDirectory("dotEnvTest");
        try {
            // Write a simple .env file
            writeEnvFile(tempDir, "HELLO=world");

            // Point the default location logic to this temporary directory
            System.setProperty("user.dir", tempDir.toString());

            // Use the static helper that relies on the default constructor
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

            assertNotNull("ConfigSource list must not be null", sources);
            assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("Ordinal must be the provider's default (295)", 295, cs.getOrdinal());
            assertEquals("Property value must be read from the .env file", "world", cs.getValue("HELLO"));
            assertTrue("ConfigSource name must contain the source URL",
                    cs.getName().contains("[source=" + tempDir.resolve(".env").toUri().toString() + "]"));
        } finally {
            // Cleanup
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children first
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    public void testProviderWithExplicitLocation() throws IOException {
        Path tempDir = Files.createTempDirectory("dotEnvExplicit");
        try {
            Path envFile = writeEnvFile(tempDir, "FOO=bar\nBAZ=qux");
            String location = envFile.toUri().toString();

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
            List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

            assertNotNull(sources);
            assertEquals(1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("bar", cs.getValue("FOO"));
            assertEquals("qux", cs.getValue("BAZ"));
            assertEquals(295, cs.getOrdinal());
            assertTrue(cs.getName().contains("[source=" + location + "]"));
        } finally {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    public void testProviderWithNullLocationReturnsEmptyList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull("Result list must be non‑null", sources);
        assertTrue("When location is null, no ConfigSource should be loaded", sources.isEmpty());
    }

    @Test
    public void testStaticMethodWithExplicitLocation() throws IOException {
        Path tempDir = Files.createTempDirectory("dotEnvStaticExplicit");
        try {
            Path envFile = writeEnvFile(tempDir, "KEY=value");
            String location = envFile.toUri().toString();

            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, getClass().getClassLoader());

            assertNotNull(sources);
            assertEquals(1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("value", cs.getValue("KEY"));
            assertEquals(295, cs.getOrdinal());
            assertTrue(cs.getName().contains("[source=" + location + "]"));
        } finally {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    public void testGetDotEnvFileReturnsNullForDirectory() throws Exception {
        Path tempDir = Files.createTempDirectory("dotEnvDir");
        try {
            // Use reflection to access the private static method
            Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
            method.setAccessible(true);

            // Pass a filename that resolves to the temporary directory itself (i.e., treat the dir as the file)
            String result = (String) method.invoke(null, tempDir.toString());

            assertNull("When the path points to a directory, getDotEnvFile must return null", result);
        } finally {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    public void testLoadConfigSourceNameEnhancement() throws IOException {
        // Create a temporary .env file with a single entry
        Path tempDir = Files.createTempDirectory("dotEnvNameTest");
        try {
            Path envFile = writeEnvFile(tempDir, "A=1");
            String location = envFile.toUri().toString();

            // Load the ConfigSource via the provider (which uses the overridden getName())
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
            List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

            assertEquals(1, sources.size());
            ConfigSource cs = sources.get(0);

            // The name must contain the original EnvConfigSource name plus the "[source=...]"
            assertTrue("Name must end with the source URL in brackets",
                    cs.getName().matches(".*\\[source=" + location.replaceAll("[\\[\\]\\\\]", "\\\\$0") + "\\]$"));
        } finally {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }
}

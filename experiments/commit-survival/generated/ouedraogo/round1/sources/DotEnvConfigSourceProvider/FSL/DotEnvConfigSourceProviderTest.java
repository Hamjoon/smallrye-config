package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private String originalUserDir;

    @Before
    public void preserveSystemProperties() {
        originalUserDir = System.getProperty("user.dir");
    }

    @After
    public void restoreSystemProperties() {
        if (originalUserDir != null) {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    /**
     * Verify that the provider reports a single empty‑string file extension
     * (the behaviour required for “.env” files which have no extension).
     */
    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull("extensions array must not be null", extensions);
        assertEquals("exactly one extension expected", 1, extensions.length);
        assertEquals("the extension must be the empty string", "", extensions[0]);
    }

    /**
     * When the supplied location points to a directory, {@code getDotEnvFile}
     * must return {@code null}. The method is private, therefore we use reflection.
     */
    @Test
    public void testGetDotEnvFileWithDirectoryReturnsNull() throws Exception {
        // create a temporary directory
        Path tempDir = Files.createTempDirectory("dotenv-dir");
        try {
            // invoke the private static method
            Method method = DotEnvConfigSourceProvider.class
                    .getDeclaredMethod("getDotEnvFile", String.class);
            method.setAccessible(true);
            String result = (String) method.invoke(null, tempDir.getFileName().toString());
            assertNull("A directory should lead to a null location", result);
        } finally {
            // cleanup
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * The {@code loadConfigSource} method must:
     * <ul>
     *   <li>read the file via {@code ConfigSourceUtil.urlToMap}</li>
     *   <li>replace any non‑alphanumeric characters in keys with underscores</li>
     *   <li>preserve the supplied ordinal</li>
     *   <li>decorate the name with the source URL</li>
     * </ul>
     */
    @Test
    public void testLoadConfigSourceTransformsKeysAndOrdinal() throws IOException {
        // create a temporary .env file with keys that contain non‑alphanumeric characters
        Path tempFile = Files.createTempFile("dotenv", ".env");
        try (BufferedWriter writer = Files.newBufferedWriter(tempFile)) {
            writer.write("foo.bar=hello\n");
            writer.write("hello-world=world\n");
            writer.write("simple=value\n");
        }

        URL url = tempFile.toUri().toURL();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // protected method – accessible because the test lives in the same package
        ConfigSource source = provider.loadConfigSource(url, 123);

        // verify ordinal
        assertEquals("Ordinal must be preserved", 123, source.getOrdinal());

        // verify that the name contains the source URL
        assertTrue("Name should contain the source URL",
                source.getName().contains(url.toString()));

        // verify key transformation
        Map<String, String> props = source.getProperties();
        assertEquals("hello", props.get("foo_bar"));
        assertEquals("world", props.get("hello_world"));
        assertEquals("value", props.get("simple"));
    }

    /**
     * When a real {@code .env} file exists in the directory indicated by the
     * {@code user.dir} system property, the default constructor must locate it
     * and return a non‑empty list of {@link ConfigSource}.
     */
    @Test
    public void testGetConfigSourcesWithExistingDotEnvFile() throws IOException {
        // create a temporary directory that will become the fake user.dir
        Path tempDir = Files.createTempDirectory("dotenv-home");
        // create a .env file inside it
        Path envFile = tempDir.resolve(".env");
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("my.key=42\n");
            writer.write("another-key=99\n");
        }

        // point the JVM to the temporary directory
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertNotNull("Returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource source = sources.get(0);
        Map<String, String> props = source.getProperties();

        // keys must have non‑alphanumeric characters replaced by underscores
        assertEquals("42", props.get("my_key"));
        assertEquals("99", props.get("another_key"));

        // name must contain the URI of the .env file
        assertTrue("Source name should contain the .env URL",
                source.getName().contains(envFile.toUri().toString()));
    }

    /**
     * If the default location does not point to an existing file, the provider
     * must return an empty list rather than throwing an exception.
     */
    @Test
    public void testGetConfigSourcesWhenFileIsMissingReturnsEmptyList() {
        // create an empty temporary directory and set it as user.dir – no .env inside
        Path emptyDir = null;
        try {
            emptyDir = Files.createTempDirectory("dotenv-empty");
            System.setProperty("user.dir", emptyDir.toAbsolutePath().toString());

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

            assertNotNull("Returned list must not be null", sources);
            assertTrue("When .env is missing the list should be empty", sources.isEmpty());
        } catch (IOException e) {
            fail("Unexpected IOException while preparing test: " + e.getMessage());
        } finally {
            if (emptyDir != null) {
                try {
                    Files.deleteIfExists(emptyDir);
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * Verify the two public static helper methods delegate correctly to the
     * instance methods.
     */
    @Test
    public void testStaticHelperMethods() throws IOException {
        // 1. dotEnvSources(ClassLoader) – uses default location
        Path tempDir = Files.createTempDirectory("dotenv-static");
        Path envFile = tempDir.resolve(".env");
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("static.key=staticValue\n");
        }
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

        List<ConfigSource> defaultSources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());
        assertEquals("Default static helper should locate the .env file", 1, defaultSources.size());
        assertEquals("staticValue", defaultSources.get(0).getProperties().get("static_key"));

        // 2. dotEnvSources(String, ClassLoader) – explicit location
        Path explicitFile = Files.createTempFile("explicit", ".env");
        try (BufferedWriter writer = Files.newBufferedWriter(explicitFile)) {
            writer.write("explicit.key=explicitValue\n");
        }
        String locationUri = explicitFile.toUri().toString();

        List<ConfigSource> explicitSources = DotEnvConfigSourceProvider.dotEnvSources(locationUri, Thread.currentThread().getContextClassLoader());
        assertEquals("Explicit static helper should load the provided location", 1, explicitSources.size());
        assertEquals("explicitValue", explicitSources.get(0).getProperties().get("explicit_key"));
    }
}

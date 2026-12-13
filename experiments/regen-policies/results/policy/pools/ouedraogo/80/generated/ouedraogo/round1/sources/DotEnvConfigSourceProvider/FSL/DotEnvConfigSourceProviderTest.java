package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    /** Helper to invoke a private static method via reflection. */
    private static Object invokePrivateStatic(Class<?> clazz, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = clazz.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    /** Helper to invoke a protected instance method via reflection. */
    private static Object invokeProtected(Object instance, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = instance.getClass().getSuperclass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(instance, args);
    }

    @Test
    public void testGetFileExtensionsReturnsEmptyStringArray() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] exts = provider.getFileExtensions();
        assertNotNull(exts);
        assertEquals(1, exts.length);
        assertEquals("", exts[0]);
    }

    @Test
    public void testGetDotEnvFileReturnsUriWhenFileExists() throws Exception {
        // Create a temporary directory and point user.dir to it
        Path tempDir = Files.createTempDirectory("dotenv-test-");
        try {
            System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

            // Create a .env file inside the temporary directory
            Path envFile = tempDir.resolve(".env");
            Files.createFile(envFile);

            // Invoke the private static method
            String result = (String) invokePrivateStatic(DotEnvConfigSourceProvider.class,
                    "getDotEnvFile", new Class[]{String.class}, ".env");

            assertNotNull("Result should not be null when .env file exists", result);
            assertTrue("Result should end with .env", result.endsWith(".env"));
            // The result should be a URL string (starts with file:)
            assertTrue("Result should be a file URL", result.startsWith("file:"));
        } finally {
            // Cleanup
            Files.deleteIfExists(tempDir.resolve(".env"));
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testGetDotEnvFileReturnsNullWhenPathIsDirectory() throws Exception {
        Path tempDir = Files.createTempDirectory("dotenv-dir-test-");
        try {
            System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

            // Create a directory named .env
            Path envDir = tempDir.resolve(".env");
            Files.createDirectory(envDir);

            String result = (String) invokePrivateStatic(DotEnvConfigSourceProvider.class,
                    "getDotEnvFile", new Class[]{String.class}, ".env");

            assertNull("Result should be null when .env is a directory", result);
        } finally {
            Files.deleteIfExists(tempDir.resolve(".env"));
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectNameAndOrdinal() throws Exception {
        // Prepare a temporary .env file with a simple key/value pair
        Path tempFile = Files.createTempFile("dotenv-loadtest", ".env");
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            writer.write("FOO=bar\n");
        }

        URL fileUrl = tempFile.toUri().toURL();
        int expectedOrdinal = 123;

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Invoke the protected loadConfigSource method
        ConfigSource cs = (ConfigSource) invokeProtected(provider,
                "loadConfigSource", new Class[]{URL.class, int.class}, fileUrl, expectedOrdinal);

        assertNotNull("ConfigSource should not be null", cs);
        assertEquals("Ordinal should be propagated", expectedOrdinal, cs.getOrdinal());

        String name = cs.getName();
        assertNotNull("ConfigSource name should not be null", name);
        assertTrue("Name should contain the source URL", name.contains("[source=" + fileUrl + "]"));

        // Verify that the properties map contains the expected entry
        Map<String, String> props = cs.getProperties();
        assertEquals("Property map size", 1, props.size());
        assertEquals("Property value", "bar", props.get("FOO"));
    }

    @Test
    public void testGetConfigSourcesLoadsFromProvidedLocation() throws Exception {
        // Create a temporary .env file
        Path tempFile = Files.createTempFile("dotenv-configsource", ".env");
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            writer.write("HELLO=world\n");
        }

        // Build the location string (URL string)
        String location = tempFile.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("world", cs.getValue("HELLO"));
        assertEquals(295, cs.getOrdinal()); // ordinal used in getConfigSources call
        assertTrue(cs.getName().contains("[source=" + tempFile.toUri().toURL() + "]"));
    }

    @Test
    public void testDotEnvSourcesStaticMethodUsesDefaultLocation() throws Exception {
        // Setup temporary .env file in a temporary user.dir directory
        Path tempDir = Files.createTempDirectory("dotenv-static-test-");
        try {
            System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

            Path envFile = tempDir.resolve(".env");
            try (FileWriter writer = new FileWriter(envFile.toFile())) {
                writer.write("STATIC_KEY=staticValue\n");
            }

            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

            assertNotNull(sources);
            assertEquals(1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("staticValue", cs.getValue("STATIC_KEY"));
        } finally {
            Files.deleteIfExists(tempDir.resolve(".env"));
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testDotEnvSourcesWithCustomLocation() throws Exception {
        // Create a temporary .env file with a distinct key/value
        Path tempFile = Files.createTempFile("dotenv-custom", ".env");
        try (FileWriter writer = new FileWriter(tempFile.toFile())) {
            writer.write("CUSTOM_KEY=customValue\n");
        }

        String location = tempFile.toUri().toString();

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("customValue", cs.getValue("CUSTOM_KEY"));
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testProviderWithNullLocationReturnsEmptyList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertNotNull("List should never be null", sources);
        assertTrue("When location is null, the list should be empty", sources.isEmpty());
    }
}

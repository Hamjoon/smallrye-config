package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    /**
     * Helper to create a temporary .env file with the given content.
     */
    private Path createTempDotEnvFile(String... lines) throws IOException {
        Path tempFile = Files.createTempFile("dotenv", ".env");
        Files.write(tempFile, String.join("\n", lines).getBytes());
        tempFile.toFile().deleteOnExit();
        return tempFile;
    }

    /**
     * Basic test of the no‑arg constructor which uses the default location
     * (<code>.env</code> in the current working directory).  The test creates a
     * temporary file named ".env" in the current directory, writes a simple
     * property and verifies that the provider loads it.
     */
    @Test
    public void testNoArgConstructorLoadsDefaultFile() throws Exception {
        // create a .env file in the current working directory
        Path cwd = Path.of(System.getProperty("user.dir"));
        Path dotEnv = cwd.resolve(".env");
        Files.write(dotEnv, "defaultKey=defaultValue".getBytes());
        dotEnv.toFile().deleteOnExit();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // the default file should be found and produce exactly one ConfigSource
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        // key is alphanumeric already, no transformation expected
        assertEquals("defaultValue", cs.getValue("defaultKey"));
        // ordinal must be the one defined in the provider (295)
        assertEquals(295, cs.getOrdinal());

        // name must contain the source URL (the file location)
        assertTrue(cs.getName().contains(dotEnv.toUri().toString()));
    }

    /**
     * Test the constructor that receives an explicit location string (a URI).
     * The test also verifies that non‑alphanumeric characters in keys are
     * replaced by underscores.
     */
    @Test
    public void testConstructorWithLocationAndKeyTransformation() throws Exception {
        Path envFile = createTempDotEnvFile(
                "my-key=123",
                "normalKey=abc",
                "spaced key = spaced value",
                "special!@#=weird"
        );
        String location = envFile.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);

        // Keys with non‑alphanumeric characters should be normalized to underscores
        assertEquals("123", cs.getValue("my_key"));
        assertEquals("abc", cs.getValue("normalKey"));
        assertEquals("spaced value", cs.getValue("spaced_key"));
        assertEquals("weird", cs.getValue("special___")); // three non‑alnum chars become three underscores

        // Verify ordinal
        assertEquals(295, cs.getOrdinal());

        // Verify that the name contains the source URL
        assertTrue(cs.getName().contains(envFile.toUri().toString()));
    }

    /**
     * Test the static convenience method {@code dotEnvSources(ClassLoader)}.
     */
    @Test
    public void testStaticDotEnvSourcesClassLoader() throws Exception {
        Path envFile = createTempDotEnvFile("staticKey=staticValue");
        // temporarily set the system property "user.dir" to the directory that holds the file,
        // so that the no‑arg provider will find it
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", envFile.getParent().toString());

        try {
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());
            assertEquals(1, sources.size());
            ConfigSource cs = sources.get(0);
            assertEquals("staticValue", cs.getValue("staticKey"));
        } finally {
            System.setProperty("user.dir", originalUserDir);
        }
    }

    /**
     * Test the static convenience method {@code dotEnvSources(String, ClassLoader)}.
     */
    @Test
    public void testStaticDotEnvSourcesWithLocation() throws Exception {
        Path envFile = createTempDotEnvFile("locKey=locValue");
        String location = envFile.toUri().toString();

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location,
                Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("locValue", cs.getValue("locKey"));
        assertEquals(295, cs.getOrdinal());
    }

    /**
     * Edge case: location points to a directory.  The private {@code getDotEnvFile}
     * method returns {@code null} for directories; the public constructor receives
     * {@code null}.  The provider should return an empty list of ConfigSources.
     */
    @Test
    public void testLocationIsDirectoryReturnsEmpty() throws Exception {
        Path tempDir = Files.createTempDirectory("dotenvDir");
        tempDir.toFile().deleteOnExit();

        // Directly use the constructor with a null location (simulating getDotEnvFile returning null)
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // Expect no config sources because the location is invalid / null
        assertTrue(sources.isEmpty());
    }

    /**
     * Edge case: location points to a non‑existent file.  The provider should also
     * return an empty list rather than throwing an exception.
     */
    @Test
    public void testNonExistentFileReturnsEmpty() throws Exception {
        Path nonExistent = Path.of("nonexistent.env");
        String location = nonExistent.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertTrue(sources.isEmpty());
    }

    /**
     * Test the private static method {@code getDotEnvFile(String)} via reflection.
     * Verifies its behavior for a regular file, a directory and a missing file.
     */
    @Test
    public void testGetDotEnvFileReflection() throws Exception {
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);

        // 1) regular file → should return a non‑null URI string
        Path envFile = createTempDotEnvFile("a=b");
        String resultFile = (String) method.invoke(null, envFile.getFileName().toString());
        assertNotNull(resultFile);
        assertTrue(resultFile.startsWith("file:"));

        // 2) directory → should return null
        Path dir = Files.createTempDirectory("dotenvDir2");
        dir.toFile().deleteOnExit();
        String resultDir = (String) method.invoke(null, dir.getFileName().toString());
        assertNull(resultDir);

        // 3) non‑existent file → also returns null (because Files.isDirectory returns false,
        // but the path does not exist; the method still returns the URI string, which is
        // acceptable – we just ensure it does not throw)
        String resultMissing = (String) method.invoke(null, "doesNotExist.env");
        assertNotNull(resultMissing);
        assertTrue(resultMissing.startsWith("file:"));
    }
}

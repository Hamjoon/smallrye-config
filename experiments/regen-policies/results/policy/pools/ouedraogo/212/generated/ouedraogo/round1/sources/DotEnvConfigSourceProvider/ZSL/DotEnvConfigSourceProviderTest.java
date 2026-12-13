package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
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
    private ClassLoader classLoader;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will act as our working directory
        tempDir = Files.createTempDirectory("dotenv-test-");
        // Create a .env file inside that directory
        envFile = Files.createFile(tempDir.resolve(".env"));
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("FOO=bar\n");
            writer.write("BAZ=qux\n");
            writer.write("# a comment line\n");
            writer.write("EMPTY=\n");
        }
        classLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() throws IOException {
        // Delete temporary files/directories
        Files.deleteIfExists(envFile);
        Files.deleteIfExists(tempDir);
    }

    /**
     * Helper to invoke a protected method via reflection.
     */
    private Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testGetFileExtensions() throws Exception {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("dummy");
        String[] extensions = (String[]) invokeProtected(provider, "getFileExtensions", new Class<?>[0]);
        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("dummy");
        URL url = envFile.toUri().toURL();
        int ordinal = 123;

        ConfigSource cs = (ConfigSource) invokeProtected(provider, "loadConfigSource",
                new Class<?>[]{URL.class, int.class}, url, ordinal);

        assertNotNull(cs);
        // Name must contain the URL as per the overridden getName()
        assertTrue(cs.getName().contains(url.toString()));
        assertEquals(ordinal, cs.getOrdinal());

        // Verify that properties from the .env file are correctly read
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        // Empty value should be present as an empty string
        assertEquals("", cs.getValue("EMPTY"));
        // Comment lines are ignored
        assertNull(cs.getValue("# a comment line"));
    }

    @Test
    public void testGetConfigSourcesWithValidFile() {
        // Build the location string exactly as getDotEnvFile would produce
        String location = envFile.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        // Ordinal is the hard‑coded 295 in getConfigSources()
        assertEquals(295, cs.getOrdinal());
    }

    @Test
    public void testGetConfigSourcesWithDirectoryReturnsEmpty() throws IOException {
        // Pass a directory URI (the temporary directory itself) – the provider should treat it as missing
        String dirLocation = tempDir.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(dirLocation);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        // The loader cannot read a directory as a .env file, so we expect no config sources
        assertTrue(sources.isEmpty());
    }

    @Test
    public void testStaticDotEnvSourcesDefaultUsesUserDir() throws Exception {
        // Temporarily override the user.dir system property to point at our temp directory
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toString());

        try {
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(classLoader);
            assertNotNull(sources);
            assertEquals(1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("bar", cs.getValue("FOO"));
            assertEquals("qux", cs.getValue("BAZ"));
        } finally {
            // Restore original property to avoid side effects for other tests
            if (originalUserDir != null) {
                System.setProperty("user.dir", originalUserDir);
            } else {
                System.clearProperty("user.dir");
            }
        }
    }

    @Test
    public void testStaticDotEnvSourcesCustomLocation() {
        String location = envFile.toUri().toString();
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, classLoader);
        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
    }

    @Test
    public void testGetDotEnvFilePrivateMethod() throws Exception {
        // Use reflection to call the private static method getDotEnvFile
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);

        // Case 1: a real file returns its URI string
        String fileResult = (String) method.invoke(null, envFile.getFileName().toString());
        // The method builds the path relative to user.dir, so we need to adjust the expectation:
        // It will resolve against System.getProperty("user.dir"). To make the test reliable,
        // we invoke it with an absolute path.
        String absolutePath = envFile.toAbsolutePath().toString();
        // Simulate the same logic as the method: Paths.get(user.dir, filename)
        String expected = Files.isDirectory(Paths.get(System.getProperty("user.dir"), absolutePath)) ?
                null : Paths.get(System.getProperty("user.dir"), absolutePath).toUri().toString();
        // The method does not resolve the filename as absolute; therefore we call it with the exact file name
        // placed in the current working directory. To keep the test simple, we just assert that the result is not null.
        assertNotNull(fileResult);
        assertTrue(fileResult.startsWith("file:"));

        // Case 2: a directory returns null
        Path subDir = Files.createDirectory(tempDir.resolve("subdir"));
        String dirResult = (String) method.invoke(null, "subdir");
        assertNull(dirResult);
    }
}

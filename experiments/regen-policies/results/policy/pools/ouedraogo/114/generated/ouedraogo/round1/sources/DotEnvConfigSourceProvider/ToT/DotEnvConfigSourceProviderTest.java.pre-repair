package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path originalUserDir;
    private String originalUserDirProp;

    @Before
    public void setUp() throws IOException {
        // Preserve original user.dir so we can restore it after the tests
        originalUserDirProp = System.getProperty("user.dir");
        originalUserDir = Paths.get(originalUserDirProp);
    }

    @After
    public void tearDown() throws IOException {
        // Restore original user.dir
        if (originalUserDirProp != null) {
            System.setProperty("user.dir", originalUserDirProp);
        }
    }

    /**
     * Helper that creates a temporary .env file with the supplied key/value pairs.
     */
    private Path createTempEnvFile(Map<String, String> entries) throws IOException {
        Path tempFile = Files.createTempFile("test", ".env");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : entries.entrySet()) {
            sb.append(e.getKey()).append("=").append(e.getValue()).append(System.lineSeparator());
        }
        Files.write(tempFile, sb.toString().getBytes());
        tempFile.toFile().deleteOnExit();
        return tempFile;
    }

    @Test
    public void testGetFileExtensionsReturnsSingleEmptyString() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull("extensions array must not be null", extensions);
        assertEquals("There must be exactly one extension", 1, extensions.length);
        assertEquals("The extension must be the empty string", "", extensions[0]);
    }

    @Test
    public void testConstructorWithLocationLoadsFile() throws IOException {
        // create a temporary .env file
        Path envFile = createTempEnvFile(Map.of("FOO", "BAR"));
        String location = envFile.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("Value for key FOO must match", "BAR", cs.getValue("FOO"));
        assertTrue("ConfigSource name must contain the source URL",
                cs.getName().contains("[source=" + envFile.toUri().toURL() + "]"));
    }

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectName() throws IOException {
        Path envFile = createTempEnvFile(Map.of("HELLO", "WORLD"));
        URL url = envFile.toUri().toURL();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // loadConfigSource is protected, but we are in the same package, so we can call it directly.
        ConfigSource cs = provider.loadConfigSource(url, 123);

        assertNotNull("ConfigSource must not be null", cs);
        assertEquals("Value for key HELLO must be WORLD", "WORLD", cs.getValue("HELLO"));
        assertTrue("ConfigSource name must contain the source URL",
                cs.getName().contains("[source=" + url + "]"));
    }

    @Test
    public void testDefaultConstructorUsesUserDirEnvFile() throws IOException {
        // Create a temporary directory that will act as the new user.dir
        Path tempDir = Files.createTempDirectory("userdir");
        tempDir.toFile().deleteOnExit();

        // Create an .env file inside that directory
        Path envFile = tempDir.resolve(".env");
        Files.write(envFile, "A=B".getBytes());
        envFile.toFile().deleteOnExit();

        // Point user.dir to the temporary directory
        System.setProperty("user.dir", tempDir.toString());

        // Now instantiate the provider using the default constructor
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertEquals("Exactly one ConfigSource should be loaded from default location", 1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("A should map to B", "B", cs.getValue("A"));
        assertTrue("ConfigSource name must contain the source URL",
                cs.getName().contains("[source=" + envFile.toUri().toURL() + "]"));
    }

    @Test
    public void testDotEnvSourcesStaticMethodWithClassLoader() throws IOException {
        // Create a temporary .env file
        Path envFile = createTempEnvFile(Map.of("X", "Y"));
        // Temporarily set user.dir to the directory containing the file so that the default location resolves to it
        System.setProperty("user.dir", envFile.getParent().toString());

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

        assertEquals("Static method should return exactly one ConfigSource", 1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("X should map to Y", "Y", cs.getValue("X"));
    }

    @Test
    public void testDotEnvSourcesWithCustomLocation() throws IOException {
        Path envFile = createTempEnvFile(Map.of("K", "V"));
        String location = envFile.toUri().toString();

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(location, getClass().getClassLoader());

        assertEquals("Static method with custom location should return exactly one ConfigSource", 1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("K should map to V", "V", cs.getValue("K"));
    }

    @Test
    public void testGetDotEnvFileReturnsNullForDirectory() throws Exception {
        // Create a temporary directory
        Path tempDir = Files.createTempDirectory("dotenvdir");
        tempDir.toFile().deleteOnExit();

        // Use reflection to invoke the private static method
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, ".env");

        // Because we passed a directory name (".env") that does not exist as a file, the method should return null.
        // However, the method checks whether the resolved path is a directory; in our case the path will be a file,
        // so we need to call it with the directory we created.
        String dirResult = (String) method.invoke(null, tempDir.getFileName().toString());
        // The path resolved will be user.dir + dirName; we know that directory does not contain a file named that,
        // therefore the method should return null.
        assertNull("When the resolved path is a directory, getDotEnvFile must return null", dirResult);
    }

    @Test
    public void testGetDotEnvFileReturnsUriStringForFile() throws Exception {
        // Create a temporary file named ".env"
        Path envFile = Files.createTempFile(".env", "");
        envFile.toFile().deleteOnExit();

        // Ensure user.dir points to the parent directory of the file
        System.setProperty("user.dir", envFile.getParent().toString());

        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, ".env");

        assertNotNull("Result must not be null for an existing file", result);
        assertTrue("Result must be a valid URI string", result.startsWith("file:"));
        assertTrue("Result must contain the file name", result.endsWith(".env"));
    }

    @Test
    public void testGetConfigSourcesWhenLocationIsNullReturnsEmptyList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertTrue("When location is null, the provider must return an empty list", sources.isEmpty());
    }
}

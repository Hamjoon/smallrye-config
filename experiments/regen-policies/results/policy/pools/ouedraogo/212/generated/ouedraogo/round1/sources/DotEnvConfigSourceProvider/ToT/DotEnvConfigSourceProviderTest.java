package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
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

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path originalUserDir;
    private String originalUserDirProp;

    @Before
    public void setUp() throws IOException {
        // Preserve the original user.dir so we can restore it later
        originalUserDirProp = System.getProperty("user.dir");
        originalUserDir = Paths.get(originalUserDirProp);
    }

    @After
    public void tearDown() {
        // Restore original user.dir
        if (originalUserDirProp != null) {
            System.setProperty("user.dir", originalUserDirProp);
        }
    }

    /**
     * Helper that uses reflection to invoke the private static method {@code getDotEnvFile}.
     */
    private String invokeGetDotEnvFile(String filename) throws Exception {
        Method m = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, filename);
    }

    /**
     * Helper that uses reflection to invoke the protected method {@code loadConfigSource}.
     */
    private ConfigSource invokeLoadConfigSource(DotEnvConfigSourceProvider provider, URL url, int ordinal)
            throws Exception {
        Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        return (ConfigSource) m.invoke(provider, url, ordinal);
    }

    @Test
    public void testGetFileExtensionsReturnsEmptyStringArray() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull("extensions must not be null", extensions);
        // According to the implementation it returns a single-element array containing an empty string
        assertEquals("expected exactly one extension", 1, extensions.length);
        assertEquals("expected empty string as the sole extension", "", extensions[0]);
    }

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectNameAndOrdinal()
            throws Exception {
        // Create a temporary .env file
        Path tempFile = Files.createTempFile("test", ".env");
        Files.write(tempFile, "KEY=VALUE".getBytes());
        URL url = tempFile.toUri().toURL();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        ConfigSource cs = invokeLoadConfigSource(provider, url, 123);

        assertNotNull("ConfigSource must not be null", cs);
        assertEquals("Ordinal must be propagated", 123, cs.getOrdinal());
        assertTrue("Name must contain the URL", cs.getName().contains(url.toString()));
        // Verify that the property from the file is visible
        assertEquals("VALUE", cs.getValue("KEY"));
    }

    @Test
    public void testGetConfigSourcesLoadsPropertiesFromFile() throws Exception {
        // Prepare a temporary .env file with two entries
        Path tempFile = Files.createTempFile("dotenv", ".env");
        String content = "FOO=bar\nBAZ=qux";
        Files.write(tempFile, content.getBytes());

        String location = tempFile.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());

        assertNotNull("Returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the default 295", 295, cs.getOrdinal());
        assertEquals("bar", cs.getValue("FOO"));
        assertEquals("qux", cs.getValue("BAZ"));
        assertTrue("ConfigSource name must contain the source URL", cs.getName().contains(location));
    }

    @Test
    public void testDotEnvSourcesStaticMethodWithDefaultLocation() throws Exception {
        // Create a temporary directory and set it as user.dir
        Path tempDir = Files.createTempDirectory("dotEnvTest");
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

        // Write a .env file in that directory
        Path envFile = tempDir.resolve(".env");
        Files.write(envFile, "HELLO=world".getBytes());

        // Use the static helper that relies on the default constructor
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("world", cs.getValue("HELLO"));
    }

    @Test
    public void testDotEnvSourcesWithCustomLocationAndClassLoader() throws Exception {
        Path tempFile = Files.createTempFile("custom", ".env");
        Files.write(tempFile, "A=1\nB=2".getBytes());

        List<ConfigSource> sources = DotEnvConfigSourceProvider
                .dotEnvSources(tempFile.toUri().toString(), getClass().getClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("1", cs.getValue("A"));
        assertEquals("2", cs.getValue("B"));
    }

    @Test
    public void testGetDotEnvFileReturnsNullForDirectory() throws Exception {
        Path tempDir = Files.createTempDirectory("dotEnvDir");
        String result = invokeGetDotEnvFile(tempDir.toString());
        assertNull("When the path points to a directory the method must return null", result);
    }

    @Test
    public void testGetDotEnvFileReturnsUriStringForFile() throws Exception {
        Path tempFile = Files.createTempFile("dotEnvFile", ".env");
        String result = invokeGetDotEnvFile(tempFile.getFileName().toString());
        // The method builds the path from System.getProperty("user.dir") + filename,
        // so we need to compute the expected URI
        Path expectedPath = Paths.get(System.getProperty("user.dir"), tempFile.getFileName().toString());
        String expectedUri = expectedPath.toUri().toString();
        assertEquals("The returned URI must match the file location", expectedUri, result);
    }

    @Test
    public void testProviderWithNullLocationProducesEmptyConfigSourceList() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider((String) null);
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertNotNull(sources);
        assertTrue("When location is null the provider should return an empty list", sources.isEmpty());
    }
}

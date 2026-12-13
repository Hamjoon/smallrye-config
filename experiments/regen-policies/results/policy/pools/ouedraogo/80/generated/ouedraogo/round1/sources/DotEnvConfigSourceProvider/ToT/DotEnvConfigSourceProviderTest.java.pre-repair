package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path originalUserDir;
    private String originalUserDirProp;

    @Before
    public void setUp() throws IOException {
        // Preserve the original user.dir so we can restore it after the tests
        originalUserDirProp = System.getProperty("user.dir");
        originalUserDir = Path.of(originalUserDirProp);
    }

    @After
    public void tearDown() {
        // Restore the original user.dir
        if (originalUserDirProp != null) {
            System.setProperty("user.dir", originalUserDirProp);
        }
    }

    /**
     * Helper that creates a temporary .env file with a single key/value pair.
     */
    private Path createTempEnvFile() throws IOException {
        Path tempFile = Files.createTempFile("test", ".env");
        Files.writeString(tempFile, "my.key=myValue");
        return tempFile;
    }

    /**
     * Access the private static getDotEnvFile method via reflection.
     */
    private String invokeGetDotEnvFile(String filename) throws Exception {
        Method m = DotEnvConfigSourceProvider.class.getDeclaredMethod("getDotEnvFile", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, filename);
    }

    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("There must be exactly one extension", 1, extensions.length);
        assertEquals("The only extension must be the empty string", "", extensions[0]);
    }

    @Test
    public void testGetDotEnvFile_whenFileExists_returnsUriString() throws Exception {
        Path envFile = createTempEnvFile();

        // Point user.dir to the parent directory of the temporary file
        System.setProperty("user.dir", envFile.getParent().toAbsolutePath().toString());

        String result = invokeGetDotEnvFile(".env");
        assertNotNull("Result must not be null when the file exists", result);
        assertTrue("Result must be a URI string ending with .env", result.endsWith(".env"));
        // The returned URI should be parseable
        URI uri = URI.create(result);
        assertEquals("URI scheme must be file", "file", uri.getScheme());
    }

    @Test
    public void testGetDotEnvFile_whenPathIsDirectory_returnsNull() throws Exception {
        Path tempDir = Files.createTempDirectory("dotEnvDir");
        // Simulate calling getDotEnvFile with a filename that resolves to a directory
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());

        String result = invokeGetDotEnvFile(".env");
        assertNull("Result must be null when the resolved path is a directory", result);
    }

    @Test
    public void testDefaultConstructorLoadsFileFromUserDir() throws Exception {
        Path envFile = createTempEnvFile();

        // Make the temporary file appear as ".env" in the current working directory
        System.setProperty("user.dir", envFile.getParent().toAbsolutePath().toString());

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertNotNull("Returned source list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the default 295", 295, cs.getOrdinal());
        assertEquals("The key from the .env file must be present", "myValue", cs.getValue("my.key"));
        assertTrue("ConfigSource name must contain the source URL", cs.getName().contains("[source="));
    }

    @Test
    public void testCustomLocationFileLoadsSuccessfully() throws Exception {
        Path customEnv = createTempEnvFile();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(customEnv.toUri().toString());
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals(295, cs.getOrdinal());
        assertEquals("myValue", cs.getValue("my.key"));
        assertTrue(cs.getName().contains(customEnv.toUri().toString()));
    }

    @Test
    public void testCustomLocationDirectoryResultsInEmptyList() throws Exception {
        Path tempDir = Files.createTempDirectory("dotEnvDir");
        // Pass the directory URI (as a string) to the provider
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(tempDir.toUri().toString());

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // The implementation treats a directory as “no file”, therefore it should return an empty list
        assertNotNull(sources);
        assertTrue("When the location points to a directory, no ConfigSource should be loaded", sources.isEmpty());
    }

    /**
     * Subclass exposing the protected {@code loadConfigSource} method so that we can test
     * the exact ConfigSource implementation that the provider creates.
     */
    private static class ExposedProvider extends DotEnvConfigSourceProvider {
        ExposedProvider(String location) {
            super(location);
        }

        ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSourceCreatesEnvConfigSourceWithCorrectNameAndOrdinal() throws Exception {
        Path envFile = createTempEnvFile();
        URL url = envFile.toUri().toURL();

        ExposedProvider provider = new ExposedProvider(envFile.toUri().toString());
        ConfigSource cs = provider.exposeLoadConfigSource(url, 123);

        assertNotNull("ConfigSource must not be null", cs);
        assertEquals("Ordinal must be the one supplied to loadConfigSource", 123, cs.getOrdinal());
        assertTrue("Name must contain the URL in the expected format",
                cs.getName().endsWith("[source=" + url + "]"));
        // Verify that the underlying map was populated
        assertEquals("myValue", cs.getValue("my.key"));
    }

    @Test
    public void testStaticDotEnvSourcesWithDefaultLocation() throws Exception {
        Path envFile = createTempEnvFile();
        System.setProperty("user.dir", envFile.getParent().toAbsolutePath().toString());

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("myValue", cs.getValue("my.key"));
    }

    @Test
    public void testStaticDotEnvSourcesWithCustomLocation() throws Exception {
        Path customEnv = createTempEnvFile();

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(customEnv.toUri().toString(),
                Thread.currentThread().getContextClassLoader());

        assertNotNull(sources);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("myValue", cs.getValue("my.key"));
    }
}

package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProviderTest {

    private Path originalUserDir;
    private String originalUserDirProp;

    @Before
    public void setUp() throws IOException {
        // Preserve the original user.dir so we can restore it after the tests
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
     * Helper that creates a temporary .env file with the supplied key/value pairs.
     * Returns the {@link Path} to the file.
     */
    private Path createTempEnvFile(Map<String, String> data) throws IOException {
        Path tmpFile = Files.createTempFile("test", ".env");
        List<String> lines = new ArrayList<>();
        data.forEach((k, v) -> lines.add(k + "=" + v));
        Files.write(tmpFile, lines, StandardOpenOption.WRITE);
        tmpFile.toFile().deleteOnExit();
        return tmpFile;
    }

    /**
     * Test that {@link DotEnvConfigSourceProvider#getFileExtensions()} returns a single‑element
     * array containing the empty string, as required by the implementation.
     */
    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    /**
     * Verify that a provider constructed with an explicit location loads a single
     * {@link ConfigSource} whose name contains the source URL and whose properties
     * are transformed (non‑alphanumeric characters replaced by underscores).
     */
    @Test
    public void testLoadConfigSourceViaExplicitLocation() throws Exception {
        // Prepare a .env file with keys that need transformation
        Map<String, String> data = new LinkedHashMap<>();
        data.put("simpleKey", "value1");
        data.put("my-key", "value2");          // dash should become underscore
        data.put("another.key", "value3");      // dot should become underscore
        Path envFile = createTempEnvFile(data);

        // Build a provider with the *URI string* of the file
        String locationUri = envFile.toUri().toString();
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(locationUri);

        // Use the current thread's class loader (any loader works for filesystem resources)
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertThat(sources, hasSize(1));

        ConfigSource cs = sources.get(0);
        // Ordinal is hard‑coded to 295 in getConfigSources()
        assertEquals(295, cs.getOrdinal());

        // Name must contain the underlying URL
        URL expectedUrl = envFile.toUri().toURL();
        assertThat(cs.getName(), containsString(expectedUrl.toString()));

        // Verify key transformation
        assertEquals("value1", cs.getValue("simpleKey"));
        assertEquals("value2", cs.getValue("my_key"));      // dash → underscore
        assertEquals("value3", cs.getValue("another_key")); // dot → underscore

        // Original keys (with dash/dot) should not be present
        assertNull(cs.getValue("my-key"));
        assertNull(cs.getValue("another.key"));
    }

    /**
     * Exercise the protected {@code loadConfigSource(URL,int)} method via reflection.
     * This isolates the transformation logic and the custom name implementation.
     */
    @Test
    public void testLoadConfigSourceReflectively() throws Exception {
        // Create a simple .env file
        Map<String, String> data = Collections.singletonMap("alpha-beta", "123");
        Path envFile = createTempEnvFile(data);
        URL url = envFile.toUri().toURL();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Use reflection to call the protected method
        Method loadMethod = DotEnvConfigSourceProvider.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);
        ConfigSource cs = (ConfigSource) loadMethod.invoke(provider, url, 999);

        // Verify ordinal propagation
        assertEquals(999, cs.getOrdinal());

        // Verify name contains the source URL
        assertThat(cs.getName(), containsString(url.toString()));

        // Verify key transformation (dash → underscore)
        assertEquals("123", cs.getValue("alpha_beta"));
        assertNull(cs.getValue("alpha-beta"));
    }

    /**
     * Validate that the default constructor picks up a .env file located in {@code user.dir}.
     * The test temporarily changes {@code user.dir} to a fresh temporary directory that contains
     * a .env file.
     */
    @Test
    public void testDefaultConstructorWithEnvInUserDir() throws Exception {
        // Create a temporary directory and a .env file inside it
        Path tmpDir = Files.createTempDirectory("userdir");
        Path envFile = tmpDir.resolve(".env");
        Files.write(envFile, Arrays.asList("foo=bar"), StandardOpenOption.CREATE);
        envFile.toFile().deleteOnExit();

        // Point user.dir to the temporary directory
        System.setProperty("user.dir", tmpDir.toString());

        // Now instantiate the provider using the default constructor
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // The provider should have found the .env file and produced a source
        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertEquals("bar", cs.getValue("foo"));
    }

    /**
     * Ensure that {@code getDotEnvFile(String)} returns {@code null} when the supplied
     * path points to a directory (i.e., when a directory named ".env" exists).
     */
    @Test
    public void testGetDotEnvFileReturnsNullForDirectory() throws IOException {
        // Create a temporary directory named ".env"
        Path tmpDir = Files.createTempDirectory("tmp");
        Path envDir = tmpDir.resolve(".env");
        Files.createDirectory(envDir);
        envDir.toFile().deleteOnExit();

        // Use reflection to invoke the private static method
        try {
            Method method = DotEnvConfigSourceProvider.class
                    .getDeclaredMethod("getDotEnvFile", String.class);
            method.setAccessible(true);
            String result = (String) method.invoke(null, ".env");
            // Since the directory exists, the method should return null
            assertNull(result);
        } finally {
            // Cleanup
            Files.deleteIfExists(envDir);
            Files.deleteIfExists(tmpDir);
        }
    }

    /**
     * Verify that when the location points to a non‑existent file, the provider
     * returns an empty list of {@link ConfigSource}s rather than throwing an exception.
     */
    @Test
    public void testNonExistentFileResultsInEmptySources() {
        // Build a URI that points to a file that does not exist
        Path nonExistent = Paths.get(System.getProperty("java.io.tmpdir"))
                .resolve("does-not-exist-" + UUID.randomUUID() + ".env");
        String location = nonExistent.toUri().toString();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(location);
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // The loader should gracefully handle the missing file and return an empty list
        assertTrue(sources.isEmpty());
    }

    /**
     * Test the static convenience methods {@code dotEnvSources(ClassLoader)} and
     * {@code dotEnvSources(String,ClassLoader)}.
     */
    @Test
    public void testStaticConvenienceMethods() throws IOException {
        // Prepare a temporary .env file
        Map<String, String> data = Collections.singletonMap("hello", "world");
        Path envFile = createTempEnvFile(data);
        String locationUri = envFile.toUri().toString();

        // 1. Using the method that takes only a ClassLoader (default location)
        //    – we temporarily set user.dir to the directory containing the file
        Path originalUserDirPath = Paths.get(System.getProperty("user.dir"));
        Path tempUserDir = envFile.getParent();
        System.setProperty("user.dir", tempUserDir.toString());

        List<ConfigSource> defaultSources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());
        assertThat(defaultSources, hasSize(1));
        assertEquals("world", defaultSources.get(0).getValue("hello"));

        // Restore original user.dir
        System.setProperty("user.dir", originalUserDirPath.toString());

        // 2. Using the method that takes an explicit location
        List<ConfigSource> explicitSources = DotEnvConfigSourceProvider.dotEnvSources(locationUri, Thread.currentThread().getContextClassLoader());
        assertThat(explicitSources, hasSize(1));
        assertEquals("world", explicitSources.get(0).getValue("hello"));
    }
}

package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProviderTest {

    private Path originalUserDir;
    private String originalUserDirProp;

    /***
     * Helper: create a temporary directory that will act as the working directory for the test.
     * The method also stores the previous {@code user.dir} system property so it can be restored.
     */
    private Path createTempWorkingDirectory() throws IOException {
        Path tempDir = Files.createTempDirectory("dotenv-test-");
        originalUserDirProp = System.getProperty("user.dir");
        originalUserDir = Path.of(originalUserDirProp);
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        return tempDir;
    }

    /***
     * Restore the original {@code user.dir} after each test to avoid side‑effects.
     */
    @After
    public void restoreUserDir() {
        if (originalUserDirProp != null) {
            System.setProperty("user.dir", originalUserDirProp);
        }
    }

    /***
     * -------------------------------------------------------------------------
     *  PUBLIC METHOD SIGNATURES (extracted from the class under test)
     * -------------------------------------------------------------------------
     *  public DotEnvConfigSourceProvider()
     *  public DotEnvConfigSourceProvider(String location)
     *  protected String[] getFileExtensions()
     *  protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException
     *  public List<ConfigSource> getConfigSources(ClassLoader forClassLoader)
     *  public static List<ConfigSource> dotEnvSources(ClassLoader classLoader)
     *  public static List<ConfigSource> dotEnvSources(String location, ClassLoader classLoader)
     *  private static String getDotEnvFile(String filename)
     * -------------------------------------------------------------------------
     */

    /***
     * Test that the default constructor builds a provider that points to the
     * ".env" file located in the current working directory.
     */
    @Test
    public void testDefaultConstructorResolvesDotEnvInUserDir() throws IOException {
        Path tempDir = createTempWorkingDirectory();
        // create a simple .env file inside the temporary working directory
        Path envFile = tempDir.resolve(".env");
        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            writer.write("TEST_KEY=TEST_VALUE");
        }

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        // the provider should locate the file we just created
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("TEST_VALUE", cs.getValue("TEST_KEY"));
        assertTrue(cs.getName().contains(".env"));
    }

    /***
     * Verify that the constructor accepting an explicit location stores the value
     * correctly and that {@code getConfigSources} loads the file.
     */
    @Test
    public void testConstructorWithLocationLoadsFile() throws IOException {
        // create a temporary file that will act as the .env source
        Path tempFile = Files.createTempFile("custom", ".env");
        Files.writeString(tempFile, "A=1\nB=2");

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(tempFile.toUri().toString());

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("1", cs.getValue("A"));
        assertEquals("2", cs.getValue("B"));
        assertTrue(cs.getName().contains(tempFile.getFileName().toString()));
    }

    /***
     * The provider only supports a single (empty) file extension. Verify that the
     * method returns exactly that.
     */
    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertNotNull(extensions);
        assertEquals(1, extensions.length);
        assertEquals("", extensions[0]);
    }

    /***
     * Directly test the protected {@code loadConfigSource} method using reflection.
     * The method should return an {@link ConfigSource} that contains the properties
     * from the supplied URL and whose name contains the URL.
     */
    @Test
    public void testLoadConfigSourceCreatesEnvConfigSource() throws Exception {
        // prepare a temporary .env file
        Path tempFile = Files.createTempFile("load", ".env");
        Files.writeString(tempFile, "X=Y");

        URL url = tempFile.toUri().toURL();
        int ordinal = 500;

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // use reflection to call the protected method
        java.lang.reflect.Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);
        ConfigSource cs = (ConfigSource) method.invoke(provider, url, ordinal);

        assertNotNull(cs);
        assertEquals("Y", cs.getValue("X"));
        assertEquals(ordinal, cs.getOrdinal());
        assertTrue(cs.getName().contains(url.toString()));
    }

    /***
     * Ensure that {@code loadConfigSource} propagates {@link IOException} when the
     * underlying {@code ConfigSourceUtil.urlToMap} cannot read the supplied URL.
     * We simulate this condition by passing a URL that points to a non‑existent file.
     */
    @Test(expected = IOException.class)
    public void testLoadConfigSourceThrowsIOExceptionForMissingFile() throws Exception {
        // a URL that points to a location that does not exist
        Path nonExisting = Path.of("non‑existent‑file.env");
        URL url = nonExisting.toUri().toURL();

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        java.lang.reflect.Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);
        // this should throw IOException
        method.invoke(provider, url, 100);
    }

    /***
     * Test the static helper that loads the default location (".env") using the
     * current class loader.
     */
    @Test
    public void testStaticDotEnvSourcesDefaultLocation() throws IOException {
        Path tempDir = createTempWorkingDirectory();
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "D=E");

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(Thread.currentThread().getContextClassLoader());

        // When the temporary ".env" exists, we expect one source
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("E", cs.getValue("D"));
    }

    /***
     * Test the static helper that receives an explicit location string.
     */
    @Test
    public void testStaticDotEnvSourcesWithExplicitLocation() throws IOException {
        Path file = Files.createTempFile("explicit", ".env");
        Files.writeString(file, "K=V");

        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(file.toUri().toString(),
                Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("V", cs.getValue("K"));
    }

    /***
     * Verify the private utility {@code getDotEnvFile}.  When the supplied path
     * points to a directory it must return {@code null}; when it points to a
     * regular file it must return the URI string.
     */
    @Test
    public void testGetDotEnvFileBehaviour() throws Exception {
        // 1) directory case
        Path dir = Files.createTempDirectory("dotenv-dir");
        java.lang.reflect.Method method = DotEnvConfigSourceProvider.class
                .getDeclaredMethod("getDotEnvFile", String.class);
        method.setAccessible(true);
        String resultDir = (String) method.invoke(null, dir.getFileName().toString());
        assertNull("Should return null for a directory", resultDir);

        // 2) regular file case
        Path file = Files.createTempFile("dotenv-file", ".env");
        String resultFile = (String) method.invoke(null, file.getFileName().toString());
        assertNotNull("Should return a URI string for a regular file", resultFile);
        assertTrue("Returned string must be a URI", resultFile.startsWith("file:"));
    }

    /***
     * Edge case: when the default constructor cannot locate a ".env" file
     * (i.e., the file does not exist) the provider should return an empty list
     * rather than throwing an exception.
     */
    @Test
    public void testDefaultConstructorWhenDotEnvMissingReturnsEmptyList() {
        // Ensure the current working directory does NOT contain a .env file
        // (the temporary directory created in @Before does not contain one)
        List<ConfigSource> sources = new DotEnvConfigSourceProvider()
                .getConfigSources(Thread.currentThread().getContextClassLoader());
        assertTrue("When no .env file is present the list must be empty", sources.isEmpty());
    }
}

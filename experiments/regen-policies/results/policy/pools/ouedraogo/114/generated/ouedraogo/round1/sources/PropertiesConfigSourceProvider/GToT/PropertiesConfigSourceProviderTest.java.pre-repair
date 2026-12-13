package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProviderTest {

    private static final String TEST_KEY = "my.test.key";
    private static final String TEST_VALUE = "myTestValue";

    private File tempFile;
    private URL tempFileUrl;
    private URI tempFileUri;

    /**
     * Helper that creates a temporary *.properties file with a single key/value pair.
     */
    private void createTempPropertiesFile() throws IOException {
        tempFile = File.createTempFile("test", ".properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(TEST_KEY + "=" + TEST_VALUE + System.lineSeparator());
        }
        tempFileUrl = tempFile.toURI().toURL();
        tempFileUri = tempFile.toURI();
    }

    @Before
    public void setUp() throws Exception {
        createTempPropertiesFile();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Public constructor – happy path (file system resource, includeFileSystem = true)
     * -------------------------------------------------------------------- */
    @Test
    public void constructorLoadsFileSystemResourceWhenIncludeFileSystemIsTrue() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFile.getAbsolutePath(),
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertThat("At least one ConfigSource must be loaded", sources, is(not(empty())));

        // The loaded ConfigSource should contain the property we wrote
        ConfigSource cs = sources.get(0);
        assertEquals("The property value must match the file content", TEST_VALUE, cs.getValue(TEST_KEY));
    }

    /** --------------------------------------------------------------------
     *  2.  Public constructor – missing location (should result in empty list, not an exception)
     * -------------------------------------------------------------------- */
    @Test
    public void constructorWithNonExistingLocationReturnsEmptyList() {
        String nonExisting = "nonexistent-" + System.nanoTime() + ".properties";

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(nonExisting,
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertThat("No ConfigSource should be loaded for a missing file", sources, is(empty()));
    }

    /** --------------------------------------------------------------------
     *  3.  getFileExtensions() – protected method, accessed via reflection
     * -------------------------------------------------------------------- */
    @Test
    public void getFileExtensionsReturnsPropertiesExtension() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFile.getAbsolutePath(),
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        m.setAccessible(true);
        String[] extensions = (String[]) m.invoke(provider);
        assertArrayEquals(new String[] { "properties" }, extensions);
    }

    /** --------------------------------------------------------------------
     *  4.  tryFileSystem() – includeFileSystem = true (should delegate to super)
     * -------------------------------------------------------------------- */
    @Test
    public void tryFileSystemReturnsSourcesWhenIncludeFileSystemIsTrue() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFile.getAbsolutePath(),
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) m.invoke(provider, tempFileUri, 100);
        assertThat("tryFileSystem should return at least one source when includeFileSystem is true",
                   sources, is(not(empty())));

        ConfigSource cs = sources.get(0);
        assertEquals(TEST_VALUE, cs.getValue(TEST_KEY));
    }

    /** --------------------------------------------------------------------
     *  5.  tryFileSystem() – includeFileSystem = false (should return empty list)
     * -------------------------------------------------------------------- */
    @Test
    public void tryFileSystemReturnsEmptyWhenIncludeFileSystemIsFalse() throws Exception {
        // Use the static factory that forces includeFileSystem = false
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(tempFile.getAbsolutePath(),
                                                                 Thread.currentThread().getContextClassLoader());

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) m.invoke(provider, tempFileUri, 100);
        assertThat("tryFileSystem must return empty list when includeFileSystem is false", sources, is(empty()));
    }

    /** --------------------------------------------------------------------
     *  6.  loadConfigSource() – protected method, invoked via reflection
     * -------------------------------------------------------------------- */
    @Test
    public void loadConfigSourceCreatesPropertiesConfigSourceWithCorrectOrdinal() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFile.getAbsolutePath(),
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        ConfigSource cs = (ConfigSource) m.invoke(provider, tempFileUrl, 1234);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", cs);
        assertEquals("Ordinal supplied to loadConfigSource must be honoured",
                     1234, cs.getOrdinal());
        assertEquals(TEST_VALUE, cs.getValue(TEST_KEY));
    }

    /** --------------------------------------------------------------------
     *  7.  loadConfigSource() – error scenario (null URL should raise NPE)
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void loadConfigSourceWithNullUrlThrowsException() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFile.getAbsolutePath(),
                                                   Thread.currentThread().getContextClassLoader(),
                                                   true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        // This must throw NPE because the implementation (PropertiesConfigSource) expects a non‑null URL
        m.invoke(provider, null, 1);
    }

    /** --------------------------------------------------------------------
     *  8.  Static factory method resource() – includes file system
     * -------------------------------------------------------------------- */
    @Test
    public void staticResourceFactoryCreatesProviderWithFileSystemEnabled() {
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(tempFile.getAbsolutePath(),
                                                        Thread.currentThread().getContextClassLoader());

        // The provider must have loaded the file (includeFileSystem = true)
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertThat(sources, is(not(empty())));
        assertEquals(TEST_VALUE, sources.get(0).getValue(TEST_KEY));
    }

    /** --------------------------------------------------------------------
     *  9.  Static factory method classPathResource() – does NOT include file system
     * -------------------------------------------------------------------- */
    @Test
    public void staticClassPathResourceFactoryCreatesProviderWithoutFileSystem() {
        // Use a location that exists on the file system but NOT on the classpath;
        // the provider should therefore load nothing because includeFileSystem = false.
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(tempFile.getAbsolutePath(),
                                                                 Thread.currentThread().getContextClassLoader());

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertThat("When includeFileSystem is false, a plain file path should not be loaded", sources, is(empty()));
    }

    /** --------------------------------------------------------------------
     * 10.  Convenience static method propertiesSources()
     * -------------------------------------------------------------------- */
    @Test
    public void propertiesSourcesConvenienceMethodReturnsLoadedSources() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                tempFile.getAbsolutePath(),
                Thread.currentThread().getContextClassLoader());

        assertThat(sources, is(not(empty())));
        assertEquals(TEST_VALUE, sources.get(0).getValue(TEST_KEY));
    }

    /** --------------------------------------------------------------------
     * 11.  Convenience static method classPathSources()
     * -------------------------------------------------------------------- */
    @Test
    public void classPathSourcesConvenienceMethodRespectsIncludeFileSystemFlag() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(
                tempFile.getAbsolutePath(),
                Thread.currentThread().getContextClassLoader());

        // Because classPathSources uses classPathResource (includeFileSystem = false),
        // a pure file‑system location yields an empty list.
        assertThat(sources, is(empty()));
    }
}

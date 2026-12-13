package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /**
     * Helper that creates a temporary *.properties file with a single key/value pair.
     */
    private File createTempPropertiesFile(String fileName, String content) throws IOException {
        File file = tmpFolder.newFile(fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    /* -------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------- */

    @Test
    public void testConstructorLoadsExistingFile() throws Exception {
        File propFile = createTempPropertiesFile("app.properties", "foo=bar\n");
        String location = propFile.getAbsolutePath();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(null);
        assertNotNull("configSources list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        // The concrete PropertiesConfigSource implements ConfigSource and exposes the property.
        assertEquals("Property value must be read correctly", "bar", cs.getValue("foo"));
    }

    @Test
    public void testGetConfigSourcesIgnoresClassLoaderArgument() throws Exception {
        File propFile = createTempPropertiesFile("ignoreCL.properties", "a=1\n");
        String location = propFile.getAbsolutePath();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        // Pass a different (dummy) class loader – the result must be identical.
        ClassLoader dummyCL = new ClassLoader() {};
        List<ConfigSource> sources = provider.getConfigSources(dummyCL);

        assertEquals(1, sources.size());
        assertEquals("1", sources.get(0).getValue("a"));
    }

    @Test
    public void testGetFileExtensionsReturnsPropertiesOnly() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("dummy", Thread.currentThread().getContextClassLoader(), true);
        String[] extensions = provider.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        File propFile = createTempPropertiesFile("loadTest.properties", "x=42\n");
        URL url = propFile.toURI().toURL();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("dummy", Thread.currentThread().getContextClassLoader(), true);

        ConfigSource cs = provider.loadConfigSource(url, 100);
        assertNotNull(cs);
        assertEquals("42", cs.getValue("x"));
        // Ordinal is part of ConfigSource API; verify it is set.
        assertEquals(100, cs.getOrdinal());
    }

    @Test(expected = IOException.class)
    public void testLoadConfigSourceThrowsIOExceptionForUnreadablePath() throws Exception {
        // Create a directory and pass its URL – PropertiesConfigSource expects a file, not a directory.
        File dir = tmpFolder.newFolder("unreadableDir");
        URL url = dir.toURI().toURL();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("dummy", Thread.currentThread().getContextClassLoader(), true);

        // The constructor of PropertiesConfigSource will try to read the stream and fail,
        // propagating an IOException.
        provider.loadConfigSource(url, 200);
    }

    /* -------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullLocation() {
        new PropertiesConfigSourceProvider(null, Thread.currentThread().getContextClassLoader(), true);
    }

    @Test
    public void testConstructorWithNonExistingLocationReturnsEmptyList() {
        String bogusLocation = "/this/path/does/not/exist.properties";

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(bogusLocation, Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(null);
        assertNotNull(sources);
        assertTrue("When location does not exist, configSources should be empty", sources.isEmpty());
    }

    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsFalse() throws Exception {
        // Build provider with includeFileSystem = false
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("dummy", Thread.currentThread().getContextClassLoader(), false);

        URI anyUri = new URI("file:/does/not/matter");
        List<ConfigSource> result = provider.tryFileSystem(anyUri, 300);
        assertNotNull(result);
        assertTrue("Expected empty list when includeFileSystem is false", result.isEmpty());
    }

    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsTrueAndFileExists() throws Exception {
        File propFile = createTempPropertiesFile("fsEnabled.properties", "p=val\n");
        URI fileUri = propFile.toURI();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(propFile.getAbsolutePath(),
                        Thread.currentThread().getContextClassLoader(),
                        true);

        List<ConfigSource> result = provider.tryFileSystem(fileUri, 400);
        // The super implementation loads the file; we expect exactly one source.
        assertEquals(1, result.size());
        assertEquals("val", result.get(0).getValue("p"));
    }

    @Test
    public void testStaticFactoryResourceCreatesProviderWithIncludeFileSystemTrue() throws Exception {
        File propFile = createTempPropertiesFile("factoryRes.properties", "k=v\n");
        String location = propFile.getAbsolutePath();

        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(location, Thread.currentThread().getContextClassLoader());

        // Use reflection to read the private field 'includeFileSystem'
        java.lang.reflect.Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean flag = f.getBoolean(provider);
        assertTrue("resource() must set includeFileSystem to true", flag);
    }

    @Test
    public void testStaticFactoryClassPathResourceCreatesProviderWithIncludeFileSystemFalse() throws Exception {
        // Use a resource that lives on the classpath (src/test/resources)
        String location = "test-config.properties";
        // Ensure the resource exists – create it in the temporary folder and add it to the classloader's path.
        // For simplicity, we rely on the test resources already being present.
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(location, Thread.currentThread().getContextClassLoader());

        java.lang.reflect.Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean flag = f.getBoolean(provider);
        assertFalse("classPathResource() must set includeFileSystem to false", flag);
    }

    @Test
    public void testPropertiesSourcesConvenienceMethod() throws Exception {
        File propFile = createTempPropertiesFile("convenient.properties", "c=9\n");
        String location = propFile.getAbsolutePath();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location,
                Thread.currentThread().getContextClassLoader());

        assertEquals(1, sources.size());
        assertEquals("9", sources.get(0).getValue("c"));
    }

    @Test
    public void testClassPathSourcesConvenienceMethod() throws Exception {
        // Assume a test resource named 'classpath-test.properties' is present under src/test/resources.
        String location = "classpath-test.properties";

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location,
                Thread.currentThread().getContextClassLoader());

        // The file contains a single key/value pair: foo=bar
        assertEquals(1, sources.size());
        assertEquals("bar", sources.get(0).getValue("foo"));
    }
}

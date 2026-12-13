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

public class PropertiesConfigSourceProviderTest {

    private File tempPropFile;
    private File tempTxtFile;
    private final String PROP_KEY = "test.key";
    private final String PROP_VALUE = "testValue";

    @Before
    public void setUp() throws IOException {
        // a valid .properties file
        tempPropFile = File.createTempFile("test", ".properties");
        try (FileWriter writer = new FileWriter(tempPropFile)) {
            writer.write(PROP_KEY + "=" + PROP_VALUE + "\n");
        }
        // a file with a non‑supported extension
        tempTxtFile = File.createTempFile("test", ".txt");
        try (FileWriter writer = new FileWriter(tempTxtFile)) {
            writer.write("ignored=ignore\n");
        }
    }

    @After
    public void tearDown() {
        if (tempPropFile != null && tempPropFile.exists()) {
            tempPropFile.delete();
        }
        if (tempTxtFile != null && tempTxtFile.exists()) {
            tempTxtFile.delete();
        }
    }

    /*** 1.  Constructor & getConfigSources ***/
    @Test
    public void testConstructorLoadsPropertiesFileWhenFileSystemIncluded() {
        String location = tempPropFile.getAbsolutePath();
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull("Config sources list must not be null", sources);
        assertFalse("Config sources list should contain at least one source", sources.isEmpty());

        ConfigSource cs = sources.get(0);
        assertEquals("The property value must be read correctly", PROP_VALUE, cs.getValue(PROP_KEY));
    }

    @Test
    public void testConstructorIgnoresFileWhenExtensionNotSupported() {
        String location = tempTxtFile.getAbsolutePath(); // .txt is not a supported extension
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull(sources);
        assertTrue("No ConfigSource should be loaded for unsupported file extensions", sources.isEmpty());
    }

    @Test
    public void testConstructorWithNonExistingLocationReturnsEmptyList() {
        String location = "/non/existing/path/does-not-exist.properties";
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull(sources);
        assertTrue("Empty location must result in an empty config source list", sources.isEmpty());
    }

    /*** 2.  getFileExtensions (protected) ***/
    @Test
    public void testGetFileExtensionsReturnsProperties() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), true);
        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        m.setAccessible(true);
        String[] extensions = (String[]) m.invoke(provider);
        assertArrayEquals("File extensions must contain only \"properties\"", new String[]{"properties"}, extensions);
    }

    /*** 3.  loadConfigSource (protected) – normal case ***/
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), true);
        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        URL url = tempPropFile.toURI().toURL();

        ConfigSource cs = (ConfigSource) m.invoke(provider, url, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull("Returned ConfigSource must not be null", cs);
        assertEquals("Property value must be available through the loaded ConfigSource",
                PROP_VALUE, cs.getValue(PROP_KEY));
    }

    /*** 4.  loadConfigSource (protected) – IO exception for non‑existent URL ***/
    @Test(expected = IOException.class)
    public void testLoadConfigSourceThrowsIOExceptionForInvalidUrl() throws Throwable {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), true);
        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        // A URL that points to a non‑existent file
        URL badUrl = new URL("file:///this/does/not/exist.properties");
        try {
            m.invoke(provider, badUrl, ConfigSource.DEFAULT_ORDINAL);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // unwrap the cause – the test expects the original IOException
            throw ite.getCause();
        }
    }

    /*** 5.  tryFileSystem (protected) – includeFileSystem flag ***/
    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsTrueDelegatesToSuper() throws Exception {
        // Use a location that exists on the file‑system to make the super implementation able to load it
        String location = tempPropFile.getAbsolutePath();
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, Thread.currentThread().getContextClassLoader(), true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        m.setAccessible(true);
        URI uri = tempPropFile.toURI();
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) m.invoke(provider, uri, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(result);
        assertFalse("When includeFileSystem is true, tryFileSystem should return the loaded source", result.isEmpty());
    }

    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsFalseReturnsEmptyList() throws Exception {
        // The flag is false – the method must short‑circuit and return an empty list
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), false);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
        m.setAccessible(true);
        URI dummy = new URI("file:///any/path.properties");
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) m.invoke(provider, dummy, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(result);
        assertTrue("When includeFileSystem is false, tryFileSystem must return an empty list", result.isEmpty());
    }

    /*** 6.  Static factory methods ***/
    @Test
    public void testResourceFactoryCreatesProviderWithFileSystemIncluded() {
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(tempPropFile.getAbsolutePath(),
                        Thread.currentThread().getContextClassLoader());

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertFalse("resource(..) must load the properties file", sources.isEmpty());
        assertEquals("The loaded ConfigSource must contain the expected property",
                PROP_VALUE, sources.get(0).getValue(PROP_KEY));
    }

    @Test
    public void testClassPathResourceFactoryCreatesProviderWithoutFileSystem() {
        // Place a test properties file on the class‑path (using the same temporary file but loading it via class‑loader URL)
        // For simplicity we reuse the temporary file and load it through the class‑loader as a resource.
        // The file is added to the class‑path by using the system class loader's resource mechanism.
        // Since we cannot actually modify the class‑path at runtime, we verify the flag effect via tryFileSystem.
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(tempPropFile.getAbsolutePath(),
                        Thread.currentThread().getContextClassLoader());

        // The provider should *not* attempt a file‑system lookup – we test this via reflection on tryFileSystem
        try {
            Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("tryFileSystem", URI.class, int.class);
            m.setAccessible(true);
            List<ConfigSource> result = (List<ConfigSource>) m.invoke(provider, tempPropFile.toURI(),
                    ConfigSource.DEFAULT_ORDINAL);
            assertTrue("When created via classPathResource, tryFileSystem must return empty list", result.isEmpty());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /*** 7.  Convenience static methods returning List<ConfigSource> ***/
    @Test
    public void testPropertiesSourcesUsesResourceFactory() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                tempPropFile.getAbsolutePath(),
                Thread.currentThread().getContextClassLoader());

        assertFalse("propertiesSources should return a non‑empty list for a valid file", sources.isEmpty());
        assertEquals("Property value must be correctly read", PROP_VALUE, sources.get(0).getValue(PROP_KEY));
    }

    @Test
    public void testClassPathSourcesUsesClassPathResourceFactory() {
        // Similar limitation as the classPathResource test – we only verify that the method returns a list
        // (which may be empty if the file is not on the class‑path). The important part is that the call does not
        // throw and respects the factory method contract.
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(
                tempPropFile.getAbsolutePath(),
                Thread.currentThread().getContextClassLoader());

        // The result may be empty because the temporary file is not on the class‑path; the test ensures no exception.
        assertNotNull("classPathSources must never return null", sources);
    }
}

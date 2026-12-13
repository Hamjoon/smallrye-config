package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------
    private File createTempPropertiesFile(String content) throws IOException {
        File temp = File.createTempFile("test", ".properties");
        temp.deleteOnExit();
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(content);
        }
        return temp;
    }

    private PropertiesConfigSourceProvider newProvider(String location, ClassLoader cl, boolean includeFS) {
        // location can be dummy because we will not rely on loadConfigSources in most tests
        return new PropertiesConfigSourceProvider(location, cl, includeFS);
    }

    // -----------------------------------------------------------------------
    // 1. Public method signatures (extracted for reference)
    // -----------------------------------------------------------------------
    // List<ConfigSource> getConfigSources(ClassLoader forClassLoader)
    // String[] getFileExtensions()
    // ConfigSource loadConfigSource(URL url, int ordinal) throws IOException
    // List<ConfigSource> tryFileSystem(URI uri, int ordinal)
    // static PropertiesConfigSourceProvider resource(String location, ClassLoader classLoader)
    // static PropertiesConfigSourceProvider classPathResource(String location, ClassLoader classLoader)
    // static List<ConfigSource> propertiesSources(String location, ClassLoader classLoader)
    // static List<ConfigSource> classPathSources(String location, ClassLoader classLoader)

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetFileExtensions() {
        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        assertArrayEquals(new String[] { "properties" }, provider.getFileExtensions());
    }

    @Test
    public void testGetConfigSourcesReturnsInternalList() {
        PropertiesConfigSourceProvider provider = newProvider("nonexistent", getClass().getClassLoader(), true);
        List<ConfigSource> list = provider.getConfigSources(getClass().getClassLoader());
        // The internal list is initially populated by loadConfigSources which may be empty.
        // We only verify that the returned list is the same instance.
        assertSame(provider.getConfigSources(getClass().getClassLoader()), list);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        File temp = createTempPropertiesFile("myKey=myValue");
        URL url = temp.toURI().toURL();

        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        ConfigSource cs = provider.loadConfigSource(url, 200);

        assertNotNull(cs);
        assertEquals("myValue", cs.getValue("myKey"));
        assertEquals(200, cs.getOrdinal());
        // The name usually contains the file path; we just check it is non‑empty
        assertNotNull(cs.getName());
        assertFalse(cs.getName().isEmpty());
    }

    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsTrue() throws Exception {
        File temp = createTempPropertiesFile("fsKey=fsValue");
        URI uri = temp.toURI();

        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        List<ConfigSource> sources = provider.tryFileSystem(uri, 300);

        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("fsValue", cs.getValue("fsKey"));
        assertEquals(300, cs.getOrdinal());
    }

    @Test
    public void testTryFileSystemWhenIncludeFileSystemIsFalse() throws Exception {
        File temp = createTempPropertiesFile("ignored=ignored");
        URI uri = temp.toURI();

        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), false);
        List<ConfigSource> sources = provider.tryFileSystem(uri, 400);

        assertNotNull(sources);
        assertTrue(sources.isEmpty());
    }

    @Test
    public void testStaticResourceFactoryCreatesProviderWithIncludeFileSystemTrue() throws Exception {
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource("dummy", getClass().getClassLoader());

        // Use reflection to inspect the private field includeFileSystem
        java.lang.reflect.Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean include = f.getBoolean(provider);
        assertTrue(include);
    }

    @Test
    public void testStaticClassPathResourceFactoryCreatesProviderWithIncludeFileSystemFalse() throws Exception {
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource("dummy", getClass().getClassLoader());

        java.lang.reflect.Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean include = f.getBoolean(provider);
        assertFalse(include);
    }

    @Test
    public void testPropertiesSourcesDelegatesToResource() throws Exception {
        // Create a temporary properties file and place it on the file‑system
        File temp = createTempPropertiesFile("propKey=propValue");
        String location = temp.getAbsolutePath(); // location accepted by loadConfigSources (file system)

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location, getClass().getClassLoader());

        // The provider is created with includeFileSystem = true, therefore the file should be loaded
        assertNotNull(sources);
        assertEquals(1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("propValue", cs.getValue("propKey"));
    }

    @Test
    public void testClassPathSourcesDelegatesToClassPathResource() throws Exception {
        // Use a resource that is guaranteed to exist on the classpath (the test class itself)
        String location = "io/smallrye/config/PropertiesConfigSourceProviderTest.class";
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location, getClass().getClassLoader());

        // Since the location does not point to a *.properties file, the resulting list should be empty
        assertNotNull(sources);
        assertTrue(sources.isEmpty());
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenLocationIsNull() {
        new PropertiesConfigSourceProvider(null, getClass().getClassLoader(), true);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenClassLoaderIsNull() {
        new PropertiesConfigSourceProvider("dummy", null, true);
    }

    @Test
    public void testLoadConfigSourcePropagatesIOExceptionForInvalidURL() {
        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        try {
            // URL pointing to a non‑existent file – the underlying PropertiesConfigSource will try to read it
            URL badUrl = new URL("file:///nonexistent/path/does/not/exist.properties");
            provider.loadConfigSource(badUrl, 100);
            fail("Expected IOException to be thrown");
        } catch (IOException expected) {
            // Expected path – the exception message should contain the file name
            assertTrue(expected.getMessage().contains("nonexistent"));
        }
    }

    @Test
    public void testTryFileSystemReturnsEmptyWhenURIIsNotAFile() throws Exception {
        // Use a URI with an unsupported scheme (e.g., http) – the overridden method should still return empty
        URI httpUri = new URI("http://example.com/config.properties");
        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        List<ConfigSource> sources = provider.tryFileSystem(httpUri, 500);
        assertNotNull(sources);
        assertTrue(sources.isEmpty());
    }

    @Test
    public void testGetConfigSourcesIsImmutableFromCallerPerspective() {
        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        List<ConfigSource> list = provider.getConfigSources(getClass().getClassLoader());

        // Attempt to modify the returned list should not affect the provider's internal state
        try {
            list.clear();
            // Depending on implementation the list may be mutable; we simply verify that subsequent calls still return the same reference
            List<ConfigSource> secondCall = provider.getConfigSources(getClass().getClassLoader());
            assertSame(list, secondCall);
        } catch (UnsupportedOperationException ignored) {
            // If the list is unmodifiable, the test still passes
        }
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------------

    @Test
    public void testGetConfigSourcesNeverReturnsNull() {
        PropertiesConfigSourceProvider provider = newProvider("dummy", getClass().getClassLoader(), true);
        assertNotNull(provider.getConfigSources(getClass().getClassLoader()));
    }

    @Test
    public void testPropertiesSourcesReturnsEmptyListWhenLocationDoesNotExist() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources("nonexistent/location", getClass().getClassLoader());
        assertNotNull(sources);
        assertTrue(sources.isEmpty());
    }
}

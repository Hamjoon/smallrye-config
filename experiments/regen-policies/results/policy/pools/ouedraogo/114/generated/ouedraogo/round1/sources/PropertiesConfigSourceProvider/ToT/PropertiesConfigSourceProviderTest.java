package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    private File tempFile;
    private URL tempUrl;
    private final ClassLoader cl = Thread.currentThread().getContextClassLoader();

    /** ------------------------------------------------------------
     *  Helper: creates a temporary *.properties file containing a single
     *  key/value pair (foo=bar) and stores its URL for the tests.
     *  ------------------------------------------------------------ */
    @Before
    public void createTempPropertiesFile() throws IOException {
        tempFile = File.createTempFile("test", ".properties");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tempFile), "UTF-8")) {
            w.write("foo=bar\n");
        }
        tempUrl = tempFile.toURI().toURL();
    }

    @After
    public void deleteTempFile() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** ------------------------------------------------------------
     *  Exposes the protected loadConfigSource method of the class under
     *  test so that it can be called directly from the test suite.
     *  ------------------------------------------------------------ */
    private static class ExposedProvider extends PropertiesConfigSourceProvider {
        ExposedProvider(String location, ClassLoader cl, boolean includeFileSystem) {
            super(location, cl, includeFileSystem);
        }

        ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }

        List<ConfigSource> exposeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    /** ------------------------------------------------------------
     *  1) Constructor & getConfigSources – happy path (file system
     *  inclusion enabled)
     *  ------------------------------------------------------------ */
    @Test
    public void testConstructorAndGetConfigSources_fileSystemIncluded() {
        // location can be the absolute path of the temporary file
        String location = tempFile.getAbsolutePath();

        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(location, cl, true);

        List<ConfigSource> sources = provider.getConfigSources(cl);
        assertNotNull("Config sources list must not be null", sources);
        assertEquals("Exactly one config source should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("foo", cs.getValue("foo"));
        assertEquals("bar", cs.getValue("foo"));
    }

    /** ------------------------------------------------------------
     *  2) getFileExtensions – must return only “properties”
     *  ------------------------------------------------------------ */
    @Test
    public void testGetFileExtensions() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("dummy", cl, true);
        String[] extensions = provider.getFileExtensions();
        assertArrayEquals(new String[]{"properties"}, extensions);
    }

    /** ------------------------------------------------------------
     *  3) loadConfigSource – protected method exercised via subclass.
     *  ------------------------------------------------------------ */
    @Test
    public void testLoadConfigSource() throws Exception {
        ExposedProvider provider = new ExposedProvider("unused", cl, true);
        ConfigSource cs = provider.exposeLoadConfigSource(tempUrl, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull("Loaded ConfigSource must not be null", cs);
        assertEquals("foo", cs.getValue("foo"));
        assertEquals("bar", cs.getValue("foo"));
    }

    /** ------------------------------------------------------------
     *  4) tryFileSystem – includeFileSystem = true → delegate to super.
     *  ------------------------------------------------------------ */
    @Test
    public void testTryFileSystem_included() {
        ExposedProvider provider = new ExposedProvider("unused", cl, true);
        List<ConfigSource> sources = provider.exposeTryFileSystem(tempFile.toURI(), ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(sources);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals("bar", cs.getValue("foo"));
    }

    /** ------------------------------------------------------------
     *  5) tryFileSystem – includeFileSystem = false → empty list.
     *  ------------------------------------------------------------ */
    @Test
    public void testTryFileSystem_excluded() {
        ExposedProvider provider = new ExposedProvider("unused", cl, false);
        List<ConfigSource> sources = provider.exposeTryFileSystem(tempFile.toURI(), ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(sources);
        assertTrue("When file‑system loading is disabled the list must be empty", sources.isEmpty());
    }

    /** ------------------------------------------------------------
     *  6) static factory method resource() – must create a provider
     *  with includeFileSystem = true.
     *  ------------------------------------------------------------ */
    @Test
    public void testStaticFactory_resource() throws Exception {
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(tempFile.getAbsolutePath(), cl);
        assertTrue("resource() must enable file‑system loading", getIncludeFileSystemFlag(provider));
    }

    /** ------------------------------------------------------------
     *  7) static factory method classPathResource() – must create a
     *  provider with includeFileSystem = false.
     *  ------------------------------------------------------------ */
    @Test
    public void testStaticFactory_classPathResource() throws Exception {
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(tempFile.getAbsolutePath(), cl);
        assertFalse("classPathResource() must disable file‑system loading", getIncludeFileSystemFlag(provider));
    }

    /** ------------------------------------------------------------
     *  8) static helper propertiesSources() – delegates to resource().
     *  ------------------------------------------------------------ */
    @Test
    public void testStaticHelper_propertiesSources() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                tempFile.getAbsolutePath(), cl);
        assertEquals(1, sources.size());
        assertEquals("bar", sources.get(0).getValue("foo"));
    }

    /** ------------------------------------------------------------
     *  9) static helper classPathSources() – delegates to classPathResource().
     *  ------------------------------------------------------------ */
    @Test
    public void testStaticHelper_classPathSources() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(
                tempFile.getAbsolutePath(), cl);
        // classPathSources disables file‑system, therefore no source is loaded
        assertTrue("No config source should be loaded when class‑path only is used with a file system location",
                sources.isEmpty());
    }

    /** ------------------------------------------------------------
     *  Reflection utility: reads the private final field includeFileSystem.
     *  ------------------------------------------------------------ */
    private static boolean getIncludeFileSystemFlag(PropertiesConfigSourceProvider provider) throws Exception {
        Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        return f.getBoolean(provider);
    }
}

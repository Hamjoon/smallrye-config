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

    private File tempFile;
    private String tempFileUrlString;
    private URL tempFileUrl;
    private URI tempFileUri;
    private final String PROP_KEY = "my.prop";
    private final String PROP_VALUE = "hello";

    @Before
    public void setUp() throws IOException {
        // Create a temporary .properties file
        tempFile = File.createTempFile("test", ".properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(PROP_KEY + "=" + PROP_VALUE + "\n");
        }
        tempFileUrl = tempFile.toURI().toURL();
        tempFileUrlString = tempFileUrl.toString();
        tempFileUri = tempFile.toURI();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verify that the provider loads a properties file from the file system when
     * {@code includeFileSystem} is true.
     */
    @Test
    public void testLoadConfigSourcesFromFileSystem_IncludingFileSystem() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull("Config source list must not be null", sources);
        assertEquals("Exactly one config source should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Property value must match", PROP_VALUE, cs.getValue(PROP_KEY));
        // The ordinal used by the loader defaults to ConfigSource.DEFAULT_ORDINAL
        assertEquals(ConfigSource.DEFAULT_ORDINAL, cs.getOrdinal());
    }

    /**
     * Verify that the provider does NOT load from the file system when
     * {@code includeFileSystem} is false. In this case the location is a file URL,
     * therefore the fallback to class‑path (which does not contain the file) yields
     * an empty list.
     */
    @Test
    public void testLoadConfigSourcesFromFileSystem_ExcludingFileSystem() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        false);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull(sources);
        // No source should be found because the file system is excluded
        assertTrue("Config source list should be empty when file system is excluded", sources.isEmpty());
    }

    /**
     * The {@code getFileExtensions()} method must return a single-element array
     * containing the string {@code "properties"}.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        true);

        String[] extensions = provider.getFileExtensions();
        assertNotNull(extensions);
        assertArrayEquals(new String[] { "properties" }, extensions);
    }

    /**
     * Directly test the protected {@code loadConfigSource(URL,int)} method via
     * reflection. The method must return a {@link PropertiesConfigSource}
     * instance with the supplied ordinal.
     */
    @Test
    public void testLoadConfigSourceViaReflection() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        true);

        Method loadMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);
        int testOrdinal = 12345;
        ConfigSource cs = (ConfigSource) loadMethod.invoke(provider, tempFileUrl, testOrdinal);

        assertNotNull("Loaded ConfigSource must not be null", cs);
        assertEquals("Ordinal must be the one supplied to loadConfigSource", testOrdinal, cs.getOrdinal());
        assertEquals("Property value must be correctly read", PROP_VALUE, cs.getValue(PROP_KEY));
    }

    /**
     * Verify the behaviour of the overridden {@code tryFileSystem} method.
     * When {@code includeFileSystem} is true, it should delegate to the superclass
     * implementation and return a non‑empty list for a valid file URI.
     * When {@code includeFileSystem} is false, it must return an empty list.
     */
    @Test
    public void testTryFileSystemBehaviour() throws Exception {
        // Provider with file‑system inclusion
        PropertiesConfigSourceProvider withFs =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        true);
        Method tryFsMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFsMethod.setAccessible(true);
        List<ConfigSource> resultWithFs = (List<ConfigSource>) tryFsMethod.invoke(withFs, tempFileUri, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(resultWithFs);
        assertEquals(1, resultWithFs.size());
        ConfigSource cs = resultWithFs.get(0);
        assertEquals(PROP_VALUE, cs.getValue(PROP_KEY));

        // Provider without file‑system inclusion
        PropertiesConfigSourceProvider withoutFs =
                new PropertiesConfigSourceProvider(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader(),
                        false);
        List<ConfigSource> resultWithoutFs = (List<ConfigSource>) tryFsMethod.invoke(withoutFs, tempFileUri, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull(resultWithoutFs);
        assertTrue("Result must be empty when file‑system is excluded", resultWithoutFs.isEmpty());
    }

    /**
     * Test the static factory methods {@code resource} and {@code classPathResource}
     * to ensure they create providers with the correct {@code includeFileSystem}
     * flag.
     */
    @Test
    public void testStaticFactoryMethods() throws Exception {
        // resource() should include the file system
        PropertiesConfigSourceProvider providerFromResource =
                PropertiesConfigSourceProvider.resource(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader());
        Method tryFsMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFsMethod.setAccessible(true);
        List<ConfigSource> fromResource = (List<ConfigSource>) tryFsMethod.invoke(providerFromResource, tempFileUri, ConfigSource.DEFAULT_ORDINAL);
        assertEquals(1, fromResource.size());

        // classPathResource() must NOT include the file system
        PropertiesConfigSourceProvider providerFromClassPath =
                PropertiesConfigSourceProvider.classPathResource(tempFileUrlString,
                        Thread.currentThread().getContextClassLoader());
        List<ConfigSource> fromClassPath = (List<ConfigSource>) tryFsMethod.invoke(providerFromClassPath, tempFileUri, ConfigSource.DEFAULT_ORDINAL);
        assertTrue("Class‑path provider must not load from the file system", fromClassPath.isEmpty());
    }

    /**
     * Verify that the convenience static methods {@code propertiesSources}
     * and {@code classPathSources} delegate correctly to the corresponding
     * provider instances.
     */
    @Test
    public void testConvenienceStaticMethods() {
        // propertiesSources should behave like resource()
        List<ConfigSource> list1 = PropertiesConfigSourceProvider
                .propertiesSources(tempFileUrlString, Thread.currentThread().getContextClassLoader());
        assertEquals(1, list1.size());
        assertEquals(PROP_VALUE, list1.get(0).getValue(PROP_KEY));

        // classPathSources should behave like classPathResource()
        List<ConfigSource> list2 = PropertiesConfigSourceProvider
                .classPathSources(tempFileUrlString, Thread.currentThread().getContextClassLoader());
        assertTrue("classPathSources should be empty because the location is not on the class‑path", list2.isEmpty());
    }
}

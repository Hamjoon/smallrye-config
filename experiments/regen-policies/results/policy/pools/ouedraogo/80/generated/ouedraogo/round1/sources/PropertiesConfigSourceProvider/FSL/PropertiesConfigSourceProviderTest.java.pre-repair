package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    /**
     * Helper that creates a temporary {@code .properties} file containing a single
     * key/value pair and returns its {@link URL}.
     */
    private URL createTempPropertiesFile(String key, String value) throws IOException {
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(key + "=" + value + System.lineSeparator());
        }
        return tempFile.toURI().toURL();
    }

    /**
     * Verify that the {@code resource(...)} factory creates a provider that
     * includes the file‑system lookup (i.e. {@code includeFileSystem == true}).
     */
    @Test
    public void testResourceFactoryCreatesProviderWithFileSystemEnabled() throws Exception {
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource("anyLocation", getClass().getClassLoader());

        // access the private field 'includeFileSystem' via reflection
        Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean includeFs = (boolean) f.get(provider);
        assertTrue("resource() should enable file‑system lookup", includeFs);
    }

    /**
     * Verify that the {@code classPathResource(...)} factory creates a provider
     * that does **not** include the file‑system lookup.
     */
    @Test
    public void testClassPathResourceFactoryCreatesProviderWithoutFileSystem() throws Exception {
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource("anyLocation", getClass().getClassLoader());

        Field f = PropertiesConfigSourceProvider.class.getDeclaredField("includeFileSystem");
        f.setAccessible(true);
        boolean includeFs = (boolean) f.get(provider);
        assertFalse("classPathResource() should disable file‑system lookup", includeFs);
    }

    /**
     * Load a real properties file from the file‑system and verify that the
     * resulting {@link ConfigSource} contains the expected property.
     */
    @Test
    public void testGetConfigSourcesLoadsFileSystemPropertiesWhenEnabled() throws Exception {
        // Create a temporary properties file with a known key/value
        URL url = createTempPropertiesFile("my.key", "myValue");

        // The location string accepted by the loader can be a URI string.
        String location = url.toURI().toString();

        // Build a provider that is allowed to read from the file‑system
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location, null, true);
        List<ConfigSource> sources = provider.getConfigSources(null);

        // At least one source must be present
        assertFalse("Config sources should not be empty when file exists", sources.isEmpty());

        // Find the source that contains our key and assert the value
        ConfigSource found = null;
        for (ConfigSource cs : sources) {
            if (cs.getProperties().containsKey("my.key")) {
                found = cs;
                break;
            }
        }
        assertNotNull("The loaded ConfigSource should contain the key 'my.key'", found);
        assertEquals("myValue", found.getValue("my.key"));
    }

    /**
     * The convenience static method {@code propertiesSources(...)} must delegate
     * to {@code resource(...)} and therefore return the same list of sources.
     */
    @Test
    public void testPropertiesSourcesConvenienceMethod() throws Exception {
        URL url = createTempPropertiesFile("foo", "bar");
        String location = url.toURI().toString();

        List<ConfigSource> viaProvider = new PropertiesConfigSourceProvider(location, null, true)
                .getConfigSources(null);
        List<ConfigSource> viaStatic = PropertiesConfigSourceProvider.propertiesSources(location, null);

        assertEquals("Both ways of obtaining sources must yield the same size", viaProvider.size(), viaStatic.size());
        // Simple sanity check that the first source contains the expected property
        assertEquals("bar", viaStatic.get(0).getValue("foo"));
    }

    /**
     * When the provider is created with {@code includeFileSystem == false},
     * a location that points to a plain file on the file‑system must **not**
     * be loaded. In that case the returned list is empty.
     */
    @Test
    public void testClassPathSourcesDoNotLoadFileSystemWhenDisabled() throws Exception {
        URL url = createTempPropertiesFile("unused", "value");
        String location = url.toURI().toString();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location, null);
        assertTrue("No ConfigSource should be loaded when file‑system lookup is disabled", sources.isEmpty());
    }

    /**
     * Directly invoke the protected {@code loadConfigSource(...)} method via
     * reflection and ensure that it creates an instance of {@link PropertiesConfigSource}.
     */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        URL url = createTempPropertiesFile("a", "b");

        // Use the public constructor but we do not care about the location,
        // we will call the protected method directly.
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider("doesNotMatter", null, true);

        Method m = PropertiesConfigSourceProvider.class.getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        Object result = m.invoke(provider, url, 123);

        assertNotNull("Result of loadConfigSource must not be null", result);
        assertEquals("Result should be an instance of PropertiesConfigSource",
                "io.smallrye.config.PropertiesConfigSource", result.getClass().getName());
        // The ordinal we passed must be honoured
        ConfigSource cs = (ConfigSource) result;
        assertEquals(123, cs.getOrdinal());
    }
}

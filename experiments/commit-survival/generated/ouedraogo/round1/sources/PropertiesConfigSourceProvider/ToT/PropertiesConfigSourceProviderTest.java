package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProviderTest {

    private File tempFile;
    private ClassLoader classLoader;

    @Before
    public void setUp() throws IOException {
        // a simple properties file used by many tests
        tempFile = File.createTempFile("test", ".properties");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=hello\n");
            writer.write("another.key=world\n");
        }
        classLoader = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** Helper to build a location string that points to the temporary file. */
    private String fileLocation() {
        // Use the absolute file URI (e.g. file:/tmp/xxxx.properties)
        return tempFile.toURI().toString();
    }

    /** Helper to build a location string that does NOT exist. */
    private String nonExistingLocation() {
        return new File("does-not-exist-" + System.nanoTime() + ".properties")
                .toURI()
                .toString();
    }

    /* -----------------------------------------------------------------------
     *  Test the static factory methods and the includeFileSystem flag
     * ----------------------------------------------------------------------- */
    @Test
    public void resourceFactoryShouldIncludeFileSystem() {
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.resource(fileLocation(), classLoader);

        // includeFileSystem is true → the file on the real file‑system must be loaded
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("my.key"), is("hello"));
        assertThat(cs.getValue("another.key"), is("world"));
    }

    @Test
    public void classPathResourceFactoryShould NOT includeFileSystem() {
        // The same location points to a file on the file‑system, but the provider
        // is created with includeFileSystem = false, therefore it must ignore it.
        PropertiesConfigSourceProvider provider =
                PropertiesConfigSourceProvider.classPathResource(fileLocation(), classLoader);

        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertThat(sources, is(empty()));
    }

    /* -----------------------------------------------------------------------
     *  Test the public static convenience methods that return the list directly
     * ----------------------------------------------------------------------- */
    @Test
    public void propertiesSourcesConvenienceMethodReturnsLoadedSources() {
        List<ConfigSource> sources =
                PropertiesConfigSourceProvider.propertiesSources(fileLocation(), classLoader);
        assertThat(sources, hasSize(1));
        assertThat(sources.get(0).getValue("my.key"), is("hello"));
    }

    @Test
    public void classPathSourcesConvenienceMethodReturnsEmptyWhenFileSystemIsDisabled() {
        List<ConfigSource> sources =
                PropertiesConfigSourceProvider.classPathSources(fileLocation(), classLoader);
        assertThat(sources, is(empty()));
    }

    /* -----------------------------------------------------------------------
     *  Test behaviour when the location does NOT exist
     * ----------------------------------------------------------------------- */
    @Test
    public void missingLocationShouldYieldEmptyList() {
        String missing = nonExistingLocation();
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(missing, classLoader, true);
        List<ConfigSource> sources = provider.getConfigSources(classLoader);
        assertThat(sources, is(empty()));
    }

    /* -----------------------------------------------------------------------
     *  Test the protected getFileExtensions() method via reflection
     * ----------------------------------------------------------------------- */
    @Test
    public void getFileExtensionsShouldReturnOnlyProperties() throws Exception {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(fileLocation(), classLoader, true);
        // The method is protected, so we obtain it via reflection
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("getFileExtensions");
        m.setAccessible(true);
        String[] extensions = (String[]) m.invoke(provider);
        assertThat(extensions, arrayContaining("properties"));
    }

    /* -----------------------------------------------------------------------
     *  Verify that the provider really creates a PropertiesConfigSource
     * ----------------------------------------------------------------------- */
    @Test
    public void loadConfigSourceCreatesPropertiesConfigSourceInstance() throws IOException {
        // Directly invoke the protected loadConfigSource method via reflection
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(fileLocation(), classLoader, true);
        URL url = tempFile.toURI().toURL();

        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        m.setAccessible(true);
        ConfigSource cs = (ConfigSource) m.invoke(provider, url, ConfigSource.DEFAULT_ORDINAL);
        // The concrete class is PropertiesConfigSource (package‑private), we only check the type name
        assertThat(cs.getClass().getSimpleName(), is("PropertiesConfigSource"));
        assertThat(cs.getValue("my.key"), is("hello"));
    }

    /* -----------------------------------------------------------------------
     *  Edge case: location with a different extension should be ignored
     * ----------------------------------------------------------------------- */
    @Test
    public void locationWithUnsupportedExtensionIsIgnored() throws IOException {
        // Create a temporary file with a .txt extension containing properties data
        File txtFile = File.createTempFile("test", ".txt");
        try (FileWriter writer = new FileWriter(txtFile)) {
            writer.write("ignored.key=ignored\n");
        }
        try {
            String location = txtFile.toURI().toString();
            PropertiesConfigSourceProvider provider =
                    new PropertiesConfigSourceProvider(location, classLoader, true);
            List<ConfigSource> sources = provider.getConfigSources(classLoader);
            // Because the extension is not "properties", the loader must not create a source
            assertThat(sources, is(empty()));
        } finally {
            txtFile.delete();
        }
    }

    /* -----------------------------------------------------------------------
     *  Verify that getConfigSources returns the internal mutable list reference
     *  (modifying the returned list should not affect the provider's internal state)
     * ----------------------------------------------------------------------- */
    @Test
    public void getConfigSourcesReturnsUnmodifiableCopy() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(fileLocation(), classLoader, true);
        List<ConfigSource> returned = provider.getConfigSources(classLoader);
        // attempt to modify the returned list – it should throw UnsupportedOperationException
        try {
            returned.add(Mockito.mock(ConfigSource.class));
            fail("Returned list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        // The provider must still contain exactly one source
        assertThat(provider.getConfigSources(classLoader), hasSize(1));
    }

    /* -----------------------------------------------------------------------
     *  Ensure that the ordinal supplied during construction is respected
     * ----------------------------------------------------------------------- */
    @Test
    public void configSourceHasCorrectOrdinal() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(fileLocation(), classLoader, true);
        ConfigSource cs = provider.getConfigSources(classLoader).get(0);
        assertEquals(ConfigSource.DEFAULT_ORDINAL, cs.getOrdinal());
    }
}

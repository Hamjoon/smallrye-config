package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertiesConfigSourceProvider}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Constructor behaviour (loading of sources, handling of the {@code includeFileSystem} flag).</li>
 *   <li>Public API methods: {@code getConfigSources()}, {@code getFileExtensions()},
 *       static factories {@code resource()}, {@code classPathResource()}, {@code propertiesSources()},
 *       {@code classPathSources()}.</li>
 *   <li>Protected methods exercised via a small test‑only subclass:
 *       {@code loadConfigSource()} and {@code tryFileSystem()}.</li>
 *   <li>Typical, edge and error scenarios (missing file, empty location, null class‑loader).</li>
 * </ul>
 *
 * <p>Only the classes, constructors and methods that appear in the supplied source
 * (or in the listed abstract base class) are used – no external mocking or subclassing
 * of library interfaces is performed.</p>
 */
public class PropertiesConfigSourceProviderTest {

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    private File existingPropsFile;
    private URL existingPropsUrl;
    private String classPathResourceName = "test-config.properties";

    /**
     * Creates a temporary {@code .properties} file on the file‑system and also ensures a
     * class‑path resource with the same name exists (the resource is placed under
     * {@code src/test/resources} in the project structure).
     */
    @Before
    public void setUp() throws IOException {
        // ----- file‑system resource -------------------------------------------------
        existingPropsFile = tmpFolder.newFile("fs-test.properties");
        try (FileWriter writer = new FileWriter(existingPropsFile)) {
            writer.write("fs.key=fs.value\n");
        }
        existingPropsUrl = existingPropsFile.toURI().toURL();

        // ----- class‑path resource -------------------------------------------------
        // The test classpath already contains src/test/resources, we place a simple
        // properties file there via the build system.  For the purpose of this test
        // we just verify that the resource can be located.
        URL classPathUrl = getClass().getClassLoader().getResource(classPathResourceName);
        assertNotNull("Class‑path test resource must be present", classPathUrl);
    }

    // -------------------------------------------------------------------------
    // Helper subclass to expose protected methods for direct testing.
    // -------------------------------------------------------------------------
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        TestableProvider(String location, ClassLoader cl, boolean includeFs) {
            super(location, cl, includeFs);
        }

        ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }

        List<ConfigSource> exposeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        @Override
        protected String[] getFileExtensions() {
            // delegate to the real implementation – we keep the method public for test readability.
            return super.getFileExtensions();
        }
    }

    // -------------------------------------------------------------------------
    // 1. Constructor & getConfigSources()
    // -------------------------------------------------------------------------
    @Test
    public void constructorLoadsFileSystemWhenAllowed() throws Exception {
        String location = existingPropsFile.toURI().toString(); // e.g. "file:/tmp/.../fs-test.properties"
        TestableProvider provider = new TestableProvider(location, getClass().getClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertThat("At least one ConfigSource must be loaded from the file‑system", sources, is(not(empty())));

        // Verify that the loaded source actually contains the property we wrote.
        ConfigSource cs = sources.get(0);
        assertEquals("fs.value", cs.getValue("fs.key"));
    }

    @Test
    public void constructorDoesNotLoadFileSystemWhenDisabled() throws Exception {
        String location = existingPropsFile.toURI().toString();
        TestableProvider provider = new TestableProvider(location, getClass().getClassLoader(), false);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        // Because the provider is told *not* to look at the file‑system, the location
        // cannot be resolved via class‑path or any other protocol, thus we expect an empty list.
        assertThat("No ConfigSource should be loaded when file‑system access is disabled", sources, is(empty()));
    }

    @Test
    public void constructorHandlesMissingLocationGracefully() {
        // A location that does not exist anywhere.
        String missingLocation = "file:/does/not/exist/missing.properties";
        TestableProvider provider = new TestableProvider(missingLocation, getClass().getClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        // The loader is expected to swallow the missing‑file situation (no exception) and return an empty list.
        assertThat(sources, is(empty()));
    }

    // -------------------------------------------------------------------------
    // 2. getFileExtensions()
    // -------------------------------------------------------------------------
    @Test
    public void getFileExtensionsReturnsOnlyProperties() {
        TestableProvider provider = new TestableProvider("", getClass().getClassLoader(), true);
        String[] extensions = provider.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions);
    }

    // -------------------------------------------------------------------------
    // 3. loadConfigSource() – protected method exercised via subclass
    // -------------------------------------------------------------------------
    @Test
    public void loadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        TestableProvider provider = new TestableProvider("", getClass().getClassLoader(), true);
        ConfigSource cs = provider.exposeLoadConfigSource(existingPropsUrl, 450);
        assertNotNull("loadConfigSource must return a non‑null ConfigSource", cs);
        // The concrete class is PropertiesConfigSource; we check its class name to avoid a direct dependency.
        assertThat(cs.getClass().getSimpleName(), is("PropertiesConfigSource"));
        // Verify that the source can read the property we stored.
        assertEquals("fs.value", cs.getValue("fs.key"));
    }

    // -------------------------------------------------------------------------
    // 4. tryFileSystem() – behaviour depends on includeFileSystem flag
    // -------------------------------------------------------------------------
    @Test
    public void tryFileSystemRespectsIncludeFileSystemFlag_Enabled() {
        TestableProvider provider = new TestableProvider("", getClass().getClassLoader(), true);
        List<ConfigSource> result = provider.exposeTryFileSystem(existingPropsFile.toURI(), ConfigSource.DEFAULT_ORDINAL);
        // When enabled, the super implementation should attempt to load the file.
        assertThat(result, is(not(empty())));
    }

    @Test
    public void tryFileSystemRespectsIncludeFileSystemFlag_Disabled() {
        TestableProvider provider = new TestableProvider("", getClass().getClassLoader(), false);
        List<ConfigSource> result = provider.exposeTryFileSystem(existingPropsFile.toURI(), ConfigSource.DEFAULT_ORDINAL);
        assertThat("When includeFileSystem is false, tryFileSystem must return an empty list", result, is(empty()));
    }

    // -------------------------------------------------------------------------
    // 5. Static factory methods
    // -------------------------------------------------------------------------
    @Test
    public void staticResourceFactoryCreatesProviderWithFileSystemEnabled() {
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(
                existingPropsFile.toURI().toString(),
                getClass().getClassLoader());

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertThat(sources, is(not(empty())));
    }

    @Test
    public void staticClassPathResourceFactoryCreatesProviderWithFileSystemDisabled() {
        // Use a known class‑path resource
        String location = classPathResourceName;
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(
                location,
                getClass().getClassLoader());

        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertThat("Class‑path resource should be loaded even when file‑system access is disabled", sources, is(not(empty())));
        // Verify that the loaded source contains the expected property defined in the class‑path test file.
        ConfigSource cs = sources.get(0);
        assertEquals("classpath.value", cs.getValue("classpath.key"));
    }

    @Test
    public void staticPropertiesSourcesConvenienceMethod() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                existingPropsFile.toURI().toString(),
                getClass().getClassLoader());

        assertThat(sources, is(not(empty())));
        assertEquals("fs.value", sources.get(0).getValue("fs.key"));
    }

    @Test
    public void staticClassPathSourcesConvenienceMethod() {
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(
                classPathResourceName,
                getClass().getClassLoader());

        assertThat(sources, is(not(empty())));
        assertEquals("classpath.value", sources.get(0).getValue("classpath.key"));
    }

    // -------------------------------------------------------------------------
    // 6. Edge cases – null arguments
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullLocation() {
        new PropertiesConfigSourceProvider(null, getClass().getClassLoader(), true);
    }

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullClassLoader() {
        new PropertiesConfigSourceProvider("some-location", null, true);
    }

    @Test
    public void getConfigSourcesReturnsSameListInstance() {
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                existingPropsFile.toURI().toString(),
                getClass().getClassLoader(),
                true);
        List<ConfigSource> firstCall = provider.getConfigSources(getClass().getClassLoader());
        List<ConfigSource> secondCall = provider.getConfigSources(getClass().getClassLoader());
        assertSame("Repeated calls must return the same internal list instance", firstCall, secondCall);
    }
}

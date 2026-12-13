package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /** Simple {@link ConfigSource} implementation used by the test loader. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = props != null ? new HashMap<>(props) : Collections.emptyMap();
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete loader used for testing.  It allows us to control the file extensions and the
     * {@link #loadConfigSource(URL, int)} behaviour.
     */
    private static class TestLocationConfigSourceLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final boolean failOnMissing;

        TestLocationConfigSourceLoader(String[] extensions, boolean failOnMissing) {
            this.extensions = extensions != null ? extensions : new String[0];
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // For the purpose of the test we simply create a ConfigSource whose name is the URL string.
            return new SimpleConfigSource(url.toString(), ordinal, Collections.singletonMap("url", url.toString()));
        }

        /* Expose protected methods for testing */
        List<ConfigSource> publicLoadConfigSources(String location, int ordinal) {
            return loadConfigSources(location, ordinal);
        }

        List<ConfigSource> publicLoadConfigSources(String[] locations, int ordinal) {
            return loadConfigSources(locations, ordinal);
        }

        List<ConfigSource> publicTryFileSystem(URI uri, int ordinal) {
            return tryFileSystem(uri, ordinal);
        }

        List<ConfigSource> publicTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return tryClassPath(uri, ordinal, cl);
        }

        List<ConfigSource> publicTryJar(URI uri, int ordinal) {
            return tryJar(uri, ordinal);
        }

        List<ConfigSource> publicTryHttpResource(URI uri, int ordinal) {
            return tryHttpResource(uri, ordinal);
        }

        List<ConfigSource> publicTryProfiles(URI uri, ConfigSource main) {
            return tryProfiles(uri, main);
        }

        boolean publicValidExtension(Path p) {
            return validExtension(p);
        }

        boolean publicValidExtension(String s) {
            return validExtension(s);
        }

        static URI publicAddProfileName(URI uri, String profile, String ext) {
            return addProfileName(uri, profile, ext);
        }
    }

    private Path tempFile;
    private Path tempDir;
    private TestLocationConfigSourceLoader loader;

    @Before
    public void setUp() throws IOException {
        // Create temporary resources used by several tests
        tempFile = Files.createTempFile("test-config", ".properties");
        Files.write(tempFile, Collections.singletonList("key=value"));
        tempDir = Files.createTempDirectory("test-config-dir");
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
        if (tempDir != null && Files.isDirectory(tempDir)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }

    /*** ----------------------------------------------------------------------
     *  Basic public method extraction tests
     *  ----------------------------------------------------------------------*/

    @Test
    public void testLoadConfigSourcesWithNullLocationReturnsEmptyList() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.publicLoadConfigSources((String) null, 100);
        assertTrue("Result should be empty for null location", result.isEmpty());
    }

    @Test
    public void testLoadConfigSourcesWithEmptyArrayReturnsEmptyList() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.publicLoadConfigSources(new String[0], 200);
        assertTrue("Result should be empty for empty locations array", result.isEmpty());
    }

    @Test
    public void testLoadConfigSourcesUnsupportedSchemeThrowsException() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        String unsupportedLocation = "ftp://example.com/config.properties";
        try {
            loader.publicLoadConfigSources(unsupportedLocation, 100);
            fail("Expected IllegalArgumentException for unsupported scheme");
        } catch (IllegalArgumentException e) {
            // ConfigMessages.msg.schemeNotSupported produces IllegalArgumentException
            assertTrue(e.getMessage().contains("ftp"));
        }
    }

    /*** ----------------------------------------------------------------------
     *  validExtension tests (both overloads)
     *  ----------------------------------------------------------------------*/

    @Test
    public void testValidExtensionWithNoConfiguredExtensionsAcceptsAll() {
        loader = new TestLocationConfigSourceLoader(new String[0], false);
        assertTrue(loader.publicValidExtension("anyfile.xyz"));
        assertTrue(loader.publicValidExtension(Paths.get("anyfile.xyz")));
    }

    @Test
    public void testValidExtensionFiltersAccordingToConfiguredExtensions() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties", "yml"}, false);
        assertTrue(loader.publicValidExtension("config.properties"));
        assertTrue(loader.publicValidExtension("config.yml"));
        assertFalse(loader.publicValidExtension("config.txt"));
        assertFalse(loader.publicValidExtension(Paths.get("config.txt")));
    }

    /*** ----------------------------------------------------------------------
     *  tryFileSystem tests
     *  ----------------------------------------------------------------------*/

    @Test
    public void testTryFileSystemLoadsRegularFile() throws Exception {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        URI fileUri = tempFile.toUri();
        List<ConfigSource> sources = loader.publicTryFileSystem(fileUri, 100);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(fileUri.toString(), cs.getName());
        assertEquals(100, cs.getOrdinal());
    }

    @Test
    public void testTryFileSystemLoadsDirectoryAndFiltersByExtension() throws Exception {
        // Create two files inside the temporary directory
        Path file1 = Files.createFile(tempDir.resolve("a.properties"));
        Path file2 = Files.createFile(tempDir.resolve("b.txt"));
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        URI dirUri = tempDir.toUri();
        List<ConfigSource> sources = loader.publicTryFileSystem(dirUri, 150);
        // Only the *.properties file should be loaded
        assertEquals(1, sources.size());
        assertEquals(file1.toUri().toString(), sources.get(0).getName());
    }

    @Test
    public void testTryFileSystemMissingFileWithFailOnMissingTrueThrowsException() throws Exception {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, true);
        Path nonExistent = tempDir.resolve("does-not-exist.properties");
        URI uri = nonExistent.toUri();
        try {
            loader.publicTryFileSystem(uri, 200);
            fail("Expected IllegalArgumentException because file is missing and failOnMissingFile is true");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.failedToLoadResource
            assertTrue(e.getMessage().contains(nonExistent.toString()));
        }
    }

    /*** ----------------------------------------------------------------------
     *  addProfileName static helper tests
     *  ----------------------------------------------------------------------*/

    @Test
    public void testAddProfileNameForNormalFile() throws Exception {
        URI base = new URI("file:/etc/config.properties");
        URI profiled = TestLocationConfigSourceLoader.publicAddProfileName(base, "dev", "properties");
        assertEquals("file:/etc/config-dev.properties", profiled.toString());
    }

    @Test
    public void testAddProfileNameWhenFileHasNoExtension() throws Exception {
        URI base = new URI("file:/etc/config");
        URI profiled = TestLocationConfigSourceLoader.publicAddProfileName(base, "test", "properties");
        // Expected to append "-test" then ".properties"
        assertEquals("file:/etc/config-test.properties", profiled.toString());
    }

    @Test
    public void testAddProfileNameForJarScheme() throws Exception {
        URI jarUri = new URI("jar:file:/my.jar!/config.properties");
        URI profiled = TestLocationConfigSourceLoader.publicAddProfileName(jarUri, "prod", "properties");
        // The inner URI must have the profile name inserted, then wrapped again with jar:
        assertEquals("jar:file:/my.jar!/config-prod.properties", profiled.toString());
    }

    /*** ----------------------------------------------------------------------
     *  tryJar handling – valid and error paths
     *  ----------------------------------------------------------------------*/

    @Test
    public void testTryJarLoadsResourceWhenURLIsValid() throws Exception {
        // Create a temporary file and turn its path into a jar URI (simulating a jar entry)
        Path jarFile = Files.createTempFile("test", ".jar");
        // The jar URI format: jar:file:/path/to/jarfile.jar!/entry
        URI jarEntry = new URI("jar:" + jarFile.toUri().toString() + "!/test.properties");
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> sources = loader.publicTryJar(jarEntry, 300);
        // Even though the jar does not exist, consumeAsPath will attempt to open it and
        // our simple loader will still create a ConfigSource (the test focuses on the
        // code path, not on actual jar content).
        assertEquals(1, sources.size());
        assertEquals(jarEntry.toString(), sources.get(0).getName());
        Files.deleteIfExists(jarFile);
    }

    @Test
    public void testTryJarWithMalformedUriThrowsIllegalArgumentException() throws Exception {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        // Create a URI that cannot be converted to URL (illegal characters)
        URI bad = new URI("jar", "bad^^uri", null);
        try {
            loader.publicTryJar(bad, 400);
            fail("Expected IllegalArgumentException due to malformed URI");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /*** ----------------------------------------------------------------------
     *  tryHttpResource – valid extension triggers profile handling
     *  ----------------------------------------------------------------------*/

    @Test
    public void testTryHttpResourceLoadsMainAndProfileSources() throws Exception {
        // We use a dummy http URI; the loader does not perform real HTTP calls.
        URI httpUri = new URI("http://example.com/config.properties");
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> sources = loader.publicTryHttpResource(httpUri, 500);
        // The first source is the main ConfigSource, the second is the ConfigurableConfigSource that
        // will provide profile sources on demand.
        assertEquals(2, sources.size());
        assertEquals(httpUri.toString(), sources.get(0).getName());
        // The second element should be an instance of ConfigurableConfigSource
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    /*** ----------------------------------------------------------------------
     *  tryClassPath – fallback to unknown protocol handling
     *  ----------------------------------------------------------------------*/

    @Test
    public void testTryClassPathFallsBackWhenIllegalArgumentExceptionOccurs() throws Exception {
        // Use a URI with a scheme that ClassPathUtils.consumeAsPaths cannot handle,
        // forcing the fallback path.
        URI unknown = new URI("unknown:/some/resource.properties");
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> sources = loader.publicTryClassPath(unknown, 600, getClass().getClassLoader());
        // The fallback creates a ConfigurableConfigSource if a resource is found via
        // ClassLoader#getResources. Since the test resource does not exist, the list is empty.
        assertTrue(sources.isEmpty());
    }

    /*** ----------------------------------------------------------------------
     *  tryProfiles – ensure profile factory builds correct ordinal values
     *  ----------------------------------------------------------------------*/

    @Test
    public void testTryProfilesCreatesConfigurableConfigSourceWithCorrectPriority() throws Exception {
        URI base = new URI("file:/app/config.properties");
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        ConfigSource main = loader.loadConfigSource(base.toURL(), 700);
        List<ConfigSource> result = loader.publicTryProfiles(base, main);
        assertEquals(1, result.size());
        ConfigSource cfg = result.get(0);
        assertTrue(cfg instanceof ConfigurableConfigSource);
        // Verify that the priority exposed by the factory equals the main source ordinal
        ConfigurableConfigSource ccs = (ConfigurableConfigSource) cfg;
        OptionalInt priority = ccs.getFactory().getPriority();
        assertTrue(priority.isPresent());
        assertEquals(700, priority.getAsInt());
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case: empty extensions array – validExtension should always return true
     *  ----------------------------------------------------------------------*/

    @Test
    public void testValidExtensionWithEmptyExtensionArrayAlwaysTrue() {
        loader = new TestLocationConfigSourceLoader(new String[0], false);
        assertTrue(loader.publicValidExtension("anything.txt"));
        assertTrue(loader.publicValidExtension(Paths.get("anything.txt")));
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case: profile name insertion when filename ends with a slash (directory‑like)
     *  ----------------------------------------------------------------------*/

    @Test
    public void testAddProfileNameWhenPathEndsWithSlash() throws Exception {
        URI base = new URI("file:/path/to/dir/");
        URI profiled = TestLocationConfigSourceLoader.publicAddProfileName(base, "dev", "properties");
        // Expected: "/path/to/dir/-dev" (no extra dot)
        assertEquals("file:/path/to/dir/-dev", profiled.toString());
    }

    /*** ----------------------------------------------------------------------
     *  Verify that loadConfigSources (String) correctly delegates to the array version
     *  ----------------------------------------------------------------------*/

    @Test
    public void testLoadConfigSourcesStringDelegate() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.publicLoadConfigSources(tempFile.toString(), 800);
        assertEquals(1, result.size());
        assertEquals(tempFile.toUri().toString(), result.get(0).getName());
    }

    /*** ----------------------------------------------------------------------
     *  Verify that loadConfigSources (String, ClassLoader) delegates correctly
     *  ----------------------------------------------------------------------*/

    @Test
    public void testLoadConfigSourcesStringAndClassLoaderDelegate() {
        loader = new TestLocationConfigSourceLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.publicLoadConfigSources(tempFile.toString(), 900, getClass().getClassLoader());
        assertEquals(1, result.size());
        assertEquals(tempFile.toUri().toString(), result.get(0).getName());
    }
}

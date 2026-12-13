package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader.URIConverter;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /**
     * Very small {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties = new HashMap<>();

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            // put a dummy property so that the source is not empty
            properties.put("dummy", "value");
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

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Concrete loader used for the tests.  It loads only {@code *.properties}
     * files and creates {@link SimpleConfigSource} instances.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final boolean failOnMissing;

        TestLoader() {
            this(false);
        }

        TestLoader(boolean failOnMissing) {
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[]{"properties"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // In a real implementation we would read the URL.  For the test we just return a SimpleConfigSource.
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    private Path tempFile;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory with a valid properties file
        tempDir = Files.createTempDirectory("cfgTestDir");
        tempFile = Files.createTempFile(tempDir, "test", ".properties");
        Files.write(tempFile, Collections.singletonList("key=value"));
    }

    @After
    public void tearDown() throws IOException {
        if (tempFile != null) Files.deleteIfExists(tempFile);
        if (tempDir != null) Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignore) {
                    }
                });
    }

    /* ----------------------------------------------------------------------
     * 1. Public (protected) method extraction – listed for reference
     * ---------------------------------------------------------------------- */

    // protected boolean failOnMissingFile()
    // protected abstract String[] getFileExtensions()
    // protected abstract ConfigSource loadConfigSource(URL url, int ordinal) throws IOException
    // protected List<ConfigSource> loadConfigSources(String location, int ordinal)
    // protected List<ConfigSource> loadConfigSources(String location, int ordinal, ClassLoader cl)
    // protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal)
    // protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader cl)
    // protected List<ConfigSource> tryFileSystem(URI uri, int ordinal)
    // protected List<ConfigSource> tryClassPath(URI uri, int ordinal, ClassLoader cl)
    // protected List<ConfigSource> tryJar(URI uri, int ordinal)
    // protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader cl)
    // protected List<ConfigSource> tryHttpResource(URI uri, int ordinal)
    // private static URL toURL(URI uri)
    // private ConfigSource loadConfigSourceInternal(URL url, int ordinal)
    // private ConfigSource loadConfigSource(URI uri, int ordinal)
    // private List<ConfigSource> loadProfileConfigSource(URL url, int ordinal)
    // private List<ConfigSource> loadProfileConfigSource(URI uri, int ordinal)
    // private boolean validExtension(Path fileName)
    // private boolean validExtension(String resourceName)
    // private static URI addProfileName(URI uri, String profile, String fileExtension)
    // private static class URIConverter implements Converter<URI>
    // private ConfigurableConfigSource profileConfigSourceFactory(URI uri, int ordinal)
    // protected final class ConfigurableProfileConfigSourceFactory implements ProfileConfigSourceFactory { … }
    // protected final class ConfigSourcePathConsumer implements Consumer<Path> { … }
    // protected final class ConfigSourceClassPathConsumer implements Consumer<Path> { … }

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadConfigSources_nullLocation_returnsEmptyList() {
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue("Result should be empty for null location", result.isEmpty());
    }

    @Test
    public void testLoadConfigSources_emptyArray_returnsEmptyList() {
        TestLoader loader = new TestLoader();
        List<ConfigSource> result = loader.loadConfigSources(new String[0], 100);
        assertTrue("Result should be empty for empty locations array", result.isEmpty());
    }

    @Test
    public void testValidExtension_trueAndFalse() {
        TestLoader loader = new TestLoader();

        // true – matches .properties
        assertTrue(loader.validExtension("application.properties"));
        // false – does not match
        assertFalse(loader.validExtension("application.yaml"));
    }

    @Test
    public void testAddProfileName_nonJarUri() {
        URI base = URI.create("file:/config/application.properties");
        URI profiled = AbstractLocationConfigSourceLoader.addProfileName(base, "dev", "properties");
        assertEquals("file:/config/application-dev.properties", profiled.toString());
    }

    @Test
    public void testAddProfileName_jarUri() {
        // Simulate a jar URI: jar:file:/my.jar!/config/application.properties
        URI base = URI.create("jar:file:/my.jar!/config/application.properties");
        URI profiled = AbstractLocationConfigSourceLoader.addProfileName(base, "test", "properties");
        // Expected: jar:file:/my.jar!/config/application-test.properties
        assertEquals("jar:file:/my.jar!/config/application-test.properties", profiled.toString());
    }

    @Test
    public void testLoadConfigSources_fileScheme_regularFile() {
        TestLoader loader = new TestLoader();
        String location = tempFile.toUri().toString(); // e.g. file:/tmp/.../test123.properties
        List<ConfigSource> sources = loader.loadConfigSources(location, 200);

        // For a regular file we expect two ConfigSources:
        // 1) the main source
        // 2) the profile-config source factory wrapper
        assertEquals(2, sources.size());
        assertEquals(location, sources.get(0).getName());
        assertEquals(200, sources.get(0).getOrdinal());
        // The second element is a ConfigurableConfigSource (wrapper)
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testLoadConfigSources_directoryLoadsAllFiles() throws IOException {
        // Create two files with .properties extension inside the temporary directory
        Path file1 = Files.createTempFile(tempDir, "a", ".properties");
        Path file2 = Files.createTempFile(tempDir, "b", ".properties");
        Files.write(file1, Collections.singletonList("a=1"));
        Files.write(file2, Collections.singletonList("b=2"));

        TestLoader loader = new TestLoader();
        String location = tempDir.toUri().toString(); // directory URI
        List<ConfigSource> sources = loader.loadConfigSources(location, 300);

        // Each file produces two ConfigSources (main + profile wrapper) => 4 total
        assertEquals(4, sources.size());

        // Verify that each returned ConfigSource name ends with the file name we created
        List<String> names = new ArrayList<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertTrue(names.contains(file1.toUri().toString()));
        assertTrue(names.contains(file2.toUri().toString()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadConfigSources_unsupportedScheme_throws() {
        TestLoader loader = new TestLoader();
        // Use a made‑up scheme "ftp"
        loader.loadConfigSources("ftp://example.com/config.properties", 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMissingFile_failOnMissingFile_throws() {
        // Create a URI that points to a non‑existent file
        URI missing = Paths.get(System.getProperty("java.io.tmpdir"), "nonexistent-" + UUID.randomUUID() + ".properties")
                .toUri();

        TestLoader loader = new TestLoader(true); // failOnMissingFile = true
        // Direct call to the protected method via subclass
        loader.tryFileSystem(missing, 123);
    }

    @Test
    public void testTryHttpResource_validExtension() {
        TestLoader loader = new TestLoader();
        URI httpUri = URI.create("http://example.com/config/application.properties");
        List<ConfigSource> result = loader.tryHttpResource(httpUri, 400);

        // Expect main source + profile wrapper = 2
        assertEquals(2, result.size());
        assertEquals(httpUri.toString(), result.get(0).getName());
        assertTrue(result.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testTryHttpResource_invalidExtension_returnsEmpty() {
        TestLoader loader = new TestLoader();
        URI httpUri = URI.create("http://example.com/config/application.yaml"); // .yaml not accepted
        List<ConfigSource> result = loader.tryHttpResource(httpUri, 400);
        assertTrue("Should return empty list for unsupported extension", result.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadConfigSources_nullAndEmptyLocationsBothReturnEmpty() {
        TestLoader loader = new TestLoader();

        List<ConfigSource> nullResult = loader.loadConfigSources((String[]) null, 10);
        assertTrue(nullResult.isEmpty());

        List<ConfigSource> emptyResult = loader.loadConfigSources(new String[0], 10);
        assertTrue(emptyResult.isEmpty());
    }

    @Test
    public void testValidExtension_whenNoExtensionsConfigured_returnsTrueForAnything() {
        // Loader that returns an empty extension array
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                return new SimpleConfigSource(url.toString(), ordinal);
            }
        };

        assertTrue(loader.validExtension("anything.txt"));
        assertTrue(loader.validExtension("noextension"));
    }

    @Test
    public void testAddProfileName_whenFileHasNoExtension() {
        URI base = URI.create("file:/config/application");
        URI profiled = AbstractLocationConfigSourceLoader.addProfileName(base, "prod", "properties");
        // Expected: /config/application-prod.properties
        assertEquals("file:/config/application-prod.properties", profiled.toString());
    }

    @Test
    public void testAddProfileName_whenPathEndsWithSlash() {
        URI base = URI.create("file:/config/");
        URI profiled = AbstractLocationConfigSourceLoader.addProfileName(base, "test", "properties");
        // Expected: /config/-test (as there is no filename)
        assertEquals("file:/config/-test", profiled.toString());
    }
}

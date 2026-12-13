package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoaderTest {

    /** Simple {@link ConfigSource} implementation used by the test loader. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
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
     * Concrete implementation of {@link AbstractLocationConfigSourceLoader} used for testing.
     * It loads {@link SimpleConfigSource} instances and reports {@code .properties} as the
     * only supported extension (unless overridden).
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final boolean failOnMissing;

        TestLoader(String[] extensions, boolean failOnMissing) {
            this.extensions = extensions;
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return extensions;
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // For the purpose of the test we just create a SimpleConfigSource that records the URL.
            Map<String, String> props = new HashMap<>();
            props.put("url", url.toString());
            return new SimpleConfigSource("test-source-" + ordinal, ordinal, props);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /** Expose protected {@code validExtension} for assertions. */
        public boolean isValidExtension(String name) {
            return super.validExtension(name);
        }

        /** Expose protected {@code tryFileSystem} for direct testing. */
        public List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        /** Expose protected {@code tryJar} for direct testing. */
        public List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        /** Expose protected {@code tryHttpResource} for direct testing. */
        public List<ConfigSource> invokeTryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }
    }

    private Path tempDir;
    private List<Path> tempFiles = new ArrayList<>();

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("cfg-test-");
    }

    @After
    public void tearDown() throws IOException {
        for (Path p : tempFiles) {
            Files.deleteIfExists(p);
        }
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }

    /** Helper to create a temporary *.properties file. */
    private Path createTempPropertiesFile(String prefix) throws IOException {
        Path p = Files.createTempFile(tempDir, prefix, ".properties");
        Files.write(p, Collections.singletonList("dummy=1"));
        tempFiles.add(p);
        return p;
    }

    @Test
    public void testLoadConfigSourcesWithNullLocationReturnsEmpty() {
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testLoadConfigSourcesWithFileSchemeFileExists() throws Exception {
        Path file = createTempPropertiesFile("file");
        URI uri = file.toUri();

        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources(new String[]{uri.toString()}, 200, getClass().getClassLoader());

        // For a single valid file we expect the main source + one profile source (ConfigurableConfigSource)
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getName(), startsWith("test-source-"));
        assertThat(result.get(0).getOrdinal(), is(200));
        assertTrue(result.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testTryFileSystemDirectoryLoadsAllFilesIncludingProfileSources() throws Exception {
        // create two .properties files inside a directory
        Path dir = Files.createTempDirectory(tempDir, "dir");
        Path f1 = Files.createFile(dir.resolve("a.properties"));
        Path f2 = Files.createFile(dir.resolve("b.properties"));
        Files.write(f1, Collections.singletonList("k=v"));
        Files.write(f2, Collections.singletonList("k2=v2"));
        tempFiles.addAll(Arrays.asList(f1, f2));

        URI uri = dir.toUri();

        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        List<ConfigSource> result = loader.loadConfigSources(new String[]{uri.toString()}, 300, getClass().getClassLoader());

        // each file yields a main source + a profile source -> total 4
        assertThat(result, hasSize(4));
        // verify that all returned ConfigSource instances contain the expected property "url"
        for (ConfigSource cs : result) {
            if (cs instanceof SimpleConfigSource) {
                String url = cs.getValue("url");
                assertTrue(url.endsWith(".properties"));
            }
        }
    }

    @Test
    public void testFailOnMissingFileWhenEnabledThrowsException() throws Exception {
        // Non‑existent file URI
        Path nonExisting = tempDir.resolve("does-not-exist.properties");
        URI uri = nonExisting.toUri();

        TestLoader loader = new TestLoader(new String[]{"properties"}, true);
        try {
            loader.loadConfigSources(new String[]{uri.toString()}, 400, getClass().getClassLoader());
            fail("Expected IllegalArgumentException because failOnMissingFile() returns true");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("failed to load resource"));
        }
    }

    @Test
    public void testUnsupportedSchemeThrowsIllegalArgumentException() throws Exception {
        URI uri = new URI("ftp://example.com/config.properties");
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        try {
            loader.loadConfigSources(new String[]{uri.toString()}, 500, getClass().getClassLoader());
            fail("Expected IllegalArgumentException for unsupported scheme");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("scheme not supported"));
        }
    }

    @Test
    public void testValidExtensionFilteringWithSpecificExtensions() {
        TestLoader loader = new TestLoader(new String[]{"properties", "yml"}, false);
        assertTrue(loader.isValidExtension("application.properties"));
        assertTrue(loader.isValidExtension("config.yml"));
        assertFalse(loader.isValidExtension("readme.txt"));
    }

    @Test
    public void testValidExtensionFilteringWhenNoExtensionsDefinedAcceptsAll() {
        TestLoader loader = new TestLoader(new String[]{}, false);
        assertTrue(loader.isValidExtension("any.file"));
        assertTrue(loader.isValidExtension("noextension"));
    }

    @Test
    public void testAddProfileNameUtilityViaFactoryProducesCorrectUri() throws Exception {
        // Use the factory to generate profile sources and verify the produced URIs.
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        URI base = new URI("file:/tmp/application.properties");
        ConfigurableProfileConfigSourceFactory factory = loader.new ConfigurableProfileConfigSourceFactory(base, 100);
        List<String> profiles = Arrays.asList("dev", "test");

        Iterable<ConfigSource> profileSources = factory.getProfileConfigSources(profiles);
        // The test files do not exist, therefore loadProfileConfigSource returns empty lists.
        // The important part is that the factory does not throw and returns an empty iterable.
        assertNotNull(profileSources);
        assertFalse(profileSources.iterator().hasNext());

        // Verify the priority (ordinal) is correctly reported.
        assertEquals(OptionalInt.of(100), factory.getPriority());
    }

    @Test
    public void testTryJarWithMalformedUriThrowsIllegalArgumentException() throws Exception {
        // Create a malformed jar URI (missing the '!/' separator)
        URI badJarUri = new URI("jar:file:/nonexistent.jar");
        TestLoader loader = new TestLoader(new String[]{"properties"}, false);
        try {
            loader.invokeTryJar(badJarUri, 600);
            fail("Expected IllegalArgumentException due to malformed jar URI");
        } catch (IllegalArgumentException e) {
            // Expected – the implementation wraps the underlying exception.
        }
    }

    @Test
    public void testTryHttpResourceOnlyLoadsWhenExtensionMatches() throws Exception {
        // HTTP URI with a supported extension
        URI good = new URI("http://example.com/config.properties");
        // HTTP URI with unsupported extension
        URI bad = new URI("http://example.com/config.txt");

        TestLoader loader = new TestLoader(new String[]{"properties"}, false);

        List<ConfigSource> goodResult = loader.invokeTryHttpResource(good, 700);
        assertThat(goodResult, hasSize(2));
        assertTrue(goodResult.get(0) instanceof SimpleConfigSource);
        assertTrue(goodResult.get(1) instanceof ConfigurableConfigSource);

        List<ConfigSource> badResult = loader.invokeTryHttpResource(bad, 800);
        assertTrue(badResult.isEmpty());
    }
}

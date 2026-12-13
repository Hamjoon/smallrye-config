package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit‑4 test suite for {@link AbstractLocationConfigSourceLoader}.
 *
 * The tests use a concrete subclass {@link TestLoader} that supplies the
 * minimal abstract contract (file extensions and {@code loadConfigSource}).
 * Real {@link ConfigSource} objects are created – no mocking framework is used.
 */
public class AbstractLocationConfigSourceLoaderTest {

    private TestLoader loader;
    private Path tempFile;
    private Path tempDir;
    private Path matchingFileInDir;
    private Path nonMatchingFileInDir;

    /** Simple {@link ConfigSource} implementation used by the test loader. */
    private static final class SimpleConfigSource implements ConfigSource {
        private final URL url;
        private final int ordinal;

        SimpleConfigSource(URL url, int ordinal) {
            this.url = url;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "simple:" + url;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /** Concrete loader used for all tests. */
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
            // In real life an IOException may be thrown – here we simply return a dummy source.
            return new SimpleConfigSource(url, ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    @Before
    public void setUp() throws IOException {
        // default loader uses "txt" extension and does NOT fail on missing files
        loader = new TestLoader(new String[] { "txt" }, false);

        // a regular temporary file (used for file‑scheme tests)
        tempFile = Files.createTempFile("config", ".txt");
        tempFile.toFile().deleteOnExit();

        // a temporary directory with one matching and one non‑matching file
        tempDir = Files.createTempDirectory("configDir");
        tempDir.toFile().deleteOnExit();

        matchingFileInDir = Files.createTempFile(tempDir, "valid", ".txt");
        matchingFileInDir.toFile().deleteOnExit();

        nonMatchingFileInDir = Files.createTempFile(tempDir, "invalid", ".bin");
        nonMatchingFileInDir.toFile().deleteOnExit();
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(matchingFileInDir);
        Files.deleteIfExists(nonMatchingFileInDir);
        Files.deleteIfExists(tempDir);
    }

    /** --------------------------------------------------------------------- *
     *  1. validExtension() – behaviour with empty extension array                *
     *  --------------------------------------------------------------------- */
    @Test
    public void testValidExtensionWithNoConfiguredExtensions() {
        TestLoader noExtLoader = new TestLoader(new String[0], false);
        assertTrue(noExtLoader.validExtension("anything.any"));
        assertTrue(noExtLoader.validExtension("noExtension"));
    }

    /** --------------------------------------------------------------------- *
     *  2. validExtension() – matching and non‑matching extensions               *
     *  --------------------------------------------------------------------- */
    @Test
    public void testValidExtensionMatchingAndNonMatching() {
        assertTrue(loader.validExtension("sample.txt"));
        assertFalse(loader.validExtension("sample.json"));
    }

    /** --------------------------------------------------------------------- *
     *  3. addProfileName() – with existing extension                           *
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddProfileNameWithExtension() throws Exception {
        URI base = new URI("file:/path/to/application.properties");
        URI profiled = invokeAddProfileName(base, "dev", "properties");
        assertEquals("/path/to/application-dev.properties", profiled.getPath());
    }

    /** --------------------------------------------------------------------- *
     *  4. addProfileName() – without an extension                               *
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddProfileNameWithoutExtension() throws Exception {
        URI base = new URI("file:/config");
        URI profiled = invokeAddProfileName(base, "test", "yml");
        assertEquals("/config-test.yml", profiled.getPath());
    }

    /** Helper to call the private static method via reflection. */
    private static URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    /** --------------------------------------------------------------------- *
     *  5. loadConfigSources() – file scheme (single file)                       *
     *  --------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesFileScheme() {
        String location = tempFile.toUri().toString(); // e.g. "file:/tmp/.../config123.txt"
        List<ConfigSource> sources = loader.loadConfigSources(location, 200);
        // PathConsumer adds the main source + a profile source
        assertThat(sources, hasSize(2));
        ConfigSource main = sources.get(0);
        ConfigSource profile = sources.get(1);
        assertEquals(200, main.getOrdinal());
        assertEquals(201, profile.getOrdinal()); // profile source ordinal is main+1
        assertTrue(main.getName().contains(tempFile.getFileName().toString()));
    }

    /** --------------------------------------------------------------------- *
     *  6. loadConfigSources() – directory scheme (multiple files)               *
     *  --------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesDirectoryScheme() {
        String dirLocation = tempDir.toUri().toString(); // "file:/tmp/.../configDir/"
        List<ConfigSource> sources = loader.loadConfigSources(dirLocation, 300);
        // Only the file with a matching extension creates a main+profile pair
        assertThat(sources, hasSize(2));
        assertTrue(sources.get(0).getName().contains(matchingFileInDir.getFileName().toString()));
    }

    /** --------------------------------------------------------------------- *
     *  7. Missing file with failOnMissingFile() == true → exception            *
     *  --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testMissingFileWhenFailOnMissingEnabled() throws Exception {
        // loader that fails on missing files
        TestLoader strictLoader = new TestLoader(new String[] { "txt" }, true);
        Path nonExistent = Paths.get("nonexistent-" + UUID.randomUUID() + ".txt");
        strictLoader.loadConfigSources(nonExistent.toUri().toString(), 400);
        // Expect IllegalArgumentException wrapped by ConfigMessages.msg.failedToLoadResource
    }

    /** --------------------------------------------------------------------- *
     *  8. Fallback to unknown protocol – resources found via ClassLoader       *
     *  --------------------------------------------------------------------- */
    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // create a temporary file that will be returned by the custom classloader
        Path fallbackFile = Files.createTempFile("fallback", ".txt");
        fallbackFile.toFile().deleteOnExit();

        // custom classloader exposing a single resource matching the URI string
        ClassLoader cl = new ClassLoader(AbstractLocationConfigSourceLoaderTest.class.getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (name.equals("unknown:/myconfig")) {
                    return Collections.enumeration(
                            Collections.singletonList(fallbackFile.toUri().toURL()));
                }
                return super.getResources(name);
            }
        };

        // Use a URI with an unknown scheme; tryClassPath will throw IllegalArgumentException
        // which triggers fallbackToUnknownProtocol.
        URI unknownUri = new URI("unknown:/myconfig");
        List<ConfigSource> result = loader.tryClassPath(unknownUri, 500, cl);

        // The fallback should have loaded the main source and its profile source.
        assertThat(result, hasSize(2));
        assertTrue(result.get(0).getName().contains(fallbackFile.getFileName().toString()));
    }

    /** --------------------------------------------------------------------- *
     *  9. tryJar() – valid jar URI (basic success path)                         *
     *  --------------------------------------------------------------------- */
    @Test
    public void testTryJarWithValidJarUri() throws Exception {
        // Build a simple jar URI pointing to the temporary file (treated as a jar entry)
        String jarUri = "jar:" + tempFile.toUri().toString() + "!/config.txt";
        URI uri = new URI(jarUri);
        List<ConfigSource> sources = loader.tryJar(uri, 600);
        // PathConsumer adds main + profile source
        assertThat(sources, hasSize(2));
        assertEquals(600, sources.get(0).getOrdinal());
    }

    /** --------------------------------------------------------------------- *
     *  10. tryHttpResource() – valid http URI with matching extension           *
     *  --------------------------------------------------------------------- */
    @Test
    public void testTryHttpResourceWithValidExtension() throws Exception {
        URI httpUri = new URI("http://example.com/config.txt");
        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 700);
        // Both main and profile sources are added
        assertThat(sources, hasSize(2));
        assertEquals(700, sources.get(0).getOrdinal());
    }

    /** --------------------------------------------------------------------- *
     *  11. tryHttpResource() – invalid extension → empty list                   *
     *  --------------------------------------------------------------------- */
    @Test
    public void testTryHttpResourceWithInvalidExtension() throws Exception {
        URI httpUri = new URI("http://example.com/config.json");
        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 800);
        assertTrue(sources.isEmpty());
    }
}

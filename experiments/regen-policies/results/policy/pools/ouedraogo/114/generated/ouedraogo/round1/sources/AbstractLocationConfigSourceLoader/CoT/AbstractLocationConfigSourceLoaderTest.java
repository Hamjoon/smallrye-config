package io.smallrye.config;
import io.smallrye.config.ConfigMappingInterface.Path;


import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoaderTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final int ordinal;

        DummyConfigSource(int ordinal) {
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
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
    }

    /**
     * Concrete loader used for the tests.  It loads only files with the
     * {@code .properties} extension and returns a {@link DummyConfigSource}
     * for every resource it is asked to load.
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
            // The real implementation would read the URL; the test just returns a dummy source.
            return new DummyConfigSource(ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        /* public wrappers for protected methods so tests can call them directly */
        public List<ConfigSource> publicLoadConfigSources(String location, int ordinal) {
            return loadConfigSources(location, ordinal);
        }

        public List<ConfigSource> publicLoadConfigSources(String[] locations, int ordinal) {
            return loadConfigSources(locations, ordinal);
        }

        public List<ConfigSource> publicTryFileSystem(URI uri, int ordinal) {
            return tryFileSystem(uri, ordinal);
        }

        public List<ConfigSource> publicTryHttpResource(URI uri, int ordinal) {
            return tryHttpResource(uri, ordinal);
        }

        public boolean publicValidExtension(Path path) {
            return validExtension(path);
        }

        public boolean publicValidExtension(String name) {
            return validExtension(name);
        }
    }

    /**
     * 1. Verify that a null location results in an empty list.
     */
    @Test
    public void testLoadConfigSources_nullLocation_returnsEmpty() {
        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.publicLoadConfigSources((String) null, 100);
        assertTrue(sources.isEmpty());
    }

    /**
     * 2. Load a single file using a {@code file:} URI. The loader should
     *    invoke {@link #loadConfigSource} and return a list containing the
     *    created {@link DummyConfigSource}.
     */
    @Test
    public void testLoadConfigSources_fileUri_loadsConfigSource() throws IOException {
        File tempFile = temporaryFolder.newFile("test.properties");
        URI uri = tempFile.toPath().toUri();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.publicLoadConfigSources(new String[]{uri.toString()}, 200);

        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertTrue(cs instanceof DummyConfigSource);
        assertEquals(200, cs.getOrdinal());
    }

    /**
     * 3. Verify that a directory containing mixed‑extension files only loads
     *    the files whose extensions match {@code getFileExtensions()}.
     */
    @Test
    public void testTryFileSystem_directoryLoadsOnlyMatchingExtensions() throws IOException {
        // create a temporary directory with two files
        File dir = temporaryFolder.newFolder("configDir");
        File matching = new File(dir, "good.properties");
        File nonMatching = new File(dir, "ignore.txt");
        assertTrue(matching.createNewFile());
        assertTrue(nonMatching.createNewFile());

        URI dirUri = dir.toPath().toUri();
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.publicTryFileSystem(dirUri, 300);
        // One source for the .properties file + its profile factory (added by the consumer)
        // The consumer adds two entries per matching file (main + profile factory)
        // In the current implementation, the profile factory is added inside ConfigSourcePathConsumer,
        // which is used by tryFileSystem only for regular files, not directories.
        // Therefore we expect exactly one ConfigSource.
        assertThat(sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertTrue(cs instanceof DummyConfigSource);
        assertEquals(300, cs.getOrdinal());
    }

    /**
     * 4. When {@code failOnMissingFile()} returns {@code true} and the
     *    file does not exist, an {@link IllegalArgumentException} (wrapped
     *    by {@code ConfigMessages.msg.failedToLoadResource}) must be thrown.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testTryFileSystem_missingFile_failOnMissingFileThrows() {
        URI missingFile = URI.create("file:/nonexistent/missing.properties");
        TestLoader loader = new TestLoader(true); // failOnMissingFile = true
        loader.publicTryFileSystem(missingFile, 400);
    }

    /**
     * 5. {@code validExtension} returns {@code true} only when the supplied
     *    name ends with one of the extensions returned by {@code getFileExtensions()}.
     */
    @Test
    public void testValidExtension_matchingAndNonMatching() {
        TestLoader loader = new TestLoader();

        assertTrue(loader.publicValidExtension("config.properties"));
        assertFalse(loader.publicValidExtension("config.yml"));
        assertFalse(loader.publicValidExtension("config"));
    }

    /**
     * 6. Private static {@code addProfileName} must correctly insert a profile
     *    segment before the file extension, handling both normal and JAR URIs.
     */
    @Test
    public void testAddProfileName() throws Exception {
        // Access the private static method via reflection
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod(
                "addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        // Normal file URI
        URI base = new URI("file:/path/to/application.properties");
        URI profiled = (URI) method.invoke(null, base, "dev", "properties");
        assertEquals("file:/path/to/application-dev.properties", profiled.toString());

        // JAR URI – the method should recurse and keep the "jar:" prefix
        URI jarBase = new URI("jar:file:/my.jar!/config/application.properties");
        URI jarProfiled = (URI) method.invoke(null, jarBase, "test", "properties");
        assertEquals("jar:file:/my.jar!/config/application-test.properties", jarProfiled.toString());
    }

    /**
     * 7. An unsupported URI scheme should result in an {@link IllegalArgumentException}
     *    coming from {@code ConfigMessages.msg.schemeNotSupported}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadConfigSources_unsupportedScheme_throws() {
        TestLoader loader = new TestLoader();
        loader.publicLoadConfigSources(new String[]{"ftp://example.com/config.properties"}, 500);
    }

    /**
     * 8. {@code tryHttpResource} should load the resource when the extension matches
     *    and also add a {@link ConfigurableConfigSource} for profile handling.
     */
    @Test
    public void testTryHttpResource_validExtensionAddsSources() throws URISyntaxException {
        URI httpUri = new URI("http://example.com/app.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.publicTryHttpResource(httpUri, 600);
        // The method adds the main source and a ConfigurableConfigSource (profile factory)
        assertThat(sources, hasSize(2));
        assertTrue(sources.get(0) instanceof DummyConfigSource);
        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    /**
     * 9. Ensure that {@code validExtension(Path)} works the same as the String version.
     */
    @Test
    public void testValidExtension_pathVersion() throws IOException {
        File temp = temporaryFolder.newFile("sample.properties");
        TestLoader loader = new TestLoader();
        assertTrue(loader.publicValidExtension(temp.toPath()));
    }
}

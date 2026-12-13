package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Minimal {@link ConfigSource} implementation used by the test loader.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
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
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Concrete loader used for the tests. It only accepts the {@code txt}
     * extension and creates a {@link DummyConfigSource} for every loaded URI.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final boolean failOnMissing;

        TestLoader(boolean failOnMissing) {
            this.failOnMissing = failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            // Only accept ".txt" files
            return new String[]{"txt"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // In a real implementation the URL would be read; for the test we just wrap it.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    @Test
    public void testFileExtensionFiltering() throws Exception {
        // Create a temporary directory with two files: one accepted, one rejected
        Path tempDir = Files.createTempDirectory("config-test");
        Path accepted = Files.createFile(tempDir.resolve("accepted.txt"));
        Path rejected = Files.createFile(tempDir.resolve("rejected.json"));

        try {
            TestLoader loader = new TestLoader(false);
            List<ConfigSource> sources = loader.loadConfigSources(new String[]{tempDir.toUri().toString()}, 100);

            // Only the .txt file should be loaded (the directory is scanned)
            assertEquals(2, sources.size()); // main source + its profile source
            ConfigSource main = sources.get(0);
            assertTrue(main.getName().endsWith("accepted.txt"));
            assertEquals(100, main.getOrdinal());

            // The rejected file must not appear
            for (ConfigSource cs : sources) {
                assertFalse(cs.getName().endsWith("rejected.json"));
            }
        } finally {
            // Cleanup
            Files.deleteIfExists(accepted);
            Files.deleteIfExists(rejected);
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testSingleFileLoading() throws Exception {
        // Create a single .txt file
        Path tempFile = Files.createTempFile("single", ".txt");
        try {
            TestLoader loader = new TestLoader(false);
            List<ConfigSource> sources = loader.loadConfigSources(new String[]{tempFile.toUri().toString()}, 200);

            // A file (not a directory) yields exactly two ConfigSources:
            // the main source and the profile‑source wrapper.
            assertEquals(2, sources.size());
            ConfigSource main = sources.get(0);
            assertEquals(tempFile.toUri().toString(), main.getName());
            assertEquals(200, main.getOrdinal());
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedSchemeThrows() {
        TestLoader loader = new TestLoader(false);
        // Use a made‑up scheme "ftp" which is not handled by the loader.
        loader.loadConfigSources(new String[]{"ftp://example.com/config.txt"}, 10);
    }

    @Test
    public void testFailOnMissingFileBehaviour() {
        // Provide a non‑existent file URI
        URI missing = Paths.get("non‑existent‑file.txt").toUri();

        // Loader configured to fail on missing files must throw.
        TestLoader loader = new TestLoader(true);
        try {
            loader.loadConfigSources(new String[]{missing.toString()}, 5);
            fail("Expected an IllegalArgumentException because the file is missing and failOnMissingFile() returns true");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.failedToLoadResource(...)
            assertTrue(e.getMessage().contains("non-existent-file.txt"));
        }
    }

    @Test
    public void testAddProfileNameProducesCorrectUri() throws Exception {
        // Base URI without extension
        URI base = new URI("file:/tmp/application");
        URI profiled = invokeAddProfileName(base, "dev", "properties");
        assertEquals("file:/tmp/application-dev.properties", profiled.toString());

        // Base URI with extension
        URI baseWithExt = new URI("file:/tmp/application.yml");
        URI profiled2 = invokeAddProfileName(baseWithExt, "test", "yaml");
        assertEquals("file:/tmp/application-test.yaml", profiled2.toString());

        // Base URI inside a JAR
        URI jarBase = new URI("jar:file:/tmp/app.jar!/config.yml");
        URI profiledJar = invokeAddProfileName(jarBase, "prod", "yml");
        // The result must still be a jar URI
        assertTrue(profiledJar.toString().startsWith("jar:file:/tmp/app.jar!"));
        assertTrue(profiledJar.toString().endsWith("-prod.yml"));
    }

    /**
     * Helper that uses reflection to call the private static {@code addProfileName}
     * method.
     */
    private static URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    @Test
    public void testConfigurableProfileConfigSourceFactoryCreatesEmptyProfileSourcesWhenNoneExist() {
        // Use a dummy URI that points to a location that does not exist.
        URI dummyUri = URI.create("file:/does/not/exist.txt");
        AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory factory =
                new TestLoader(false).new ConfigurableProfileConfigSourceFactory(dummyUri, 42);

        // No profiles are present, therefore the iterable should be empty.
        Iterable<ConfigSource> iterable = factory.getProfileConfigSources(Collections.singletonList("missing"));
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        assertTrue("Expected no profile ConfigSources because the resource does not exist", list.isEmpty());

        // Priority must reflect the ordinal passed to the factory.
        assertEquals(42, factory.getPriority().orElse(-1));
    }

    @Test
    public void testConfigSourcePathConsumerAddsMainAndProfileSources() throws Exception {
        // Create a temporary .txt file that will be accepted by the loader.
        Path tempFile = Files.createTempFile("consumer", ".txt");
        try {
            TestLoader loader = new TestLoader(false);
            List<ConfigSource> collected = new ArrayList<>();
            AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer consumer =
                    loader.new ConfigSourcePathConsumer(77, collected);

            // Simulate the consumer being invoked by the loader.
            consumer.accept(tempFile);

            // The consumer must add two entries: the main source and its profile wrapper.
            assertEquals(2, collected.size());
            ConfigSource main = collected.get(0);
            assertEquals(tempFile.toUri().toString(), main.getName());
            assertEquals(77, main.getOrdinal());

            // The second entry must be a ConfigurableConfigSource (profile wrapper)
            assertTrue(collected.get(1) instanceof ConfigurableConfigSource);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testConfigSourceClassPathConsumerHandlesValidExtension() throws Exception {
        // Prepare a temporary file that mimics a class‑path resource.
        Path tempFile = Files.createTempFile("classpath", ".txt");
        try {
            TestLoader loader = new TestLoader(false);
            List<ConfigSource> collected = new ArrayList<>();

            // Use the current thread context class loader (it can load the temporary file via its path)
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            URI resourceUri = tempFile.toUri(); // the path part is used by the consumer

            AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer consumer =
                    loader.new ConfigSourceClassPathConsumer(cl, resourceUri, 88, collected);

            // Invoke the consumer with the same path – the consumer will treat it as a class‑path entry.
            consumer.accept(tempFile);

            // Expect main source + profile wrapper (ConfigurableConfigSource)
            assertEquals(2, collected.size());
            ConfigSource main = collected.get(0);
            assertEquals(tempFile.toUri().toString(), main.getName());
            assertEquals(88, main.getOrdinal());
            assertTrue(collected.get(1) instanceof ConfigurableConfigSource);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}

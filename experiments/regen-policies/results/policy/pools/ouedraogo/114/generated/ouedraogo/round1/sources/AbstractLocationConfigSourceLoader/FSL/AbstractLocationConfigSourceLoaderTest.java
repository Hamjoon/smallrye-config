package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ProfileConfigSourceFactory;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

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
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete loader used for the tests.  It recognises only the {@code properties}
     * extension and creates a {@link DummyConfigSource} for every resource it loads.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String[] getFileExtensions() {
            return new String[]{"properties"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // The URL is turned into a string name so we can verify it later.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        // expose protected methods for the tests
        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        List<ConfigSource> invokeTryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }

        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

        List<ConfigSource> invokeFallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader cl) {
            return super.fallbackToUnknownProtocol(uri, ordinal, cl);
        }

        boolean invokeValidExtension(Path p) {
            return super.validExtension(p);
        }

        boolean invokeValidExtension(String s) {
            return super.validExtension(s);
        }
    }

    @Test
    public void testValidExtension() {
        TestLoader loader = new TestLoader();

        // positive cases
        assertTrue(loader.invokeValidExtension("application.properties"));
        assertTrue(loader.invokeValidExtension("config.properties"));
        // negative case
        assertFalse(loader.invokeValidExtension("readme.txt"));
        // empty extensions list – the method should accept everything
        AbstractLocationConfigSourceLoader loaderNoExt = new AbstractLocationConfigSourceLoader() {
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
                return new DummyConfigSource(url.toString(), ordinal);
            }
        };
        assertTrue(loaderNoExt.validExtension("any.file"));
    }

    @Test
    public void testAddProfileNameWithExtension() throws Exception {
        // base URI with an extension
        URI base = new URI("file:/tmp/config.properties");
        URI profiled = invokeAddProfileName(base, "dev", "properties");
        assertEquals("/tmp/config-dev.properties", profiled.getPath());

        // base URI without an extension
        URI baseNoExt = new URI("file:/tmp/config");
        URI profiledNoExt = invokeAddProfileName(baseNoExt, "test", "yml");
        assertEquals("/tmp/config-test.yml", profiledNoExt.getPath());

        // jar scheme – the method should wrap the result again in a jar: URI
        URI jarBase = new URI("jar:file:/tmp/app.jar!/config.properties");
        URI jarProfiled = invokeAddProfileName(jarBase, "prod", "properties");
        assertTrue(jarProfiled.toString().startsWith("jar:"));
        assertTrue(jarProfiled.toString().contains("-prod.properties"));
    }

    private static URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        // Use reflection because the method is private
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    @Test
    public void testTryFileSystemFile() throws Exception {
        TestLoader loader = new TestLoader();

        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        URI uri = tempFile.toUri(); // scheme = file
        List<ConfigSource> sources = loader.invokeTryFileSystem(uri, 100);
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        ConfigSource profile = sources.get(1);

        assertEquals(tempFile.toUri().toString(), main.getName());
        assertEquals(100, main.getOrdinal());

        assertTrue(profile instanceof ConfigurableConfigSource);
        assertEquals(100, profile.getOrdinal());
    }

    @Test
    public void testTryFileSystemDirectory() throws Exception {
        TestLoader loader = new TestLoader();

        Path dir = Files.createTempDirectory("cfgDir");
        dir.toFile().deleteOnExit();

        // matching file
        Path matching = Files.createFile(dir.resolve("app.properties"));
        // non‑matching file
        Path other = Files.createFile(dir.resolve("readme.txt"));

        matching.toFile().deleteOnExit();
        other.toFile().deleteOnExit();

        URI dirUri = dir.toUri();
        List<ConfigSource> sources = loader.invokeTryFileSystem(dirUri, 200);
        // Only the matching file should produce a pair (main + profile)
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        assertEquals(matching.toUri().toString(), main.getName());
        assertEquals(200, main.getOrdinal());
    }

    @Test
    public void testTryJar() throws Exception {
        TestLoader loader = new TestLoader();

        Path tempFile = Files.createTempFile("jarcfg", ".properties");
        tempFile.toFile().deleteOnExit();

        // Build a jar: URI that points to the file (the content of the jar is irrelevant for the test)
        URI jarUri = new URI("jar", tempFile.toUri().toString(), null);
        List<ConfigSource> sources = loader.invokeTryJar(jarUri, 300);
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        assertTrue(main.getName().contains(tempFile.toString()));
        assertEquals(300, main.getOrdinal());

        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testTryHttpResource() throws Exception {
        TestLoader loader = new TestLoader();

        URI httpUri = new URI("http://example.com/config.properties");
        List<ConfigSource> sources = loader.invokeTryHttpResource(httpUri, 400);
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        assertEquals(httpUri.toString(), main.getName());
        assertEquals(400, main.getOrdinal());

        assertTrue(sources.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testConfigSourcePathConsumer() throws Exception {
        TestLoader loader = new TestLoader();

        Path tempFile = Files.createTempFile("consumer", ".properties");
        tempFile.toFile().deleteOnExit();

        List<ConfigSource> collected = new ArrayList<>();
        AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer consumer =
                loader.new ConfigSourcePathConsumer(123, collected);

        consumer.accept(tempFile);
        assertEquals(2, collected.size());

        ConfigSource main = collected.get(0);
        assertEquals(tempFile.toUri().toString(), main.getName());
        assertEquals(123, main.getOrdinal());

        assertTrue(collected.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testConfigSourceClassPathConsumer() throws Exception {
        TestLoader loader = new TestLoader();

        // Use a temporary file as the “classpath” resource – the consumer only cares about the Path name.
        Path tempFile = Files.createTempFile("classpath", ".properties");
        tempFile.toFile().deleteOnExit();

        List<ConfigSource> collected = new ArrayList<>();
        URI dummyResource = new URI("classpath:/dummy.properties");
        AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer consumer =
                loader.new ConfigSourceClassPathConsumer(Thread.currentThread().getContextClassLoader(),
                        dummyResource, 555, collected);

        consumer.accept(tempFile);
        assertEquals(2, collected.size());

        ConfigSource main = collected.get(0);
        assertEquals(tempFile.toUri().toString(), main.getName());
        assertEquals(555, main.getOrdinal());

        assertTrue(collected.get(1) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testLoadConfigSourcesWithAllSchemes() throws Exception {
        TestLoader loader = new TestLoader();

        // File
        Path file = Files.createTempFile("all", ".properties");
        file.toFile().deleteOnExit();

        // Jar
        Path jarFile = Files.createTempFile("all", ".jar");
        jarFile.toFile().deleteOnExit();
        URI jarUri = new URI("jar", jarFile.toUri().toString(), null);

        // HTTP
        URI httpUri = new URI("http://example.com/all.properties");

        // Class‑path – use a valid scheme-less URI that will be resolved via the file system
        URI classPathUri = file.toUri(); // scheme = file, but treated as class‑path when scheme is null (handled by code)

        String[] locations = new String[]{
                file.toUri().toString(),
                jarUri.toString(),
                httpUri.toString(),
                classPathUri.toString()
        };

        List<ConfigSource> allSources = loader.loadConfigSources(locations, 777);
        // Each location contributes a main source + a profile source → 4 * 2 = 8
        assertEquals(8, allSources.size());

        // Verify that ordinals are correctly propagated
        for (int i = 0; i < allSources.size(); i += 2) {
            ConfigSource main = allSources.get(i);
            ConfigSource profile = allSources.get(i + 1);
            assertEquals(777, main.getOrdinal());
            assertEquals(777, profile.getOrdinal());
            assertTrue(profile instanceof ConfigurableConfigSource);
        }
    }

    @Test
    public void testConfigurableProfileConfigSourceFactoryPriority() throws Exception {
        TestLoader loader = new TestLoader();

        URI base = new URI("file:/tmp/base.properties");
        AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory factory =
                loader.new ConfigurableProfileConfigSourceFactory(base, 999);

        assertEquals(OptionalInt.of(999), factory.getPriority());

        // No matching profile resources exist – the iterable should be empty
        Iterable<ConfigSource> profiles = factory.getProfileConfigSources(Collections.singletonList("dev"));
        assertFalse(profiles.iterator().hasNext());
    }
}

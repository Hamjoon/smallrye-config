package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ProfileConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties = new HashMap<>();

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            // put a dummy property so that getProperties() is not empty
            properties.put("dummy", "value");
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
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
     * Concrete loader used for the tests. It loads only {@code .properties} files and creates a {@link SimpleConfigSource}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            return new String[]{"properties"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // For testing we do not actually read the file – we just create a SimpleConfigSource
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        // expose the protected methods for direct testing
        List<ConfigSource> exposeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        List<ConfigSource> exposeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

        List<ConfigSource> exposeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        List<ConfigSource> exposeTryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }

        List<ConfigSource> exposeFallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader cl) {
            return super.fallbackToUnknownProtocol(uri, ordinal, cl);
        }

        boolean exposeValidExtension(Path p) {
            return super.validExtension(p);
        }

        boolean exposeValidExtension(String name) {
            return super.validExtension(name);
        }

        ConfigurableProfileConfigSourceFactory exposeFactory(URI uri, int ordinal) {
            return super.new ConfigurableProfileConfigSourceFactory(uri, ordinal);
        }

        ConfigSourcePathConsumer exposePathConsumer(int ordinal, List<ConfigSource> list) {
            return super.new ConfigSourcePathConsumer(ordinal, list);
        }

        ConfigSourceClassPathConsumer exposeClassPathConsumer(ClassLoader cl, URI uri, int ordinal, List<ConfigSource> list) {
            return super.new ConfigSourceClassPathConsumer(cl, uri, ordinal, list);
        }
    }

    @Test
    public void testLoadConfigSourcesWithNullAndEmptyLocations() {
        TestLoader loader = new TestLoader();

        // null locations
        List<ConfigSource> resultNull = loader.loadConfigSources((String) null, 0);
        assertTrue(resultNull.isEmpty());

        // empty array
        List<ConfigSource> resultEmpty = loader.loadConfigSources(new String[0], 0);
        assertTrue(resultEmpty.isEmpty());
    }

    @Test
    public void testLoadConfigSourcesUnsupportedScheme() {
        TestLoader loader = new TestLoader();
        try {
            loader.loadConfigSources(new String[]{"ftp://example.com/config.properties"}, 0);
            fail("Expected IllegalArgumentException for unsupported scheme");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("ftp"));
        }
    }

    @Test
    public void testTryFileSystemRegularFile() throws Exception {
        TestLoader loader = new TestLoader();

        // create a temporary .properties file
        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        URI uri = tempFile.toUri(); // scheme is "file"
        List<ConfigSource> sources = loader.exposeTryFileSystem(uri, 100);

        // Expect two sources: the main SimpleConfigSource and a ConfigurableConfigSource (profile factory)
        assertEquals(2, sources.size());
        assertThat(sources.get(0), instanceOf(SimpleConfigSource.class));
        assertThat(sources.get(1), instanceOf(ConfigurableConfigSource.class));

        SimpleConfigSource main = (SimpleConfigSource) sources.get(0);
        assertEquals(100, main.getOrdinal());
    }

    @Test
    public void testTryFileSystemDirectory() throws Exception {
        TestLoader loader = new TestLoader();

        // create a temporary directory with two .properties files
        Path dir = Files.createTempDirectory("configDir");
        dir.toFile().deleteOnExit();

        Path file1 = Files.createFile(dir.resolve("a.properties"));
        Path file2 = Files.createFile(dir.resolve("b.properties"));
        file1.toFile().deleteOnExit();
        file2.toFile().deleteOnExit();

        URI uri = dir.toUri(); // directory URI (no scheme)
        List<ConfigSource> sources = loader.exposeTryFileSystem(uri, 200);

        // Each file yields two ConfigSources (main + profile), total 4
        assertEquals(4, sources.size());

        // Verify that all returned ConfigSources are of expected types
        long simpleCount = sources.stream().filter(s -> s instanceof SimpleConfigSource).count();
        long configurableCount = sources.stream().filter(s -> s instanceof ConfigurableConfigSource).count();
        assertEquals(2, simpleCount);
        assertEquals(2, configurableCount);
    }

    @Test
    public void testValidExtension() {
        TestLoader loader = new TestLoader();

        // Positive cases
        assertTrue(loader.exposeValidExtension("application.properties"));
        assertTrue(loader.exposeValidExtension("my-config.properties"));

        // Negative case
        assertFalse(loader.exposeValidExtension("config.xml"));
    }

    @Test
    public void testAddProfileNameNonJar() throws Exception {
        // Non‑jar URI
        URI base = new URI("file:/tmp/config.properties");
        URI profiled = invokeAddProfileName(base, "dev", "properties");
        assertEquals("/tmp/config-dev.properties", profiled.getPath());
    }

    @Test
    public void testAddProfileNameJarScheme() throws Exception {
        // Jar URI – note the inner URI is a normal file URI
        URI inner = new URI("file:/tmp/app.jar!/config.properties");
        URI jarUri = new URI("jar", inner.toString(), null);
        URI profiled = invokeAddProfileName(jarUri, "prod", "properties");
        // The resulting URI should still start with "jar:" and contain the profile name before the extension
        assertTrue(profiled.toString().startsWith("jar:"));
        assertTrue(profiled.toString().contains("-prod.properties"));
    }

    @Test
    public void testConfigurableProfileConfigSourceFactory() throws Exception {
        TestLoader loader = new TestLoader();
        URI base = new URI("file:/tmp/base.properties");
        AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory factory = loader.exposeFactory(base, 300);

        List<String> profiles = Arrays.asList("dev", "test");
        Iterable<ConfigSource> iterable = factory.getProfileConfigSources(profiles);
        List<ConfigSource> profilesList = new ArrayList<>();
        iterable.forEach(profilesList::add);

        // Two profiles → two ConfigSources
        assertEquals(2, profilesList.size());

        // Verify ordinals are correctly incremented: base ordinal (300) + profile index
        Set<Integer> ordinals = new HashSet<>();
        for (ConfigSource cs : profilesList) {
            ordinals.add(cs.getOrdinal());
        }
        assertTrue(ordinals.contains(301));
        assertTrue(ordinals.contains(302));
    }

    @Test
    public void testTryHttpResource() throws Exception {
        TestLoader loader = new TestLoader();
        URI httpUri = new URI("http://example.com/config.properties");
        List<ConfigSource> sources = loader.exposeTryHttpResource(httpUri, 400);
        // Expect main source + profile factory
        assertEquals(2, sources.size());
        assertThat(sources.get(0), instanceOf(SimpleConfigSource.class));
        assertThat(sources.get(1), instanceOf(ConfigurableConfigSource.class));
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        TestLoader loader = new TestLoader();

        // Create a temporary file that will be returned by the custom classloader
        Path tempFile = Files.createTempFile("fallback", ".properties");
        tempFile.toFile().deleteOnExit();
        URL resourceUrl = tempFile.toUri().toURL();

        // Custom classloader that returns the temporary file for the exact resource name
        ClassLoader customCl = new ClassLoader(this.getClass().getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (name.equals("my/fallback.properties")) {
                    return Collections.enumeration(Collections.singletonList(resourceUrl));
                }
                // No profile resources
                return Collections.emptyEnumeration();
            }
        };

        URI uri = new URI("my/fallback.properties");
        List<ConfigSource> sources = loader.exposeFallbackToUnknownProtocol(uri, 500, customCl);

        // Should contain the main SimpleConfigSource and a ConfigurableConfigSource
        assertEquals(2, sources.size());
        assertThat(sources.get(0), instanceOf(SimpleConfigSource.class));
        assertThat(sources.get(1), instanceOf(ConfigurableConfigSource.class));
    }

    /**
     * Helper that invokes the private static {@code addProfileName} method via reflection.
     */
    private static URI invokeAddProfileName(URI base, String profile, String extension) throws Exception {
        java.lang.reflect.Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);
        return (URI) method.invoke(null, base, profile, extension);
    }
}

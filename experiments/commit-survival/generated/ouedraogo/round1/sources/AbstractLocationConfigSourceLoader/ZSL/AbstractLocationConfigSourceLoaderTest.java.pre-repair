package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    private static final String EXTENSION = "properties";

    private Path tempFile;
    private Path tempDir;
    private List<Path> tempDirFiles = new ArrayList<>();

    /** Simple ConfigSource implementation used by the test loader. */
    private static class TestConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        TestConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /** Concrete loader used in most tests – normal behaviour (failOnMissingFile = false). */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String[] getFileExtensions() {
            return new String[]{ EXTENSION };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return new TestConfigSource(url.toString(), ordinal);
        }
    }

    /** Loader that forces failure when a file is missing. */
    private static class FailOnMissingFileLoader extends TestLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    @Before
    public void setUp() throws IOException {
        // create a regular temporary file with the correct extension
        tempFile = Files.createTempFile("test", "." + EXTENSION);
        // create a temporary directory with a few files (some matching the extension)
        tempDir = Files.createTempDirectory("testDir");
        Path matching1 = Files.createFile(tempDir.resolve("a1." + EXTENSION));
        Path matching2 = Files.createFile(tempDir.resolve("b2." + EXTENSION));
        Path nonMatching = Files.createFile(tempDir.resolve("c3.txt"));
        tempDirFiles.addAll(Arrays.asList(matching1, matching2, nonMatching));
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
        for (Path p : tempDirFiles) {
            Files.deleteIfExists(p);
        }
        Files.deleteIfExists(tempDir);
    }

    @Test
    public void testLoadConfigSourcesWithNullAndEmpty() {
        TestLoader loader = new TestLoader();
        assertTrue(loader.loadConfigSources((String) null, 100).isEmpty());
        assertTrue(loader.loadConfigSources(new String[0], 100).isEmpty());
    }

    @Test
    public void testTryFileSystemRegularFile() {
        TestLoader loader = new TestLoader();
        URI uri = tempFile.toUri();
        List<ConfigSource> sources = loader.tryFileSystem(uri, 200);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(tempFile.toUri().toString(), cs.getName());
        assertEquals(200, cs.getOrdinal());
    }

    @Test
    public void testTryFileSystemDirectoryLoadsOnlyMatchingFiles() {
        TestLoader loader = new TestLoader();
        URI dirUri = tempDir.toUri();
        List<ConfigSource> sources = loader.tryFileSystem(dirUri, 300);
        // two files match the ".properties" extension
        assertEquals(2, sources.size());
        Set<String> names = new HashSet<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertTrue(names.contains(tempDir.resolve("a1." + EXTENSION).toUri().toString()));
        assertTrue(names.contains(tempDir.resolve("b2." + EXTENSION).toUri().toString()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTryFileSystemMissingFileFailsWhenConfigured() {
        FailOnMissingFileLoader loader = new FailOnMissingFileLoader();
        // construct a URI that points to a non‑existent file
        Path missing = Paths.get(System.getProperty("java.io.tmpdir"), "does-not-exist-" + UUID.randomUUID() + "." + EXTENSION);
        URI missingUri = missing.toUri();
        loader.tryFileSystem(missingUri, 400);
    }

    @Test
    public void testValidExtensionLogic() {
        TestLoader loader = new TestLoader();
        // direct call via reflection is not needed – we can exercise the public path that uses it
        // Create a temporary file with the correct extension
        Path ok = Paths.get("my-config." + EXTENSION);
        assertTrue(invokeValidExtension(loader, ok.getFileName().toString()));
        // Wrong extension
        Path bad = Paths.get("my-config.txt");
        assertFalse(invokeValidExtension(loader, bad.getFileName().toString()));
        // No extensions configured – subclass that returns empty array
        AbstractLocationConfigSourceLoader noExtLoader = new AbstractLocationConfigSourceLoader() {
            @Override protected String[] getFileExtensions() { return new String[0]; }
            @Override protected ConfigSource loadConfigSource(URL url, int ordinal) { return null; }
        };
        assertTrue(invokeValidExtension(noExtLoader, "anything.any"));
    }

    private boolean invokeValidExtension(AbstractLocationConfigSourceLoader loader, String name) {
        try {
            java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("validExtension", String.class);
            m.setAccessible(true);
            return (boolean) m.invoke(loader, name);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testAddProfileNameCreatesCorrectUri() throws Exception {
        // Use a simple file URI
        URI base = new URI("file", null, "/path/to/config." + EXTENSION, null);
        URI profiled = invokeAddProfileName(base, "dev", EXTENSION);
        assertEquals("/path/to/config-dev." + EXTENSION, profiled.getPath());
        // When there is no dot (unlikely but possible)
        URI baseNoDot = new URI("file", null, "/path/to/config", null);
        URI profiledNoDot = invokeAddProfileName(baseNoDot, "test", EXTENSION);
        assertEquals("/path/to/config-test", profiledNoDot.getPath());
    }

    private URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    @Test
    public void testTryHttpResourceAddsMainAndConfigurable() {
        TestLoader loader = new TestLoader();
        URI httpUri = new URI("http", "example.com", "/config." + EXTENSION, null);
        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 500);
        // main source + ConfigurableConfigSource wrapper
        assertEquals(2, sources.size());
        ConfigSource main = sources.get(0);
        assertEquals(httpUri.toString(), main.getName());
        assertEquals(500, main.getOrdinal());

        ConfigSource wrapper = sources.get(1);
        assertTrue(wrapper instanceof ConfigurableConfigSource);
    }

    @Test
    public void testFallbackToUnknownProtocolLoadsMainAndConfigurable() throws Exception {
        // Custom ClassLoader that returns a known URL for the unknown protocol URI
        final URL resourceUrl = tempFile.toUri().toURL();
        ClassLoader customCl = new ClassLoader(this.getClass().getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (name.equals("unknown:myconfig." + EXTENSION)) {
                    return Collections.enumeration(Collections.singletonList(resourceUrl));
                }
                return Collections.emptyEnumeration();
            }
        };

        AbstractLocationConfigSourceLoader loader = new TestLoader();
        URI unknownUri = new URI("unknown", null, "myconfig." + EXTENSION, null);
        // invoke fallback directly
        List<ConfigSource> result = invokeFallback(loader, unknownUri, 600, customCl);
        // Expect two entries: the main TestConfigSource and a ConfigurableConfigSource
        assertEquals(2, result.size());
        ConfigSource main = result.get(0);
        assertEquals(resourceUrl.toString(), main.getName());
        assertEquals(600, main.getOrdinal());
        assertTrue(result.get(1) instanceof ConfigurableConfigSource);
    }

    private List<ConfigSource> invokeFallback(AbstractLocationConfigSourceLoader loader,
                                               URI uri, int ordinal, ClassLoader cl) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSource> list = (List<ConfigSource>) m.invoke(loader, uri, ordinal, cl);
        return list;
    }
}

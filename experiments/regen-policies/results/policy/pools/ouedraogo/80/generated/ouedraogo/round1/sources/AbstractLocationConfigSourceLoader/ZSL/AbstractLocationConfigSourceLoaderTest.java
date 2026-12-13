package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final URL url;
        private final int ordinal;

        SimpleConfigSource(URL url, int ordinal) {
            this.url = url;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return url.toString();
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /**
     * Concrete loader used for the tests.  It returns {@link SimpleConfigSource}
     * instances and allows us to control the file extensions and the
     * {@code failOnMissingFile} behaviour.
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
            // For the purpose of the test we never actually read the URL – we just
            // wrap it in a SimpleConfigSource.
            return new SimpleConfigSource(url, ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        // expose the protected methods for the test cases
        public List<ConfigSource> load(String location, int ordinal) {
            return loadConfigSources(location, ordinal);
        }

        public List<ConfigSource> load(String location, int ordinal, ClassLoader cl) {
            return loadConfigSources(location, ordinal, cl);
        }

        public List<ConfigSource> load(String[] locations, int ordinal) {
            return loadConfigSources(locations, ordinal);
        }

        public List<ConfigSource> load(String[] locations, int ordinal, ClassLoader cl) {
            return loadConfigSources(locations, ordinal, cl);
        }
    }

    /**
     * Helper to create a temporary file with the given extension.
     */
    private Path createTempFile(String prefix, String suffix) throws IOException {
        Path file = Files.createTempFile(prefix, "." + suffix);
        // write a tiny payload so the file really exists
        try (FileOutputStream out = new FileOutputStream(file.toFile())) {
            out.write("test".getBytes());
        }
        file.toFile().deleteOnExit();
        return file;
    }

    /**
     * Helper to create a temporary directory containing files with the given
     * extensions.
     */
    private Path createTempDirectoryWithFiles(String... fileNames) throws IOException {
        Path dir = Files.createTempDirectory("cfgtest");
        dir.toFile().deleteOnExit();
        for (String name : fileNames) {
            Path file = dir.resolve(name);
            Files.createFile(file);
            file.toFile().deleteOnExit();
        }
        return dir;
    }

    @Test
    public void testLoadRegularFile() throws Exception {
        Path file = createTempFile("config", "txt");
        TestLoader loader = new TestLoader(new String[]{"txt"}, false);
        List<ConfigSource> sources = loader.load(file.toAbsolutePath().toString(), 100);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(100, cs.getOrdinal());
        assertTrue(cs.getName().endsWith(file.getFileName().toString()));
    }

    @Test
    public void testLoadDirectoryFiltersByExtension() throws Exception {
        Path dir = createTempDirectoryWithFiles("a.txt", "b.txt", "c.log");
        TestLoader loader = new TestLoader(new String[]{"txt"}, false);
        List<ConfigSource> sources = loader.load(dir.toAbsolutePath().toString(), 200);
        // only the two *.txt files should be loaded
        assertEquals(2, sources.size());
        Set<String> names = new HashSet<>();
        for (ConfigSource cs : sources) {
            names.add(Paths.get(new URI(cs.getName())).getFileName().toString());
            assertEquals(200, cs.getOrdinal());
        }
        assertTrue(names.contains("a.txt"));
        assertTrue(names.contains("b.txt"));
        assertFalse(names.contains("c.log"));
    }

    @Test
    public void testExtensionFilteringWhenNoExtensionsDefined() throws Exception {
        Path dir = createTempDirectoryWithFiles("x.properties", "y.yaml");
        // empty extensions array means “accept everything”
        TestLoader loader = new TestLoader(new String[0], false);
        List<ConfigSource> sources = loader.load(dir.toAbsolutePath().toString(), 10);
        assertEquals(2, sources.size());
    }

    @Test
    public void testClassPathResourceLoading() throws Exception {
        // create a temporary directory that will act as a synthetic class‑path
        Path cpDir = Files.createTempDirectory("cpdir");
        cpDir.toFile().deleteOnExit();
        Path resource = cpDir.resolve("myresource.txt");
        Files.createFile(resource);
        resource.toFile().deleteOnExit();

        // create a URLClassLoader that points to the temporary directory
        ClassLoader urlCl = new URLClassLoader(new URL[]{cpDir.toUri().toURL()}, null);

        TestLoader loader = new TestLoader(new String[]{"txt"}, false);
        // location without a scheme – the loader will try the class‑path
        List<ConfigSource> sources = loader.load("myresource.txt", 300, urlCl);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(300, cs.getOrdinal());
        assertTrue(cs.getName().endsWith("myresource.txt"));
    }

    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // Prepare a temporary file that will be returned by the custom class loader
        Path tmp = createTempFile("fallback", "txt");
        URL fileUrl = tmp.toUri().toURL();

        // Custom class loader that returns the file URL when the exact string is requested
        class FallbackClassLoader extends ClassLoader {
            private final String target;
            private final URL url;

            FallbackClassLoader(String target, URL url) {
                super(null);
                this.target = target;
                this.url = url;
            }

            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if (name.equals(target)) {
                    return Collections.enumeration(Collections.singletonList(url));
                }
                return super.getResources(name);
            }
        }

        String unknownLocation = "unknown:/fallback.txt";
        FallbackClassLoader cl = new FallbackClassLoader(unknownLocation, fileUrl);
        TestLoader loader = new TestLoader(new String[]{"txt"}, false);
        List<ConfigSource> sources = loader.load(unknownLocation, 400, cl);
        // The fallback should have produced a single ConfigSource
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(400, cs.getOrdinal());
        assertTrue(cs.getName().endsWith("fallback.txt"));
    }

    @Test
    public void testHttpResourceLoading() throws Exception {
        // The loader does not actually perform HTTP I/O – it only checks the
        // extension and then creates a ConfigSource from the URI.
        String httpLocation = "http://example.com/config.txt";
        TestLoader loader = new TestLoader(new String[]{"txt"}, false);
        List<ConfigSource> sources = loader.load(httpLocation, 500);
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(500, cs.getOrdinal());
        assertEquals(httpLocation, cs.getName());
    }

    @Test
    public void testAddProfileNameLogic() throws Exception {
        // Use reflection to call the private static method
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);

        URI base = new URI("file:/path/to/application.properties");
        URI profiled = (URI) m.invoke(null, base, "dev", "properties");
        assertEquals("file:/path/to/application-dev.properties", profiled.toString());

        // Jar scheme handling
        URI jarBase = new URI("jar:file:/some.jar!/config.yaml");
        URI jarProfiled = (URI) m.invoke(null, jarBase, "test", "yaml");
        assertEquals("jar:file:/some.jar!/config-test.yaml", jarProfiled.toString());
    }

    @Test
    public void testFailOnMissingFileThrows() throws Exception {
        // Loader configured to fail when a file URI does not exist
        TestLoader loader = new TestLoader(new String[]{"txt"}, true);
        String missingFileUri = "file:" + Paths.get("nonexistent-" + UUID.randomUUID() + ".txt").toAbsolutePath();

        try {
            loader.load(missingFileUri, 600);
            fail("Expected an exception because the file does not exist and failOnMissingFile() is true");
        } catch (RuntimeException e) {
            // The exact exception type comes from ConfigMessages.msg.failedToLoadResource,
            // which in the real library is an IllegalArgumentException.
            // We only assert that an exception is thrown.
            assertNotNull(e.getMessage());
        }
    }

    @Test
    public void testValidExtensionWithEmptyExtensionArray() throws Exception {
        // Loader that accepts any extension (empty array)
        TestLoader loader = new TestLoader(new String[0], false);
        // Use reflection to reach the private method
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(loader, "anything.xyz"));
    }

    @Test
    public void testValidExtensionWithSpecificExtensions() throws Exception {
        TestLoader loader = new TestLoader(new String[]{"properties", "yml"}, false);
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(loader, "config.properties"));
        assertTrue((Boolean) m.invoke(loader, "settings.yml"));
        assertFalse((Boolean) m.invoke(loader, "ignore.txt"));
    }
}

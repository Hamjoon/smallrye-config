package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /**
     * Simple {@link ConfigSource} implementation used only for the tests.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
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
    }

    /**
     * Concrete loader used in the tests – it records the URLs passed to {@code loadConfigSource}
     * and returns a {@link SimpleConfigSource}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        final List<URL> recordedUrls = new ArrayList<>();

        @Override
        protected String[] getFileExtensions() {
            // Accept ".properties" and ".conf"
            return new String[] {".properties", ".conf"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            recordedUrls.add(url);
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        // expose protected methods for testing
        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

        List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        List<ConfigSource> invokeTryHttpResource(URI uri, int ordinal) {
            return super.tryHttpResource(uri, ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            // default – overridden in a specialised subclass when needed
            return super.failOnMissingFile();
        }
    }

    /**
     * Loader that forces {@code failOnMissingFile()} to be {@code true}.
     */
    private static class FailOnMissingFileLoader extends TestLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: loading a regular file (scheme = file)                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadFileSystemFile() throws Exception {
        Path tempFile = Files.createTempFile("config", ".properties");
        tempFile.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(tempFile.toUri().toString(), 100);

        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(100, cs.getOrdinal());
        assertTrue(cs.getName().endsWith(tempFile.getFileName().toString()));
        assertEquals(1, loader.recordedUrls.size());
        assertEquals(tempFile.toUri().toURL(), loader.recordedUrls.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: loading a directory – only files with a valid extension are   */
    /*  turned into ConfigSources.                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadFileSystemDirectory() throws Exception {
        Path tempDir = Files.createTempDirectory("config-dir");
        tempDir.toFile().deleteOnExit();

        // valid file
        Path valid = Files.createFile(tempDir.resolve("valid.properties"));
        // invalid file (wrong extension)
        Path invalid = Files.createFile(tempDir.resolve("ignore.txt"));
        valid.toFile().deleteOnExit();
        invalid.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(tempDir.toUri().toString(), 200);

        // only the .properties file should be loaded
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(200, cs.getOrdinal());
        assertTrue(cs.getName().endsWith("valid.properties"));
        assertEquals(1, loader.recordedUrls.size());
        assertEquals(valid.toUri().toURL(), loader.recordedUrls.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: missing file with failOnMissingFile == true                     */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testFailOnMissingFileThrowsException() throws Exception {
        Path nonExisting = Paths.get("non-existing-file.properties");
        URI uri = nonExisting.toUri(); // scheme will be null (file path)

        FailOnMissingFileLoader loader = new FailOnMissingFileLoader();
        // directly invoke the protected method to isolate the behaviour
        loader.invokeTryFileSystem(uri, 10);
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: validExtension logic – extensions are honoured                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testValidExtensionFiltering() throws Exception {
        Path tempDir = Files.createTempDirectory("config-ext");
        tempDir.toFile().deleteOnExit();

        Path p1 = Files.createFile(tempDir.resolve("first.conf"));
        Path p2 = Files.createFile(tempDir.resolve("second.properties"));
        Path p3 = Files.createFile(tempDir.resolve("third.yml")); // not in the allowed list
        p1.toFile().deleteOnExit();
        p2.toFile().deleteOnExit();
        p3.toFile().deleteOnExit();

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(tempDir.toUri().toString(), 300);

        // two files match the extensions (.conf and .properties)
        assertEquals(2, sources.size());
        Set<String> names = new HashSet<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertTrue(names.stream().anyMatch(s -> s.endsWith("first.conf")));
        assertTrue(names.stream().anyMatch(s -> s.endsWith("second.properties")));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: addProfileName – creates the expected URI for a profile       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddProfileName() throws Exception {
        // Use reflection because the method is private static
        java.lang.reflect.Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        method.setAccessible(true);

        URI base = new URI("file:/tmp/application.properties");
        URI profiled = (URI) method.invoke(null, base, "dev", "properties");

        assertEquals("/tmp/application-dev.properties", profiled.getPath());

        // case where the original name has no extension
        URI baseNoExt = new URI("file:/tmp/application");
        URI profiledNoExt = (URI) method.invoke(null, baseNoExt, "test", "conf");
        assertEquals("/tmp/application-test.conf", profiledNoExt.getPath());
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: tryHttpResource – a http URI is accepted and a profile wrapper */
    /*  ConfigurableConfigSource is added.                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTryHttpResourceAddsMainAndProfileWrapper() throws Exception {
        URI httpUri = new URI("http://example.com/config.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.invokeTryHttpResource(httpUri, 400);

        // main SimpleConfigSource + ConfigurableConfigSource wrapper
        assertEquals(2, sources.size());

        ConfigSource main = sources.get(0);
        ConfigSource wrapper = sources.get(1);

        assertEquals(400, main.getOrdinal());
        assertEquals(httpUri.toString(), main.getName());

        // The wrapper must be an instance of ConfigurableConfigSource (from the library)
        assertTrue(wrapper.getClass().getSimpleName().equals("ConfigurableConfigSource"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: fallbackToUnknownProtocol – when the URI scheme is unknown,    */
    /*  the loader attempts to locate a resource via the ClassLoader.        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFallbackToUnknownProtocolFindsResource() throws Exception {
        // Create a temporary directory that will act as a fake class‑path root
        Path tempDir = Files.createTempDirectory("fallback");
        tempDir.toFile().deleteOnExit();

        // Create a resource file that matches the allowed extensions
        Path resource = Files.createFile(tempDir.resolve("myconfig.properties"));
        resource.toFile().deleteOnExit();

        // Build a URLClassLoader pointing at the temporary directory
        URLClassLoader urlClassLoader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

        // Build a URI with an unknown scheme – the loader will use the fallback path
        URI unknownUri = new URI("unknown:/myconfig.properties");

        TestLoader loader = new TestLoader();

        // Use reflection to invoke the private fallback method
        java.lang.reflect.Method fallbackMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("fallbackToUnknownProtocol", URI.class, int.class, ClassLoader.class);
        fallbackMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) fallbackMethod.invoke(loader, unknownUri, 500, urlClassLoader);

        // The resource should be found and turned into a ConfigSource
        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(500, cs.getOrdinal());
        assertTrue(cs.getName().endsWith("myconfig.properties"));
        assertEquals(1, loader.recordedUrls.size());
        assertEquals(resource.toUri().toURL(), loader.recordedUrls.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: loadConfigSources with a mixture of locations (file + classpath)*/
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesMixedLocations() throws Exception {
        // 1) a real file on the filesystem
        Path tempFile = Files.createTempFile("mixed", ".conf");
        tempFile.toFile().deleteOnExit();

        // 2) a class‑path resource – we simulate it with a custom classloader
        Path cpRoot = Files.createTempDirectory("cp-root");
        cpRoot.toFile().deleteOnExit();
        Path cpFile = Files.createFile(cpRoot.resolve("cpconfig.properties"));
        cpFile.toFile().deleteOnExit();

        URLClassLoader cpLoader = new URLClassLoader(new URL[]{cpRoot.toUri().toURL()}, null);

        // Build a location array: first a file URI, then a plain path (no scheme)
        String[] locations = new String[] {
                tempFile.toUri().toString(),
                "cpconfig.properties" // no scheme – will trigger class‑path lookup
        };

        TestLoader loader = new TestLoader() {
            // expose the protected method with a custom classloader
            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
                return super.loadConfigSources(locations, ordinal, classLoader);
            }
        };

        List<ConfigSource> sources = loader.loadConfigSources(locations, 600, cpLoader);

        // Expect two ConfigSources: one from the file, one from the class‑path
        assertEquals(2, sources.size());

        // Verify that both URLs were recorded
        assertEquals(2, loader.recordedUrls.size());

        // The first recorded URL must be the file URL
        assertEquals(tempFile.toUri().toURL(), loader.recordedUrls.get(0));

        // The second recorded URL must be the class‑path resource URL (file URL of cpFile)
        assertEquals(cpFile.toUri().toURL(), loader.recordedUrls.get(1));
    }

    /* ---------------------------------------------------------------------- */
    /*  Test: tryJar – a jar URI is converted to a URL and passed to          */
    /*  loadConfigSource.                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTryJarResource() throws Exception {
        // Create a temporary JAR file containing a single entry
        Path jarFile = Files.createTempFile("test", ".jar");
        jarFile.toFile().deleteOnExit();

        // Build a simple JAR with one entry "jarconfig.properties"
        try (java.util.jar.JarOutputStream jos = new java.util.jar.JarOutputStream(Files.newOutputStream(jarFile))) {
            java.util.jar.JarEntry entry = new java.util.jar.JarEntry("jarconfig.properties");
            jos.putNextEntry(entry);
            jos.write("key=value".getBytes());
            jos.closeEntry();
        }

        // Construct a jar URI pointing to the entry inside the JAR
        URI jarUri = new URI("jar:" + jarFile.toUri().toString() + "!/jarconfig.properties");

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.invokeTryJar(jarUri, 700);

        // The jar entry should be turned into a ConfigSource
        assertEquals(1, sources.size());
        ConfigSource cs = sources.get(0);
        assertEquals(700, cs.getOrdinal());
        assertTrue(cs.getName().startsWith("jar:file")); // typical jar URL representation

        // Verify that the URL passed to loadConfigSource is a proper jar URL
        assertEquals(1, loader.recordedUrls.size());
        URL recorded = loader.recordedUrls.get(0);
        assertTrue(recorded.toString().startsWith("jar:file"));
    }
}

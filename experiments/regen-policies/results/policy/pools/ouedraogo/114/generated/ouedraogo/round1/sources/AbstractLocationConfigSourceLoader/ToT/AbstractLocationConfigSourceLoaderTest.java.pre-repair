package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoaderTest {

    /** Simple {@link ConfigSource} implementation used for all tests. */
    private static class TestConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        TestConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override public Map<String, String> getProperties() { return Collections.unmodifiableMap(props); }
        @Override public Set<String> getPropertyNames() { return Collections.unmodifiableSet(props.keySet()); }
        @Override public String getValue(String propertyName) { return props.get(propertyName); }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /**
     * Concrete loader used in tests.  It records every call to {@link #loadConfigSource(URL, int)} so we can
     * assert that the correct URLs are processed.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final String[] extensions;
        private final List<URL> loadedUrls = new ArrayList<>();

        TestLoader(String... extensions) {
            this.extensions = extensions;
        }

        @Override protected String[] getFileExtensions() { return extensions; }

        @Override protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            loadedUrls.add(url);
            // Return a deterministic ConfigSource for verification.
            Map<String, String> props = new HashMap<>();
            props.put("url", url.toString());
            return new TestConfigSource("source-" + url.getPath(), ordinal, props);
        }

        List<URL> getLoadedUrls() {
            return Collections.unmodifiableList(loadedUrls);
        }

        // Helper to reset the recorded URLs between tests.
        void reset() { loadedUrls.clear(); }
    }

    private Path tempFile;
    private Path tempDir;
    private TestLoader loader;

    @Before
    public void setUp() throws IOException {
        // Create a temporary file with a supported extension.
        tempFile = Files.createTempFile("test", ".properties");
        Files.writeString(tempFile, "key=value");

        // Create a temporary directory containing two files.
        tempDir = Files.createTempDirectory("testDir");
        Files.writeString(tempDir.resolve("a.properties"), "a=1");
        Files.writeString(tempDir.resolve("b.properties"), "b=2");

        loader = new TestLoader("properties");
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(tempDir)) {
            for (Path p : ds) Files.deleteIfExists(p);
        }
        Files.deleteIfExists(tempDir);
        loader.reset();
    }

    /** -----------------------------------------------------------------------
     *  1. loadConfigSources – file, directory and explicit class‑loader handling
     *  ----------------------------------------------------------------------- */
    @Test
    public void testLoadConfigSourcesFileAndDirectory() {
        // Single file location
        List<ConfigSource> fileSources = loader.loadConfigSources(tempFile.toUri().toString(), 100);
        assertThat(fileSources, hasSize(2)); // main + profile source
        assertThat(loader.getLoadedUrls(), hasSize(1));
        assertThat(loader.getLoadedUrls().get(0).toURI(), is(tempFile.toUri()));

        loader.reset();

        // Directory location – should load both files inside the directory.
        List<ConfigSource> dirSources = loader.loadConfigSources(tempDir.toUri().toString(), 200);
        // Each file produces a main source + a profile source → 2 files × 2 = 4
        assertThat(dirSources, hasSize(4));
        assertThat(loader.getLoadedUrls(), containsInAnyOrder(
                tempDir.resolve("a.properties").toUri().toURL(),
                tempDir.resolve("b.properties").toUri().toURL()));
    }

    /** -----------------------------------------------------------------------
     *  2. tryFileSystem – missing file with failOnMissingFile = true
     *  ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class) // ConfigMessages.msg.failedToLoadResource throws IllegalArgumentException
    public void testTryFileSystemMissingFileFailsWhenConfigured() throws Exception {
        // Subclass that forces failOnMissingFile()
        TestLoader strictLoader = new TestLoader("properties") {
            @Override protected boolean failOnMissingFile() { return true; }
        };
        // Build a URI that points to a non‑existent file.
        URI missing = new File("nonexistent-" + System.nanoTime() + ".properties").toURI();
        // Directly call the protected method via reflection.
        List<ConfigSource> result = strictLoader.tryFileSystem(missing, 10);
        assertTrue(result.isEmpty()); // not reached – exception expected
    }

    /** -----------------------------------------------------------------------
     *  3. tryClassPath – successful load via a custom ClassLoader
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTryClassPathLoadsResource() throws Exception {
        // Create a temporary file that will act as a class‑path resource.
        Path resourceFile = Files.createTempFile("classpath", ".properties");
        Files.writeString(resourceFile, "c=3");
        URL resourceUrl = resourceFile.toUri().toURL();

        // Custom ClassLoader that returns the above URL for any request.
        ClassLoader customCL = new URLClassLoader(new URL[]{resourceUrl}) {
            @Override public Enumeration<URL> getResources(String name) {
                // The loader expects the exact path component.
                if (name.endsWith(resourceFile.getFileName().toString())) {
                    return Collections.enumeration(List.of(resourceUrl));
                }
                return Collections.emptyEnumeration();
            }
        };

        // Use a dummy URI whose path matches the file name.
        URI uri = new URI("classpath:" + resourceFile.getFileName().toString());

        List<ConfigSource> cs = loader.tryClassPath(uri, 300, customCL);
        // One main source and one profile source
        assertThat(cs, hasSize(2));
        assertThat(loader.getLoadedUrls(), contains(resourceUrl));
    }

    /** -----------------------------------------------------------------------
     *  4. fallbackToUnknownProtocol – resources discovered via ClassLoader#getResources
     *  ----------------------------------------------------------------------- */
    @Test
    public void testFallbackToUnknownProtocol() throws Exception {
        // Prepare a temporary file that will be returned by the custom ClassLoader.
        Path fallbackFile = Files.createTempFile("fallback", ".properties");
        Files.writeString(fallbackFile, "f=4");
        URL fallbackUrl = fallbackFile.toUri().toURL();

        ClassLoader fallbackCL = new URLClassLoader(new URL[]{fallbackUrl}) {
            @Override public Enumeration<URL> getResources(String name) {
                // Return the file when the exact string matches the URI we will pass.
                if (name.equals("my/unknown/resource")) {
                    return Collections.enumeration(List.of(fallbackUrl));
                }
                return Collections.emptyEnumeration();
            }
        };

        // The URI uses an unknown scheme, forcing the fallback path.
        URI unknown = new URI("unknown://my/unknown/resource");

        List<ConfigSource> result = loader.fallbackToUnknownProtocol(unknown, 400, fallbackCL);
        // Expect a main source + a profile source.
        assertThat(result, hasSize(2));
        assertThat(loader.getLoadedUrls(), contains(fallbackUrl));
    }

    /** -----------------------------------------------------------------------
     *  5. tryJar – loading a resource inside a jar URL
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTryJarLoadsResource() throws Exception {
        // Create a temporary jar file containing a single entry.
        Path jarPath = Files.createTempFile("test", ".jar");
        try (java.util.jar.JarOutputStream jos = new java.util.jar.JarOutputStream(Files.newOutputStream(jarPath))) {
            java.util.jar.JarEntry entry = new java.util.jar.JarEntry("inside.properties");
            jos.putNextEntry(entry);
            jos.write("k=v".getBytes());
            jos.closeEntry();
        }

        // Build a jar URI that points to the entry.
        URI jarUri = new URI("jar:" + jarPath.toUri().toString() + "!/inside.properties");

        List<ConfigSource> cs = loader.tryJar(jarUri, 500);
        // One main source + one profile source
        assertThat(cs, hasSize(2));
        // The loader records the URL that points inside the jar.
        assertTrue(loader.getLoadedUrls().get(0).toString().startsWith("jar:"));
    }

    /** -----------------------------------------------------------------------
     *  6. tryHttpResource – simple HTTP‑like URI handling
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTryHttpResource() throws Exception {
        URI httpUri = new URI("http://example.com/config.properties");
        List<ConfigSource> cs = loader.tryHttpResource(httpUri, 600);
        // Main source + profile factory source
        assertThat(cs, hasSize(2));
        assertThat(loader.getLoadedUrls(), contains(httpUri.toURL()));
    }

    /** -----------------------------------------------------------------------
     *  7. validExtension – with and without configured extensions
     *  ----------------------------------------------------------------------- */
    @Test
    public void testValidExtensionBehaviour() {
        // Loader with no extensions – everything is accepted.
        TestLoader anyExtLoader = new TestLoader();
        assertTrue(anyExtLoader.validExtension("anything.txt"));
        assertTrue(anyExtLoader.validExtension("noExtension"));

        // Loader with specific extensions.
        assertTrue(loader.validExtension("file.properties"));
        assertFalse(loader.validExtension("file.xml"));
    }

    /** -----------------------------------------------------------------------
     *  8. addProfileName – verifies proper URI construction for various cases
     *  ----------------------------------------------------------------------- */
    @Test
    public void testAddProfileName() throws Exception {
        // Simple file URI
        URI base = new URI("file:/path/config.yaml");
        URI profiled = invokeAddProfileName(base, "dev", "yaml");
        assertEquals("/path/config-dev.yaml", profiled.getPath());

        // URI without extension
        URI baseNoExt = new URI("file:/path/config");
        URI profiledNoExt = invokeAddProfileName(baseNoExt, "test", "properties");
        assertEquals("/path/config-test.properties", profiledNoExt.getPath());

        // JAR scheme – ensure recursive handling.
        URI jarBase = new URI("jar:file:/tmp/my.jar!/config.properties");
        URI jarProfiled = invokeAddProfileName(jarBase, "prod", "properties");
        assertTrue(jarProfiled.toString().startsWith("jar:file:/tmp/my.jar!/config-prod.properties"));
    }

    /** Helper to call the private static method addProfileName via reflection. */
    private static URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    /** -----------------------------------------------------------------------
     *  9. ConfigurableProfileConfigSourceFactory – priority and profile source generation
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConfigurableProfileConfigSourceFactory() throws Exception {
        URI base = new URI("file:/path/app.properties");
        ConfigurableProfileConfigSourceFactory factory = loader.new ConfigurableProfileConfigSourceFactory(base, 1000);

        // Verify priority
        assertEquals(OptionalInt.of(1000), factory.getPriority());

        // Request profile sources for two profiles.
        List<String> profiles = List.of("dev", "prod");
        List<ConfigSource> produced = new ArrayList<>();
        for (ConfigSource cs : factory.getProfileConfigSources(profiles)) {
            produced.add(cs);
        }

        // For each profile we have one extension ("properties") → two profile sources.
        assertThat(produced, hasSize(2));
        // Ordinals should increase according to the algorithm.
        assertEquals(1001, produced.get(0).getOrdinal()); // prod (processed first)
        assertEquals(1002, produced.get(1).getOrdinal()); // dev
        // Ensure the URLs used contain the profile name.
        List<URL> urls = loader.getLoadedUrls();
        assertThat(urls, hasSize(2));
        assertThat(urls.get(0).toString(), containsString("-prod."));
        assertThat(urls.get(1).toString(), containsString("-dev."));
    }

    /** -----------------------------------------------------------------------
     * 10. ConfigSourcePathConsumer – accepts a Path and adds main + profile sources
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConfigSourcePathConsumerAcceptsFile() throws Exception {
        List<ConfigSource> list = new ArrayList<>();
        ConfigSourcePathConsumer consumer = loader.new ConfigSourcePathConsumer(1500, list);
        consumer.accept(tempFile);
        // Should have added a main source and a profile source.
        assertThat(list, hasSize(2));
        assertEquals(1500, list.get(0).getOrdinal());
        // The loader recorded the URL.
        assertThat(loader.getLoadedUrls(), contains(tempFile.toUri().toURL()));
    }

    /** -----------------------------------------------------------------------
     * 11. ConfigSourceClassPathConsumer – accepts a Path from a custom ClassLoader
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConfigSourceClassPathConsumerAcceptsPath() throws Exception {
        // Create a temporary class‑path file.
        Path cpFile = Files.createTempFile("cp", ".properties");
        Files.writeString(cpFile, "cp=1");
        URL cpUrl = cpFile.toUri().toURL();

        // Custom ClassLoader that pretends the resource is present.
        ClassLoader cpLoader = new URLClassLoader(new URL[]{cpUrl}) {
            @Override public java.util.stream.Stream<URL> resources(String name) {
                if (name.equals(cpFile.getFileName().toString())) {
                    return java.util.stream.Stream.of(cpUrl);
                }
                return java.util.stream.Stream.empty();
            }
        };

        List<ConfigSource> list = new ArrayList<>();
        URI resourceUri = new URI("classpath:" + cpFile.getFileName().toString());
        ConfigSourceClassPathConsumer consumer = loader.new ConfigSourceClassPathConsumer(cpLoader, resourceUri, 1700, list);
        consumer.accept(cpFile);
        // One main source + a configurable profile source.
        assertThat(list, hasSize(2));
        assertEquals(1700, list.get(0).getOrdinal());
        // Verify that the loader recorded the URL of the main source.
        assertThat(loader.getLoadedUrls(), contains(cpUrl));
    }

    /** -----------------------------------------------------------------------
     * 12. loadConfigSources – unsupported scheme triggers the expected exception
     *  ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadConfigSourcesUnsupportedScheme() {
        loader.loadConfigSources(new String[]{"ftp://example.com/config.properties"}, 2000);
    }
}

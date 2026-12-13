package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigSourceClassPathConsumer;
import io.smallrye.config.AbstractLocationConfigSourceLoader.ConfigurableProfileConfigSourceFactory;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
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
     * Concrete loader used for the tests. It recognises the {@code properties} extension
     * and creates {@link SimpleConfigSource} instances.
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
            return new String[] {"properties"};
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }
    }

    /* -------------------------------------------------------
     *  Tests for validExtension()
     * ------------------------------------------------------- */

    @Test
    public void testValidExtension_NoExtensionsMeansAllAreValid() {
        TestLoader loader = new TestLoader() {
            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }
        };
        assertTrue(loader.validExtension("anything.txt"));
        assertTrue(loader.validExtension("noExtension"));
    }

    @Test
    public void testValidExtension_WithExtensions() {
        TestLoader loader = new TestLoader();
        assertTrue(loader.validExtension("config.properties"));
        assertFalse(loader.validExtension("config.yml"));
    }

    /* -------------------------------------------------------
     *  Tests for addProfileName()
     * ------------------------------------------------------- */

    @Test
    public void testAddProfileName_NormalFile() throws Exception {
        URI base = new URI("file:/tmp/application.properties");
        URI profiled = invokeAddProfileName(base, "dev", "properties");
        assertEquals("/tmp/application-dev.properties", profiled.getPath());
    }

    @Test
    public void testAddProfileName_JarScheme() throws Exception {
        URI inner = new URI("file:/tmp/lib.jar!/config.properties");
        // The outer jar URI as used by the loader
        URI jarUri = new URI("jar", inner.toString(), null);
        URI profiled = invokeAddProfileName(jarUri, "test", "properties");
        // Expected: jar:file:/tmp/lib.jar!/config-test.properties
        assertTrue(profiled.toString().startsWith("jar:file:/tmp/lib.jar!/config-test.properties"));
    }

    // Helper to invoke the private static method addProfileName via reflection
    private URI invokeAddProfileName(URI uri, String profile, String ext) throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);
        return (URI) m.invoke(null, uri, profile, ext);
    }

    /* -------------------------------------------------------
     *  Tests for loadConfigSources() – single file
     * ------------------------------------------------------- */

    @Test
    public void testLoadConfigSources_SingleFile() throws Exception {
        File file = folder.newFile("app.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.loadConfigSources(file.getAbsolutePath(), 100);
        // For a regular file we expect the main source + a profile source wrapper
        assertEquals(2, sources.size());
        assertEquals(file.toURI().toURL().toString(), sources.get(0).getName());
        assertEquals(100, sources.get(0).getOrdinal());
    }

    /* -------------------------------------------------------
     *  Tests for loadConfigSources() – directory handling
     * ------------------------------------------------------- */

    @Test
    public void testLoadConfigSources_Directory() throws Exception {
        File dir = folder.newFolder("configDir");
        // two valid files, one invalid
        File f1 = new File(dir, "one.properties");
        File f2 = new File(dir, "two.properties");
        File f3 = new File(dir, "ignore.txt");
        Files.write(f1.toPath(), Collections.singleton("a=1"));
        Files.write(f2.toPath(), Collections.singleton("b=2"));
        Files.write(f3.toPath(), Collections.singleton("c=3"));

        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.loadConfigSources(dir.getAbsolutePath(), 200);
        // each valid file creates 2 ConfigSources (main + profile wrapper)
        assertEquals(4, sources.size());
        Set<String> names = new HashSet<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertTrue(names.contains(f1.toURI().toURL().toString()));
        assertTrue(names.contains(f2.toURI().toURL().toString()));
    }

    /* -------------------------------------------------------
     *  Tests for tryFileSystem() – missing file with failOnMissingFile = true
     * ------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testTryFileSystem_MissingFileFailsWhenFlagSet() throws Exception {
        Path nonExistent = folder.getRoot().toPath().resolve("does-not-exist.properties");
        URI uri = nonExistent.toUri();
        TestLoader loader = new TestLoader(true);
        loader.tryFileSystem(uri, 10);
    }

    /* -------------------------------------------------------
     *  Tests for fallbackToUnknownProtocol()
     * ------------------------------------------------------- */

    @Test
    public void testFallbackToUnknownProtocol_ResourceFound() throws Exception {
        // create a resource that will be found via ClassLoader.getResources()
        File resourceFile = folder.newFile("fallback.properties");
        Files.write(resourceFile.toPath(), Collections.singleton("x=y"));

        URLClassLoader cl = new URLClassLoader(new URL[] { folder.getRoot().toURI().toURL() });
        URI uri = new URI("fallback.properties"); // scheme is null, path is the name
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.fallbackToUnknownProtocol(uri, 123, cl);
        assertEquals(2, sources.size());
        ConfigSource main = sources.get(0);
        assertEquals(resourceFile.toURI().toURL().toString(), main.getName());
        assertEquals(123, main.getOrdinal());
    }

    /* -------------------------------------------------------
     *  Tests for tryJar()
     * ------------------------------------------------------- */

    @Test
    public void testTryJar_JarResource() throws Exception {
        // Create a temporary JAR file containing a single entry
        File jarFile = folder.newFile("test.jar");
        try (java.util.jar.JarOutputStream jos = new java.util.jar.JarOutputStream(new FileOutputStream(jarFile))) {
            java.util.jar.JarEntry entry = new java.util.jar.JarEntry("resource.properties");
            jos.putNextEntry(entry);
            jos.write("k=v".getBytes());
            jos.closeEntry();
        }

        URI jarUri = new URI("jar", jarFile.toURI().toString() + "!/resource.properties", null);
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.tryJar(jarUri, 555);
        assertEquals(2, sources.size());
        assertEquals(jarUri.toString(), sources.get(0).getName());
        assertEquals(555, sources.get(0).getOrdinal());
    }

    /* -------------------------------------------------------
     *  Tests for tryHttpResource()
     * ------------------------------------------------------- */

    @Test
    public void testTryHttpResource_ValidExtension() throws Exception {
        URI httpUri = new URI("http://example.com/config.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 777);
        assertEquals(2, sources.size());
        assertEquals(httpUri.toString(), sources.get(0).getName());
        assertEquals(777, sources.get(0).getOrdinal());
    }

    @Test
    public void testTryHttpResource_InvalidExtension() throws Exception {
        URI httpUri = new URI("http://example.com/config.txt");
        TestLoader loader = new TestLoader();

        List<ConfigSource> sources = loader.tryHttpResource(httpUri, 777);
        // No valid extension -> empty list
        assertTrue(sources.isEmpty());
    }

    /* -------------------------------------------------------
     *  Tests for ConfigurableProfileConfigSourceFactory
     * ------------------------------------------------------- */

    @Test
    public void testConfigurableProfileConfigSourceFactory_LoadsProfileResources() throws Exception {
        // base resource
        File base = folder.newFile("base.properties");
        Files.write(base.toPath(), Collections.singleton("a=b"));

        // profile specific resource (dev)
        File dev = folder.newFile("base-dev.properties");
        Files.write(dev.toPath(), Collections.singleton("c=d"));

        URLClassLoader cl = new URLClassLoader(new URL[] { folder.getRoot().toURI().toURL() });
        URI baseUri = new URI("base.properties");
        TestLoader loader = new TestLoader();

        ConfigurableProfileConfigSourceFactory factory = loader.profileConfigSourceFactory(baseUri, 50);
        List<String> profiles = Collections.singletonList("dev");
        Iterable<ConfigSource> profileSources = factory.getProfileConfigSources(profiles);

        List<ConfigSource> list = new ArrayList<>();
        profileSources.forEach(list::add);
        // Expect one profile ConfigSource (the dev one)
        assertEquals(1, list.size());
        ConfigSource cs = list.get(0);
        assertEquals(dev.toURI().toURL().toString(), cs.getName());
        // Ordinal should be base ordinal + 1 (as there is one profile)
        assertEquals(51, cs.getOrdinal());
    }

    /* -------------------------------------------------------
     *  Tests for ConfigSourcePathConsumer
     * ------------------------------------------------------- */

    @Test
    public void testConfigSourcePathConsumer_AddsMainAndProfileSources() throws Exception {
        File file = folder.newFile("sample.properties");
        Files.write(file.toPath(), Collections.singleton("k=v"));
        URI uri = file.toURI();
        TestLoader loader = new TestLoader();

        List<ConfigSource> collected = new ArrayList<>();
        ConfigSourcePathConsumer consumer = loader.new ConfigSourcePathConsumer(300, collected);
        consumer.accept(file.toPath());

        assertEquals(2, collected.size());
        assertEquals(file.toURI().toURL().toString(), collected.get(0).getName());
        assertEquals(300, collected.get(0).getOrdinal());
    }

    /* -------------------------------------------------------
     *  Tests for ConfigSourceClassPathConsumer (fallback path)
     * ------------------------------------------------------- */

    @Test
    public void testConfigSourceClassPathConsumer_AddsSourcesWhenResourceOnClassPath() throws Exception {
        // Create a class‑path resource
        File resource = folder.newFile("cpresource.properties");
        Files.write(resource.toPath(), Collections.singleton("x=y"));
        URLClassLoader cl = new URLClassLoader(new URL[] { folder.getRoot().toURI().toURL() });

        URI uri = new URI("cpresource.properties");
        TestLoader loader = new TestLoader();

        List<ConfigSource> collected = new ArrayList<>();
        ConfigSourceClassPathConsumer consumer = loader.new ConfigSourceClassPathConsumer(cl, uri, 400, collected);
        consumer.accept(resource.toPath());

        // main source + profile wrapper
        assertEquals(2, collected.size());
        assertEquals(resource.toURI().toURL().toString(), collected.get(0).getName());
        assertEquals(400, collected.get(0).getOrdinal());
    }

    /* -------------------------------------------------------
     *  Helper to invoke private method toURL()
     * ------------------------------------------------------- */

    @Test
    public void testToURL_ValidURI() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("toURL", URI.class);
        m.setAccessible(true);
        URI uri = new URI("file:/tmp/test.txt");
        URL url = (URL) m.invoke(null, uri);
        assertEquals("file", url.getProtocol());
        assertEquals("/tmp/test.txt", url.getPath());
    }
}

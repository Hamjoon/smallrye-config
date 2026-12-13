package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoaderTest {

    /** Simple {@link ConfigSource} implementation used by the test loader. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
        @Override public String getValue(String propertyName) { return null; }
        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
    }

    /**
     * Concrete loader used for the tests. It accepts {@code .properties} files and creates a {@link DummyConfigSource}
     * for every URL it receives.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // No real I/O – simply wrap the URL as a DummyConfigSource.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        /** expose the protected URI converter for a direct test */
        Converter<URI> getUriConverter() {
            return new URIConverter();
        }
    }

    private TestLoader loader;
    private Path tempFile;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        loader = new TestLoader();
        tempFile = Files.createTempFile("test", ".properties");
        Files.write(tempFile, Collections.singletonList("dummy=1"));
        tempDir = Files.createTempDirectory("testDir");
        // two valid files and one invalid inside the directory
        Files.createFile(tempDir.resolve("a.properties"));
        Files.createFile(tempDir.resolve("b.properties"));
        Files.createFile(tempDir.resolve("ignore.txt"));
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    /** loadConfigSources with a {@code null} location must return an empty list. */
    @Test
    public void testLoadConfigSources_nullLocation_returnsEmpty() {
        List<ConfigSource> result = loader.loadConfigSources((String) null, 100);
        assertTrue(result.isEmpty());
    }

    /** A simple file URI with a supported extension should result in a single ConfigSource. */
    @Test
    public void testLoadConfigSources_fileUriLoadsSingleSource() {
        String location = tempFile.toUri().toString(); // file://...
        List<ConfigSource> result = loader.loadConfigSources(location, 200);
        assertEquals(1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals(location, cs.getName());
        assertEquals(200, cs.getOrdinal());
    }

    /** When a directory is supplied all files with a supported extension must be loaded. */
    @Test
    public void testLoadConfigSources_directoryLoadsAllValidFiles() {
        String location = tempDir.toUri().toString(); // directory URI
        List<ConfigSource> result = loader.loadConfigSources(location, 300);
        // only the two *.properties files should be loaded
        assertEquals(2, result.size());
        Set<String> names = new HashSet<>();
        for (ConfigSource cs : result) {
            names.add(cs.getName());
            assertEquals(300, cs.getOrdinal());
        }
        assertTrue(names.contains(tempDir.resolve("a.properties").toUri().toString()));
        assertTrue(names.contains(tempDir.resolve("b.properties").toUri().toString()));
    }

    /** The {@code validExtension} method must honour the extensions returned by {@code getFileExtensions}. */
    @Test
    public void testValidExtension_logic() throws Exception {
        // use reflection to access the private method
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m.setAccessible(true);

        // supported extension
        assertTrue((Boolean) m.invoke(loader, "myfile.properties"));
        // unsupported extension
        assertFalse((Boolean) m.invoke(loader, "myfile.txt"));
        // when no extensions are declared (override to return empty array)
        AbstractLocationConfigSourceLoader loaderNoExt = new AbstractLocationConfigSourceLoader() {
            @Override protected String[] getFileExtensions() { return new String[0]; }
            @Override protected ConfigSource loadConfigSource(URL url, int ordinal) { return null; }
        };
        java.lang.reflect.Method m2 = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("validExtension", String.class);
        m2.setAccessible(true);
        assertTrue((Boolean) m2.invoke(loaderNoExt, "anyfile.xyz"));
    }

    /** Verify that {@code addProfileName} correctly inserts the profile token before the file extension. */
    @Test
    public void testAddProfileName_nonJarUri() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);

        URI original = new URI("file:/config/application.properties");
        URI profiled = (URI) m.invoke(loader, original, "dev", "properties");
        assertEquals("file:/config/application-dev.properties", profiled.toString());
    }

    /** The same method must correctly handle a {@code jar} scheme URI. */
    @Test
    public void testAddProfileName_jarUri() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("addProfileName", URI.class, String.class, String.class);
        m.setAccessible(true);

        URI original = new URI("jar:file:/my.jar!/config/application.properties");
        URI profiled = (URI) m.invoke(loader, original, "test", "properties");
        assertEquals("jar:file:/my.jar!/config/application-test.properties", profiled.toString());
    }

    /** The {@code URIConverter} must translate a valid string into a {@link URI}. */
    @Test
    public void testUriConverter_success() {
        Converter<URI> converter = loader.getUriConverter();
        URI uri = converter.convert("http://example.com/config.properties");
        assertEquals("http", uri.getScheme());
        assertEquals("/config.properties", uri.getPath());
    }

    /** The {@code URIConverter} must throw an {@link IllegalArgumentException} for an invalid URI. */
    @Test(expected = IllegalArgumentException.class)
    public void testUriConverter_invalidUri() {
        loader.getUriConverter().convert("http://[invalid]");
    }

    /** The protected {@code tryHttpResource} method should load the main source and a profile wrapper. */
    @Test
    public void testTryHttpResource_createsMainAndProfileWrapper() throws Exception {
        java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("tryHttpResource", URI.class, int.class);
        m.setAccessible(true);

        URI httpUri = new URI("http://example.com/app.properties");
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) m.invoke(loader, httpUri, 400);
        // first element = main source, second = ConfigurableConfigSource (profile factory wrapper)
        assertEquals(2, result.size());
        ConfigSource main = result.get(0);
        ConfigSource wrapper = result.get(1);
        assertEquals(httpUri.toString(), main.getName());
        assertEquals(400, main.getOrdinal());

        // the wrapper is an internal class – we only check its type name
        assertTrue(wrapper.getClass().getSimpleName().contains("ConfigurableConfigSource"));
    }

    /** The {@code ConfigSourcePathConsumer} must add a ConfigSource when accepting a valid Path. */
    @Test
    public void testConfigSourcePathConsumer_acceptsValidPath() throws Exception {
        Path valid = tempDir.resolve("c.properties");
        Files.createFile(valid);
        List<ConfigSource> list = new ArrayList<>();
        // instantiate the inner class via reflection
        java.lang.reflect.Constructor<?> ctor = AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer.class
                .getDeclaredConstructor(AbstractLocationConfigSourceLoader.class, int.class, List.class);
        ctor.setAccessible(true);
        Object consumer = ctor.newInstance(loader, 500, list);
        // invoke accept()
        java.lang.reflect.Method accept = AbstractLocationConfigSourceLoader.ConfigSourcePathConsumer.class
                .getDeclaredMethod("accept", Path.class);
        accept.setAccessible(true);
        accept.invoke(consumer, valid);
        assertEquals(1, list.size());
        ConfigSource cs = list.get(0);
        assertEquals(valid.toUri().toString(), cs.getName());
        assertEquals(500, cs.getOrdinal());
    }
}

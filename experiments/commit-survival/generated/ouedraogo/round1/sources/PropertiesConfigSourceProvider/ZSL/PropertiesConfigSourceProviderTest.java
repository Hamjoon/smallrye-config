package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProviderTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Helper that creates a temporary *.properties file with a single key/value pair.
     */
    private File createTempPropertiesFile(String fileName, String content) throws IOException {
        File file = tempFolder.newFile(fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    @Test
    public void testGetFileExtensions() {
        // location does not matter for this test
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("nonexistent", getClass().getClassLoader(), false);

        String[] extensions = provider.getFileExtensions();
        assertThat("extensions array should contain exactly one element", extensions, arrayWithSize(1));
        assertThat("the only supported extension must be 'properties'", extensions[0], is("properties"));
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        File propFile = createTempPropertiesFile("sample.properties", "foo=bar");
        URL url = propFile.toURI().toURL();

        // Use reflection to invoke the protected method loadConfigSource
        Method loadMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        PropertiesConfigSourceProvider dummyProvider =
                new PropertiesConfigSourceProvider("nonexistent", getClass().getClassLoader(), false);

        int testOrdinal = 123;
        Object result = loadMethod.invoke(dummyProvider, url, testOrdinal);
        assertNotNull("loadConfigSource should not return null", result);
        assertTrue("Result must be an instance of ConfigSource", result instanceof ConfigSource);
        ConfigSource cs = (ConfigSource) result;
        assertThat("Ordinal must be the one supplied", cs.getOrdinal(), is(testOrdinal));
        assertThat("Properties should contain the key we wrote", cs.getValue("foo"), is("bar"));
    }

    @Test
    public void testTryFileSystemWhenIncluded() throws Exception {
        File propFile = createTempPropertiesFile("fs-included.properties", "key1=value1");
        URI uri = propFile.toURI();

        // Provider with includeFileSystem = true
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("nonexistent", getClass().getClassLoader(), true);

        // Use reflection to call the protected tryFileSystem method
        Method tryFsMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFsMethod.setAccessible(true);

        int ordinal = 200;
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) tryFsMethod.invoke(provider, uri, ordinal);
        assertNotNull("Result list must not be null", sources);
        assertThat("When file system is included we must get at least one ConfigSource", sources, is(not(empty())));

        // Verify that the loaded source has the expected ordinal and contains the property we wrote
        ConfigSource cs = sources.get(0);
        assertThat(cs.getOrdinal(), is(ordinal));
        assertThat(cs.getValue("key1"), is("value1"));
    }

    @Test
    public void testTryFileSystemWhenExcluded() throws Exception {
        File propFile = createTempPropertiesFile("fs-excluded.properties", "key2=value2");
        URI uri = propFile.toURI();

        // Provider with includeFileSystem = false
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("nonexistent", getClass().getClassLoader(), false);

        // Use reflection to call the protected tryFileSystem method
        Method tryFsMethod = PropertiesConfigSourceProvider.class
                .getDeclaredMethod("tryFileSystem", URI.class, int.class);
        tryFsMethod.setAccessible(true);

        int ordinal = 300;
        @SuppressWarnings("unchecked")
        List<ConfigSource> sources = (List<ConfigSource>) tryFsMethod.invoke(provider, uri, ordinal);
        assertNotNull("Result list must not be null", sources);
        assertThat("When file system is excluded the result must be empty", sources, is(empty()));
    }

    @Test
    public void testStaticFactoryResourceIncludesFileSystem() throws Exception {
        // Create a temporary properties file
        File propFile = createTempPropertiesFile("static-resource.properties", "a=1");
        String location = propFile.getAbsolutePath(); // using absolute path as location

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(location, getClass().getClassLoader());

        // The provider should have loaded the file because includeFileSystem = true
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertThat("Static resource factory must load the file system resource", sources, is(not(empty())));

        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("a"), is("1"));
    }

    @Test
    public void testStaticFactoryClassPathResourceExcludesFileSystem() throws Exception {
        // Use a location that does not exist on the classpath; we only want to verify the flag behaviour
        String bogusLocation = "does/not/exist.properties";

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource(bogusLocation, getClass().getClassLoader());

        // Since includeFileSystem = false, tryFileSystem would return empty; the provider will therefore have an empty list
        List<ConfigSource> sources = provider.getConfigSources(getClass().getClassLoader());
        assertThat("Class‑path factory should not load a file‑system resource when the file does not exist on class‑path", sources, is(empty()));
    }

    @Test
    public void testPropertiesSourcesConvenienceMethod() throws Exception {
        File propFile = createTempPropertiesFile("convenient.properties", "x=y");
        String location = propFile.getAbsolutePath();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location, getClass().getClassLoader());

        assertThat("Convenient propertiesSources should return a non‑empty list", sources, is(not(empty())));
        ConfigSource cs = sources.get(0);
        assertThat(cs.getValue("x"), is("y"));
    }

    @Test
    public void testClassPathSourcesConvenienceMethod() throws Exception {
        // Use a location that is not present on the class‑path; the method should simply return an empty list
        String location = "nonexistent/on/classpath.properties";

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location, getClass().getClassLoader());

        assertThat("classPathSources should return an empty list when nothing is found", sources, is(empty()));
    }

    @Test
    public void testGetConfigSourcesReturnsSameInstanceList() {
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider("nonexistent", getClass().getClassLoader(), false);

        List<ConfigSource> firstCall = provider.getConfigSources(getClass().getClassLoader());
        List<ConfigSource> secondCall = provider.getConfigSources(getClass().getClassLoader());

        assertSame("getConfigSources should return the same list instance each time", firstCall, secondCall);
    }
}

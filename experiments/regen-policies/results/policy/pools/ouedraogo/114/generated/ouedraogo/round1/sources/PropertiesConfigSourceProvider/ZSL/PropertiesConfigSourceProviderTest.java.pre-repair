/*
 * Comprehensive JUnit 4 test suite for {@link PropertiesConfigSourceProvider}.
 *
 * This test class validates:
 *  - Construction and loading of configuration sources from a location.
 *  - The behaviour of {@code getConfigSources()}.
 *  - The file‑extension filter returned by {@code getFileExtensions()}.
 *  - The protected {@code loadConfigSource(URL, int)} method.
 *  - The {@code tryFileSystem(URI, int)} delegation based on the {@code includeFileSystem} flag.
 *  - All static factory methods.
 *
 * The tests use real temporary property files (no mocking of library classes) and
 * a custom {@code URLClassLoader} to simulate class‑path resources.
 */
package io.smallrye.config;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProviderTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Helper method to create a simple {@code .properties} file with a single key/value.
     */
    private File createTempPropertiesFile(String fileName, String content) throws IOException {
        File file = temporaryFolder.newFile(fileName);
        try (Writer writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    /**
     * Exposes the protected {@code tryFileSystem} method for testing.
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        public TestableProvider(String location, ClassLoader cl, boolean includeFileSystem) {
            super(location, cl, includeFileSystem);
        }

        public List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }

        // Expose protected loadConfigSource for direct testing
        public ConfigSource invokeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }

        // Expose protected getFileExtensions for direct testing
        public String[] invokeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testConstructorLoadsConfigSourcesFromFileSystem() throws Exception {
        // Create a temporary properties file on the file system
        File propFile = createTempPropertiesFile("fs-test.properties", "fs.key=fsValue");
        String location = propFile.toURI().toString(); // e.g. file:/tmp/.../fs-test.properties

        // Use the constructor that includes the file system (includeFileSystem = true)
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location,
                Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull("Config sources list must not be null", sources);
        assertFalse("Config sources list should contain at least one source", sources.isEmpty());

        // Verify that the loaded ConfigSource can read the property we wrote
        ConfigSource cs = sources.get(0);
        assertEquals("fsValue", cs.getValue("fs.key"));
    }

    @Test
    public void testGetConfigSourcesReturnsSameListInstance() throws Exception {
        File propFile = createTempPropertiesFile("list-test.properties", "a=1");
        String location = propFile.toURI().toString();

        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location,
                Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> firstCall = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        List<ConfigSource> secondCall = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // The provider stores the list internally; both calls should return the same instance
        assertSame("Subsequent calls must return the same list instance", firstCall, secondCall);
    }

    @Test
    public void testGetFileExtensionsReturnsOnlyProperties() throws Exception {
        TestableProvider provider = new TestableProvider("", null, true);
        String[] extensions = provider.invokeGetFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        File propFile = createTempPropertiesFile("load-test.properties", "k=v");
        URL url = propFile.toURI().toURL();

        TestableProvider provider = new TestableProvider("", null, true);
        ConfigSource cs = provider.invokeLoadConfigSource(url, 200);

        assertNotNull("Returned ConfigSource must not be null", cs);
        assertTrue("Returned ConfigSource should be instance of PropertiesConfigSource",
                cs instanceof PropertiesConfigSource);
        // Verify that the ordinal we passed is honoured (PropertiesConfigSource implements ConfigSource)
        assertEquals(200, cs.getOrdinal());
        // Verify that the property is readable
        assertEquals("v", cs.getValue("k"));
    }

    @Test
    public void testTryFileSystemDelegatesWhenIncludeFileSystemIsTrue() throws Exception {
        File propFile = createTempPropertiesFile("fs-delegate.properties", "x=y");
        URI uri = propFile.toURI();

        TestableProvider provider = new TestableProvider("", null, true);
        List<ConfigSource> result = provider.invokeTryFileSystem(uri, 150);

        assertNotNull(result);
        assertFalse("When includeFileSystem=true, tryFileSystem should return at least one source", result.isEmpty());

        ConfigSource cs = result.get(0);
        assertEquals("y", cs.getValue("x"));
        assertEquals(150, cs.getOrdinal());
    }

    @Test
    public void testTryFileSystemReturnsEmptyWhenIncludeFileSystemIsFalse() throws Exception {
        File propFile = createTempPropertiesFile("fs-skip.properties", "skip=me");
        URI uri = propFile.toURI();

        TestableProvider provider = new TestableProvider("", null, false);
        List<ConfigSource> result = provider.invokeTryFileSystem(uri, 100);

        assertNotNull(result);
        assertTrue("When includeFileSystem=false, tryFileSystem must return empty list", result.isEmpty());
    }

    @Test
    public void testStaticFactoryResourceIncludesFileSystem() throws Exception {
        File propFile = createTempPropertiesFile("static-resource.properties", "staticKey=staticValue");
        String location = propFile.toURI().toString();

        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.resource(location,
                Thread.currentThread().getContextClassLoader());

        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertFalse("static resource should have loaded at least one source", sources.isEmpty());

        ConfigSource cs = sources.get(0);
        assertEquals("staticValue", cs.getValue("staticKey"));
    }

    @Test
    public void testStaticFactoryClassPathResourceExcludesFileSystem() throws Exception {
        // Prepare a temporary directory that will act as a custom class‑path
        File tempDir = temporaryFolder.newFolder("custom-classpath");
        File propFile = new File(tempDir, "cp-test.properties");
        try (Writer w = new FileWriter(propFile)) {
            w.write("cp.key=cpValue");
        }

        // Create a URLClassLoader that points to the temporary directory
        URLClassLoader customClassLoader = new URLClassLoader(new URL[] { tempDir.toURI().toURL() },
                Thread.currentThread().getContextClassLoader());

        // Use the classPathResource factory (includeFileSystem = false)
        PropertiesConfigSourceProvider provider = PropertiesConfigSourceProvider.classPathResource("cp-test.properties",
                customClassLoader);

        List<ConfigSource> sources = provider.getConfigSources(customClassLoader);
        assertFalse("classpath resource should have loaded at least one source", sources.isEmpty());

        ConfigSource cs = sources.get(0);
        assertEquals("cpValue", cs.getValue("cp.key"));
    }

    @Test
    public void testPropertiesSourcesConvenienceMethod() throws Exception {
        File propFile = createTempPropertiesFile("convenient.properties", "cKey=cValue");
        String location = propFile.toURI().toString();

        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location,
                Thread.currentThread().getContextClassLoader());

        assertFalse("Convenient method should return non‑empty list", sources.isEmpty());
        ConfigSource cs = sources.get(0);
        assertEquals("cValue", cs.getValue("cKey"));
    }

    @Test
    public void testClassPathSourcesConvenienceMethod() throws Exception {
        // Setup a temporary class‑path directory containing a properties file
        File tempDir = temporaryFolder.newFolder("cp-convenient");
        File propFile = new File(tempDir, "convenient-cp.properties");
        try (Writer w = new FileWriter(propFile)) {
            w.write("cpConvenient=ok");
        }

        URLClassLoader cl = new URLClassLoader(new URL[] { tempDir.toURI().toURL() },
                Thread.currentThread().getContextClassLoader());

        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("convenient-cp.properties", cl);

        assertFalse("Convenient classPath method should return non‑empty list", sources.isEmpty());
        ConfigSource cs = sources.get(0);
        assertEquals("ok", cs.getValue("cpConvenient"));
    }
}

package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProviderTest {

    /**
     * Helper subclass that exposes protected methods for testing.
     */
    private static class TestablePropertiesConfigSourceProvider extends PropertiesConfigSourceProvider {
        TestablePropertiesConfigSourceProvider(String location, ClassLoader classLoader, boolean includeFileSystem) {
            super(location, classLoader, includeFileSystem);
        }

        @Override
        public String[] getFileExtensions() {
            return super.getFileExtensions();
        }

        public List<ConfigSource> exposeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    /**
     * Verify that the provider reports the correct file extensions.
     */
    @Test
    public void testGetFileExtensions() {
        TestablePropertiesConfigSourceProvider provider =
                new TestablePropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), false);
        String[] extensions = provider.getFileExtensions();
        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("There should be exactly one supported extension", 1, extensions.length);
        assertEquals("Supported extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * When the provider is created with {@code includeFileSystem = false},
     * {@code tryFileSystem} must return an empty list.
     */
    @Test
    public void testTryFileSystemExcluded() throws Exception {
        TestablePropertiesConfigSourceProvider provider =
                new TestablePropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), false);

        // Use a dummy URI – the method should ignore it because the flag is false.
        URI dummyUri = new URI("file:/nonexistent/path.properties");
        List<ConfigSource> result = provider.exposeTryFileSystem(dummyUri, ConfigSource.DEFAULT_ORDINAL);
        assertNotNull("Result must not be null", result);
        assertTrue("Result must be empty when file‑system inclusion is disabled", result.isEmpty());
    }

    /**
     * When {@code includeFileSystem = true}, {@code tryFileSystem} should attempt to load
     * a properties file from the file system and return a non‑empty list if the file exists.
     */
    @Test
    public void testTryFileSystemIncluded() throws IOException {
        // Create a temporary .properties file on the file system
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("key1=value1\n");
            writer.write("key2=value2\n");
        }

        // Build a provider that allows file‑system loading
        TestablePropertiesConfigSourceProvider provider =
                new TestablePropertiesConfigSourceProvider("", Thread.currentThread().getContextClassLoader(), true);

        // Convert the file to a URI and invoke the protected method via the test subclass
        URI fileUri = tempFile.toURI();
        List<ConfigSource> sources = provider.exposeTryFileSystem(fileUri, ConfigSource.DEFAULT_ORDINAL);

        assertNotNull("Returned list must not be null", sources);
        assertFalse("Returned list must contain at least one ConfigSource for an existing file", sources.isEmpty());

        // Verify that the loaded ConfigSource contains the expected property
        ConfigSource cs = sources.get(0);
        assertNotNull("ConfigSource must not be null", cs);
        // The ConfigSource interface defines getValue(String) – we use reflection to avoid compile‑time coupling
        try {
            String value = (String) cs.getClass().getMethod("getValue", String.class).invoke(cs, "key1");
            assertEquals("value1", value);
        } catch (Exception e) {
            fail("Unable to read property from ConfigSource: " + e);
        }
    }

    /**
     * The static factory method {@code resource} must create a provider that includes the file system.
     * We verify this indirectly by checking that a properties file on the file system is loaded.
     */
    @Test
    public void testStaticResourceFactoryLoadsFileSystem() throws IOException {
        // Create another temporary properties file
        File tempFile = File.createTempFile("static", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("staticKey=staticValue\n");
        }

        // Use the absolute path as the location string
        String location = tempFile.getAbsolutePath();

        // The static factory should include the file system (includeFileSystem = true)
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(location,
                Thread.currentThread().getContextClassLoader());

        assertNotNull("Result list must not be null", sources);
        assertFalse("Result list must contain at least one ConfigSource", sources.isEmpty());

        ConfigSource cs = sources.get(0);
        try {
            String value = (String) cs.getClass().getMethod("getValue", String.class).invoke(cs, "staticKey");
            assertEquals("staticValue", value);
        } catch (Exception e) {
            fail("Unable to read property from ConfigSource: " + e);
        }
    }

    /**
     * The static factory method {@code classPathResource} must create a provider that does *not*
     * include the file system. When we point it to a file that exists only on the file system,
     * the returned list should be empty.
     */
    @Test
    public void testStaticClassPathFactoryExcludesFileSystem() throws IOException {
        // Create a temporary properties file that is *not* on the classpath
        File tempFile = File.createTempFile("classpath", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("cpKey=cpValue\n");
        }

        String location = tempFile.getAbsolutePath();

        // The class‑path factory must not look at the file system, so we expect an empty list
        List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(location,
                Thread.currentThread().getContextClassLoader());

        assertNotNull("Result list must not be null", sources);
        assertTrue("Result list must be empty because the file system is excluded", sources.isEmpty());
    }

    /**
     * Verify that {@code getConfigSources} returns the same list that was loaded during construction.
     */
    @Test
    public void testGetConfigSourcesReturnsLoadedList() throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("list", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("listKey=listValue\n");
        }

        String location = tempFile.getAbsolutePath();

        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(location,
                Thread.currentThread().getContextClassLoader(), true);

        List<ConfigSource> viaMethod = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertNotNull("Config sources list must not be null", viaMethod);
        assertFalse("Config sources list must contain at least one element", viaMethod.isEmpty());

        // The internal list should be the same instance returned by the public method
        // (we cannot access the private field directly, but we can assert that repeated calls return the same list)
        List<ConfigSource> secondCall = provider.getConfigSources(Thread.currentThread().getContextClassLoader());
        assertSame("Subsequent calls must return the same list instance", viaMethod, secondCall);
    }
}

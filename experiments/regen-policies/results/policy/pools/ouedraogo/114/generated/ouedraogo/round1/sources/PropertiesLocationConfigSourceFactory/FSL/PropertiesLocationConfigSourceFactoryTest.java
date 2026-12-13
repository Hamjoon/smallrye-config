package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;


import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceContext} used for testing.
     * It provides no configuration values and an empty iterator of names.
     */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        @Override
        public java.util.List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public java.util.List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    @Test
    public void testGetFileExtensionsReturnsPropertiesOnly() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        // The array must contain exactly one element: "properties"
        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("There must be exactly one file extension", 1, extensions.length);
        assertEquals("The file extension must be 'properties'", "properties", extensions[0]);

        // Ensure a new array is returned each call (defensive copy)
        String[] secondCall = factory.getFileExtensions();
        assertNotSame("Each call should return a new array instance", extensions, secondCall);
        assertArrayEquals("Contents of the two calls must be equal", extensions, secondCall);
    }

    @Test
    public void testGetConfigSourcesDoesNotThrowAndReturnsIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = new SimpleConfigSourceContext();

        // The method should never throw, even when the context is empty.
        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull("Returned Iterable must not be null", sources);

        // The iterable may be empty – we only assert that we can iterate without error.
        int count = 0;
        for (ConfigSource cs : sources) {
            assertNotNull("ConfigSource elements must not be null", cs);
            count++;
        }
        // No expectation on count; just ensure iteration works.
        assertTrue("Iteration should complete without exception", true);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSourceAndReadsValues() throws Exception {
        // Create a temporary .properties file with a known key/value pair.
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("myKey=myValue\n");
            writer.flush();
        }

        URL fileUrl = tempFile.toURI().toURL();
        int ordinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // The loadConfigSource method is protected in the superclass,
        // therefore we invoke it via reflection.
        Method loadMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        ConfigSource configSource = (ConfigSource) loadMethod.invoke(factory, fileUrl, ordinal);
        assertNotNull("loadConfigSource must return a non‑null ConfigSource", configSource);
        assertEquals("Ordinal must be set on the ConfigSource", ordinal, configSource.getOrdinal());

        // Verify that the ConfigSource can read the property we wrote.
        assertEquals("The value read from the properties file must match",
                "myValue", configSource.getValue("myKey"));

        // Verify that the name of the ConfigSource contains the file name (implementation detail)
        String name = configSource.getName();
        assertNotNull("ConfigSource name must not be null", name);
        assertTrue("ConfigSource name should contain the temporary file name",
                name.contains(tempFile.getName()));
    }

    @Test
    public void testLoadConfigSourcePropagatesIOExceptionForInvalidUrl() throws Exception {
        // Construct a URL that points to a non‑existent resource using the "file" protocol.
        // The underlying PropertiesConfigSource constructor will attempt to open the stream
        // and should throw an IOException which we expect to propagate.
        URI bogusUri = new URI("file:/nonexistent/path/does/not/exist.properties");
        URL bogusUrl = bogusUri.toURL();
        int ordinal = 1;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Method loadMethod = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        try {
            loadMethod.invoke(factory, bogusUrl, ordinal);
            fail("Expected an IOException to be thrown when loading a non‑existent properties file");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The underlying method declares IOException, which will be wrapped by reflection.
            Throwable cause = ite.getCause();
            assertTrue("Cause of the reflection exception must be an IOException",
                    cause instanceof IOException);
        }
    }
}

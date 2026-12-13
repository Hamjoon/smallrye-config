package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour of each public method</li>
 *   <li>Edge‑cases and exception handling for the protected {@code loadConfigSource}</li>
 * </ul>
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceContext} needed for testing.
     * All methods return neutral values (null / empty) because {@code getConfigSources}
     * in the current class hierarchy does not depend on any specific context data for
     * the basic execution path we are testing.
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
    }

    /**
     * Verify that the public method {@code getFileExtensions()} exists,
     * returns a non‑null array and that the array contains exactly one element
     * equal to {@code "properties"}.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("File extensions array must not be null", extensions);
        assertEquals("There must be exactly one file extension", 1, extensions.length);
        assertEquals("The file extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * Verify that {@code getConfigSources(ConfigSourceContext)} returns a non‑null
     * {@link Iterable}. The concrete content depends on the runtime environment,
     * therefore we only assert that the call does not throw and the result is iterable.
     */
    @Test
    public void testGetConfigSourcesReturnsIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull("getConfigSources must not return null", sources);

        // The iterable should be traversable even if it is empty.
        int count = 0;
        for (ConfigSource cs : sources) {
            assertNotNull("ConfigSource instance must not be null", cs);
            count++;
        }
        // No particular expectation on count – just ensure iteration works.
        assertThat("Iteration over config sources should complete without error", count, greaterThanOrEqualTo(0));
    }

    /**
     * Helper to invoke the protected {@code loadConfigSource(URL,int)} method via reflection.
     */
    private ConfigSource invokeLoadConfigSource(PropertiesLocationConfigSourceFactory factory, URL url, int ordinal)
            throws Exception {
        Method method = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        method.setAccessible(true);
        return (ConfigSource) method.invoke(factory, url, ordinal);
    }

    /**
     * Test that a valid properties file can be loaded successfully.
     * The temporary file contains a single property; the returned {@link ConfigSource}
     * must be an instance of {@code PropertiesConfigSource}.
     */
    @Test
    public void testLoadConfigSourceValidFile() throws Exception {
        // Create a temporary properties file.
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSource cs = invokeLoadConfigSource(factory, url, ordinal);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", cs);
        assertEquals("Returned ConfigSource must be of type PropertiesConfigSource",
                "io.smallrye.config.PropertiesConfigSource", cs.getClass().getName());

        // Verify that the ordinal is correctly set (the ConfigSource interface defines getOrdinal()).
        // The actual PropertiesConfigSource implementation stores the ordinal; we check via reflection
        // only if the method is present.
        Method getOrdinalMethod = cs.getClass().getMethod("getOrdinal");
        int actualOrdinal = (int) getOrdinalMethod.invoke(cs);
        assertEquals("Ordinal must be preserved", ordinal, actualOrdinal);
    }

    /**
     * Test that loading a non‑existent file results in an {@link IOException}.
     * The {@code PropertiesConfigSource} constructor attempts to read the URL,
     * which should fail for a missing file.
     */
    @Test
    public void testLoadConfigSourceMissingFileThrowsIOException() throws Exception {
        // Point to a location that does not exist.
        URI fakeUri = new URI("file", null, "/nonexistent/path/to/file.properties", null);
        URL url = fakeUri.toURL();
        int ordinal = 1;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        try {
            invokeLoadConfigSource(factory, url, ordinal);
            fail("Expected IOException when loading a missing file");
        } catch (Exception e) {
            // The reflection invocation wraps the original exception.
            Throwable cause = e.getCause();
            assertTrue("Cause must be an IOException", cause instanceof IOException);
        }
    }

    /**
     * Edge‑case: passing {@code null} as URL should result in a {@link NullPointerException}
     * (the underlying constructor of {@code PropertiesConfigSource} does not accept null).
     */
    @Test
    public void testLoadConfigSourceNullUrlThrowsNPE() throws Exception {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        try {
            invokeLoadConfigSource(factory, null, 0);
            fail("Expected NullPointerException when URL is null");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertTrue("Cause must be a NullPointerException", cause instanceof NullPointerException);
        }
    }
}

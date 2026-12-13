package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;


import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /*** Helper implementation of ConfigSourceContext – a minimal, real implementation
     *  (no mocking, no subclassing of library abstract classes). ***/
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
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    /**
     * Verify that the factory advertises the correct file extension.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Returned extensions array must not be null", extensions);
        assertEquals("Exactly one extension should be advertised", 1, extensions.length);
        assertEquals("The advertised extension must be \"properties\"", "properties", extensions[0]);
    }

    /**
     * The {@code loadConfigSource} method should create a {@link PropertiesConfigSource}
     * that can read values from the supplied URL and respects the given ordinal.
     */
    @Test
    public void testLoadConfigSourceSuccess() throws Exception {
        // ---- create a temporary .properties file ----
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("myKey=myValue\n");
        }

        URL url = tempFile.toURI().toURL();
        int expectedOrdinal = 150;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // loadConfigSource is protected, but the test class lives in the same package,
        // therefore it is accessible.
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        assertNotNull("ConfigSource must not be null", configSource);
        assertTrue("ConfigSource should be an instance of PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);

        // Verify that the ordinal is correctly set
        assertEquals("Ordinal must match the one supplied to loadConfigSource",
                expectedOrdinal, configSource.getOrdinal());

        // Verify that the value can be read back
        assertEquals("The value read from the properties file must match",
                "myValue", configSource.getValue("myKey"));
    }

    /**
     * When the URL points to a non‑existent file, {@code loadConfigSource} must propagate
     * an {@link IOException}. This tests the error path.
     */
    @Test(expected = IOException.class)
    public void testLoadConfigSourceMissingFile() throws Exception {
        // Build a URL that points to a file that does not exist
        File nonExistent = new File("this-file-does-not-exist-12345.properties");
        URI uri = nonExistent.toURI();
        URL url = uri.toURL();

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // This call is expected to throw IOException
        factory.loadConfigSource(url, 100);
    }

    /**
     * {@code getConfigSources} simply delegates to the superclass implementation.
     * The contract guarantees a non‑null {@link Iterable}. With a minimal context
     * (no locations, no profiles) the result should be empty but not null.
     */
    @Test
    public void testGetConfigSourcesDelegation() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        assertNotNull("getConfigSources must never return null", sources);
        // The default implementation returns a collection; with an empty context it should be empty.
        assertFalse("The iterable should be empty for an empty context", sources.iterator().hasNext());
    }
}

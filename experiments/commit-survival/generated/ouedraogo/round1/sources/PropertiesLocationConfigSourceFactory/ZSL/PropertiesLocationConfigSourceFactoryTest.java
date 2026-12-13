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

    /**
     * Simple {@link ConfigSourceContext} implementation that returns no values,
     * no profiles and an empty iterator. This satisfies the contract without
     * needing any external library behaviour.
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
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    @Test
    public void testGetFileExtensions_returnsOnlyProperties() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Extensions array must not be null", extensions);
        assertEquals("Exactly one extension should be reported", 1, extensions.length);
        assertEquals("The reported extension must be 'properties'", "properties", extensions[0]);
    }

    @Test
    public void testLoadConfigSource_createsPropertiesConfigSourceWithCorrectOrdinalAndContent()
            throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
            writer.flush();
        }

        URL url = tempFile.toURI().toURL();
        int expectedOrdinal = 200;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        assertNotNull("ConfigSource must not be null", configSource);
        assertEquals("Ordinal must match the supplied value", expectedOrdinal, configSource.getOrdinal());

        // Verify that the property is actually loaded
        assertEquals("myValue", configSource.getProperties().get("my.key"));
    }

    @Test
    public void testGetConfigSources_returnsNonNullIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        assertNotNull("Iterable of ConfigSource must not be null", sources);
        // The default implementation will try to locate configuration files; in a clean test
        // environment there may be none, but the contract guarantees an Iterable.
        // We'll simply iterate to ensure no unexpected exceptions are thrown.
        for (ConfigSource source : sources) {
            assertNotNull("Each ConfigSource in the iterable must be non‑null", source);
        }
    }
}

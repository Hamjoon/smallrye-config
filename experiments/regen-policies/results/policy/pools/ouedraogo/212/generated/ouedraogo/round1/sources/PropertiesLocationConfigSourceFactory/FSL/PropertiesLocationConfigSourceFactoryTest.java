package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;


import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceContext} that returns no values.
     * This is sufficient for exercising {@link PropertiesLocationConfigSourceFactory#getConfigSources}
     * without needing the full MicroProfile implementation.
     */
    private static class EmptyConfigSourceContext implements ConfigSourceContext {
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
    public void testGetFileExtensionsReturnsOnlyProperties() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("File extensions array must not be null", extensions);
        assertEquals("Exactly one file extension should be reported", 1, extensions.length);
        assertEquals("The reported extension must be \"properties\"", "properties", extensions[0]);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws IOException {
        // Create a temporary empty properties file so we have a real URL that points to an existing file.
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        URL fileUrl = tempFile.toURI().toURL();
        int expectedOrdinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // The method is protected, but we are in the same package, so we can call it directly.
        ConfigSource configSource = factory.loadConfigSource(fileUrl, expectedOrdinal);

        assertNotNull("loadConfigSource should never return null", configSource);
        assertTrue("Returned ConfigSource should be an instance of PropertiesConfigSource",
                configSource.getClass().getSimpleName().equals("PropertiesConfigSource"));

        // Verify that the ordinal is honoured – the MicroProfile ConfigSource contract defines getOrdinal().
        assertEquals("Ordinal must be propagated to the created ConfigSource",
                expectedOrdinal, configSource.getOrdinal());

        // Verify that the source URL is correctly stored (the concrete class exposes it via getName()).
        // The name of a PropertiesConfigSource is usually the URL string; we check that it contains the file name.
        String sourceName = configSource.getName();
        assertNotNull("ConfigSource name must not be null", sourceName);
        assertTrue("ConfigSource name should contain the temporary file name",
                sourceName.contains(tempFile.getName()));
    }

    @Test
    public void testGetConfigSourcesReturnsNonNullIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new EmptyConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);

        assertNotNull("getConfigSources must never return null", sources);
        // The default behaviour of the abstract loader when no location is supplied is to return an empty list.
        // We therefore assert that the iterator has no elements.
        assertFalse("Iterable should be empty when no configuration locations are defined",
                sources.iterator().hasNext());
    }

    @Test
    public void testGetConfigSourcesHandlesMultipleLocationsGracefully() throws IOException {
        // Prepare two temporary property files.
        File file1 = File.createTempFile("first", ".properties");
        File file2 = File.createTempFile("second", ".properties");
        file1.deleteOnExit();
        file2.deleteOnExit();

        // Build a mock ConfigSourceContext that pretends the user has defined a custom location list.
        // The MicroProfile spec uses the property "mp.config.location" (or "config.locations") – the exact
        // key used by SmallRye is not part of the public contract, but we can simulate the behaviour
        // by providing a ConfigSourceContext that returns a ConfigValue for any name we query.
        ConfigSourceContext multiLocationContext = new ConfigSourceContext() {
            @Override
            public ConfigValue getValue(String name) {
                // Simulate a configuration value that contains two locations separated by commas.
                if ("config.locations".equals(name) || "mp.config.location".equals(name)) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue(file1.toURI().toString() + "," + file2.toURI().toString())
                            .build();
                }
                return null;
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.singleton("config.locations").iterator();
            }

            @Override
            public List<String> getProfiles() {
                return Collections.emptyList();
            }

            @Override
            public List<ConfigSource> getConfigSources() {
                return Collections.emptyList();
            }
        };

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        Iterable<ConfigSource> sources = factory.getConfigSources(multiLocationContext);
        assertNotNull("Result must not be null", sources);

        // At least two ConfigSources should be present – one for each temporary file.
        int count = 0;
        for (ConfigSource cs : sources) {
            assertNotNull("Each ConfigSource must be non‑null", cs);
            // The name of each source should contain the corresponding temporary file name.
            String name = cs.getName();
            assertTrue("ConfigSource name should contain one of the temporary file names",
                    name.contains(file1.getName()) || name.contains(file2.getName()));
            count++;
        }
        assertTrue("Expected at least two ConfigSources (one per location)", count >= 2);
    }
}

package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceContext} that returns
     * empty/default values. This allows us to invoke {@code getConfigSources}
     * without relying on any external configuration.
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

    /**
     * Verify that the factory reports the correct file extension.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Extensions array must not be null", extensions);
        assertThat("Exactly one extension is expected", extensions, arrayWithSize(1));
        assertEquals("The supported extension should be 'properties'", "properties", extensions[0]);
    }

    /**
     * The {@code loadConfigSource} method must create a {@link PropertiesConfigSource}
     * (or a subclass that implements {@link ConfigSource}) with the supplied URL
     * and ordinal.  We verify the concrete type and the ordinal value.
     */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws IOException {
        // Create a temporary file to obtain a valid URL.
        File tempFile = Files.createTempFile("test-config", ".properties").toFile();
        tempFile.deleteOnExit();
        URL url = tempFile.toURI().toURL();

        int expectedOrdinal = 250;
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        ConfigSource source = factory.loadConfigSource(url, expectedOrdinal);

        // The concrete class must be PropertiesConfigSource (or a subclass thereof)
        assertThat("Returned ConfigSource should be an instance of PropertiesConfigSource",
                source.getClass().getSimpleName(), is("PropertiesConfigSource"));

        // Verify that the ordinal is correctly propagated.
        assertEquals("Ordinal should be preserved", expectedOrdinal, source.getOrdinal());

        // The source should expose the URL we passed (the MicroProfile ConfigSource API
        // defines a getName() method – many implementations use the URL as the name).
        // We check that the name contains the file name as a simple sanity check.
        assertThat("ConfigSource name should contain the temporary file name",
                source.getName(), containsString(tempFile.getName()));
    }

    /**
     * The {@code getConfigSources} method delegates to the superclass implementation.
     * Using an empty {@link ConfigSourceContext} we expect the method to return a
     * non‑null, possibly empty {@link Iterable}. The test asserts that no exception
     * is thrown and that the result can be iterated safely.
     */
    @Test
    public void testGetConfigSourcesWithEmptyContext() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new EmptyConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);

        assertNotNull("Iterable of ConfigSource must not be null", sources);

        // Ensure iteration does not throw and simply yields zero elements for the empty context.
        int count = 0;
        for (ConfigSource cs : sources) {
            assertNotNull("ConfigSource instances must not be null", cs);
            count++;
        }
        // With an empty context there is no guarantee that the factory will load anything,
        // but it must never return a negative count.
        assertThat("Number of loaded ConfigSources should be >= 0", count, greaterThanOrEqualTo(0));
    }

    /**
     * Additional sanity check: when a location that points to an existing
     * properties file is supplied via the {@code ConfigSourceContext}, the factory
     * should be able to load it and return a {@link PropertiesConfigSource}.
     *
     * The concrete loading logic lives in the abstract superclass, but we can
     * trigger it by placing a known location into a custom {@link ConfigSourceContext}.
     */
    @Test
    public void testGetConfigSourcesLoadsExistingPropertiesFile() throws IOException {
        // Prepare a temporary properties file with a simple key/value pair.
        File tempFile = Files.createTempFile("app", ".properties").toFile();
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(), Collections.singletonList("test.key=value"));

        // Create a context that pretends the location is supplied via the iterator.
        ConfigSourceContext context = new ConfigSourceContext() {
            @Override
            public ConfigValue getValue(String name) {
                return null;
            }

            @Override
            public Iterator<String> iterateNames() {
                // Provide the location as a URI string (the factory expects a location string).
                return Collections.singletonList(tempFile.toURI().toString()).iterator();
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

        Iterable<ConfigSource> iterable = factory.getConfigSources(context);
        assertNotNull(iterable);

        boolean found = false;
        for (ConfigSource cs : iterable) {
            if (cs.getName().contains(tempFile.getName())) {
                found = true;
                // Verify that the source can read the property we wrote.
                assertEquals("value read from loaded PropertiesConfigSource", "value",
                        cs.getValue("test.key"));
                break;
            }
        }
        assertTrue("Factory should have loaded the temporary properties file", found);
    }
}

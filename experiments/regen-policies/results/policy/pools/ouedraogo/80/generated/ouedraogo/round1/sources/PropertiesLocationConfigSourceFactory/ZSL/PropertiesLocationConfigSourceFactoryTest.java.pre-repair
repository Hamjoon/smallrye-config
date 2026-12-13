package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.lang.reflect.Method;

/**
 * JUnit‑4 test suite for {@link PropertiesLocationConfigSourceFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>the {@code getFileExtensions()} contract – it must return a single entry {@code "properties"}.</li>
 *   <li>the protected {@code loadConfigSource(URL,int)} method – exercised via reflection to verify that a
 *       {@code PropertiesConfigSource} instance is created with the supplied URL and ordinal.</li>
 *   <li>the {@code getConfigSources(ConfigSourceContext)} method – exercised with a minimal concrete
 *       {@link ConfigSourceContext} implementation to ensure it returns a non‑null {@link Iterable}
 *       and does not throw.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; all required objects are created directly
 * from the public constructors or via simple test‑specific implementations.</p>
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple {@link ConfigSourceContext} implementation that returns no values,
     * no names and relies on the default implementations for {@code getProfiles()}
     * and {@code getConfigSources()}.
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

    @Test
    public void testGetFileExtensionsReturnsProperties() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();
        assertNotNull("File extensions array must not be null", extensions);
        assertArrayEquals("Factory must report exactly one extension: \"properties\"",
                new String[] { "properties" }, extensions);
    }

    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        // Create a temporary .properties file on the file‑system
        File tempFile = File.createTempFile("test-config", ".properties");
        tempFile.deleteOnExit();

        // Write a tiny property into the file so that the underlying PropertiesConfigSource
        // has something to read (the content itself is not asserted here).
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("demo.key=demoValue\n");
        }

        URL fileUrl = tempFile.toURI().toURL();
        int expectedOrdinal = 250;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // The method under test is protected; obtain it via reflection
        Method loadMethod = PropertiesLocationConfigSourceFactory.class
                .getDeclaredMethod("loadConfigSource", URL.class, int.class);
        loadMethod.setAccessible(true);

        ConfigSource configSource = (ConfigSource) loadMethod.invoke(factory, fileUrl, expectedOrdinal);
        assertNotNull("loadConfigSource must return a non‑null ConfigSource", configSource);

        // The concrete class is expected to be PropertiesConfigSource.
        // As we cannot import it directly (it is not part of the supplied snippet),
        // we assert by simple class‑name comparison.
        assertEquals("ConfigSource implementation should be PropertiesConfigSource",
                "PropertiesConfigSource", configSource.getClass().getSimpleName());

        // Verify that the ordinal supplied to the factory is reflected in the created source.
        // The ConfigSource interface (from MicroProfile) defines getOrdinal().
        // Use reflection to avoid a compile‑time dependency on the exact method signature.
        Method getOrdinalMethod = ConfigSource.class.getMethod("getOrdinal");
        int actualOrdinal = (int) getOrdinalMethod.invoke(configSource);
        assertEquals("Ordinal supplied to loadConfigSource must be preserved",
                expectedOrdinal, actualOrdinal);

        // The name of the source should contain the file name for easier debugging.
        String sourceName = configSource.getName();
        assertNotNull("ConfigSource name must not be null", sourceName);
        assertTrue("ConfigSource name should contain the file name",
                sourceName.contains(tempFile.getName()));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyWhenNoResources() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);
        assertNotNull("getConfigSources must never return null", sources);

        // The iterator should be empty because the test context supplies no locations or profiles.
        int count = 0;
        for (ConfigSource src : sources) {
            count++;
        }
        assertEquals("With an empty context, no ConfigSource should be discovered", 0, count);
    }
}

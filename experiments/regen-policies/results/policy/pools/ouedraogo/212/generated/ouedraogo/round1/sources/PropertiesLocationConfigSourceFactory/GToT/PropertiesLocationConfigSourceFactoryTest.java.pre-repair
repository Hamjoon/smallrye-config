package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Unit tests for {@link PropertiesLocationConfigSourceFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures and basic behaviour.</li>
 *   <li>Edge‑case handling for {@code loadConfigSource} (missing file, I/O errors).</li>
 *   <li>Verification that {@code getFileExtensions} returns the expected array.</li>
 *   <li>Basic sanity check that {@code getConfigSources} delegates to the super‑class
 *       without throwing.</li>
 * </ul>
 *
 * No mocking of SmallRye library types is performed – real objects are created
 * using the public constructors that are available in the supplied API.
 */
public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Simple stub implementation of {@link ConfigSourceContext}.  The factory under test
     * does not use any of the methods defined in this interface for the scenarios we
     * exercise, so a minimal implementation is sufficient.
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

    /**
     * Verify that {@code getFileExtensions()} returns exactly one entry – the string
     * {@code "properties"} – and that a new array instance is returned on each call.
     */
    @Test
    public void testGetFileExtensions() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        String[] extensions1 = factory.getFileExtensions();
        String[] extensions2 = factory.getFileExtensions();

        assertNotNull("Returned array must not be null", extensions1);
        assertThat("Exactly one extension should be reported", extensions1, arrayWithSize(1));
        assertEquals("The extension must be \"properties\"", "properties", extensions1[0]);

        // Ensure a fresh array is returned (no accidental caching)
        assertNotSame("Each call should return a new array instance", extensions1, extensions2);
    }

    /**
     * Basic sanity test for {@code getConfigSources(ConfigSourceContext)}.
     * The method delegates to the superclass; we only assert that it does not
     * throw and returns a non‑null {@link Iterable}.
     */
    @Test
    public void testGetConfigSourcesReturnsIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext context = new SimpleConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        assertNotNull("The iterable of ConfigSource must not be null", sources);
        // The default implementation in the abstract superclass returns an empty iterable
        // when no locations are configured, so we simply verify that iteration works.
        assertFalse("The iterable should be empty when no locations are configured",
                sources.iterator().hasNext());
    }

    /**
     * Verify that {@code loadConfigSource(URL, int)} creates a {@link PropertiesConfigSource}
     * instance with the expected URL and ordinal.
     *
     * @throws Exception if the temporary file cannot be created
     */
    @Test
    public void testLoadConfigSourceCreatesPropertiesConfigSource() throws Exception {
        // Create a temporary .properties file with a single key/value pair
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("sample.key=sampleValue\n");
        }

        URL url = tempFile.toURI().toURL();
        int expectedOrdinal = 123;

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", configSource);
        assertThat("Returned ConfigSource must be an instance of PropertiesConfigSource",
                configSource, instanceOf(PropertiesConfigSource.class));

        // The MicroProfile ConfigSource contract defines getOrdinal()
        // (the concrete PropertiesConfigSource implements this method)
        int actualOrdinal = configSource.getOrdinal();
        assertEquals("The ordinal supplied to loadConfigSource must be preserved",
                expectedOrdinal, actualOrdinal);
    }

    /**
     * Edge‑case test: loading a configuration source from a URL that does not point
     * to an existing file must result in an {@link IOException}.
     *
     * @throws Exception if unexpected exceptions are thrown
     */
    @Test(expected = IOException.class)
    public void testLoadConfigSourceThrowsOnMissingFile() throws Exception {
        // Build a URL that points to a non‑existent file
        File nonExistent = new File("this_file_does_not_exist_12345.properties");
        assertFalse("The test file must not exist on disk", nonExistent.exists());

        URL missingUrl = nonExistent.toURI().toURL();

        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // The call is expected to throw IOException because the underlying
        // PropertiesConfigSource constructor attempts to open the stream.
        factory.loadConfigSource(missingUrl, 100);
    }

    /**
     * Verify that {@code failOnMissingFile()} (inherited from the abstract
     * superclass) returns {@code false} – the default behaviour of the SmallRye
     * implementation.  This is not a public method of the concrete class, but
     * confirming the inherited default helps ensure that edge‑case handling
     * (missing files) behaves as expected in other tests.
     */
    @Test
    public void testInheritedFailOnMissingFileDefault() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        // Using reflection because the method is protected in the abstract class
        try {
            java.lang.reflect.Method m = AbstractLocationConfigSourceFactory.class
                    .getDeclaredMethod("failOnMissingFile");
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(factory);
            assertFalse("Default implementation of failOnMissingFile should be false", result);
        } catch (Exception e) {
            fail("Reflection failed while checking failOnMissingFile: " + e);
        }
    }
}

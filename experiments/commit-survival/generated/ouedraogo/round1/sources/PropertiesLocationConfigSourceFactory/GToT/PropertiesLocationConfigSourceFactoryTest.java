package io.smallrye.config;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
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

    // ----------------------------------------------------------------------
    // Helper / stub implementations
    // ----------------------------------------------------------------------
    /**
     * Minimal stub of {@link ConfigSourceContext}.  All methods return empty / null
     * values because the {@code PropertiesLocationConfigSourceFactory} does not
     * depend on any particular behaviour for these methods – it simply forwards
     * the call to {@code AbstractLocationConfigSourceFactory#getConfigSources}.
     */
    private static class StubConfigSourceContext implements ConfigSourceContext {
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
     * Exposes the protected {@code loadConfigSource} method of
     * {@link PropertiesLocationConfigSourceFactory} for testing.
     */
    private static class TestableFactory extends PropertiesLocationConfigSourceFactory {
        @Override
        public String[] getFileExtensions() {
            return super.getFileExtensions();
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return super.getConfigSources(context);
        }

        public ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    // ----------------------------------------------------------------------
    // 1. Tests for getFileExtensions()
    // ----------------------------------------------------------------------
    @Test
    public void testGetFileExtensions_returnsPropertiesExtension() {
        TestableFactory factory = new TestableFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Returned array must not be null", extensions);
        assertEquals("Exactly one extension should be reported", 1, extensions.length);
        assertEquals("The reported extension must be \"properties\"", "properties", extensions[0]);
    }

    @Test
    public void testGetFileExtensions_isDefensiveCopy() {
        TestableFactory factory = new TestableFactory();
        String[] first = factory.getFileExtensions();
        String[] second = factory.getFileExtensions();

        // The two arrays must be equal in content but not the same instance
        assertArrayEquals("Content of both calls must be equal", first, second);
        assertNotSame("Each call should return a new array instance", first, second);
    }

    // ----------------------------------------------------------------------
    // 2. Tests for getConfigSources(ConfigSourceContext)
    // ----------------------------------------------------------------------
    @Test
    public void testGetConfigSources_withEmptyContext_returnsEmptyIterable() {
        TestableFactory factory = new TestableFactory();
        ConfigSourceContext emptyContext = new StubConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);
        assertNotNull("Result must never be null", sources);
        assertFalse("Iterable should be empty when context provides no locations", sources.iterator().hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigSources_nullContext_throwsNPE() {
        TestableFactory factory = new TestableFactory();
        factory.getConfigSources(null);
    }

    // ----------------------------------------------------------------------
    // 3. Tests for loadConfigSource(URL,int)
    // ----------------------------------------------------------------------
    @Test
    public void testLoadConfigSource_validPropertiesFile_returnsPropertiesConfigSource() throws Exception {
        // Create a temporary *.properties file with a single property
        File propFile = temporaryFolder.newFile("test.properties");
        try (FileWriter writer = new FileWriter(propFile)) {
            writer.write("my.key=myValue\n");
        }

        URL url = propFile.toURI().toURL();
        int ordinal = 123;

        TestableFactory factory = new TestableFactory();
        ConfigSource source = factory.exposeLoadConfigSource(url, ordinal);

        assertNotNull("loadConfigSource must return a non‑null ConfigSource", source);
        assertEquals("Ordinal must be preserved", ordinal, source.getOrdinal());

        // Verify that the property can be read through the ConfigSource API
        assertEquals("myValue", source.getValue("my.key"));
    }

    @Test(expected = NullPointerException.class)
    public void testLoadConfigSource_nullUrl_throwsNPE() throws Exception {
        TestableFactory factory = new TestableFactory();
        factory.exposeLoadConfigSource(null, 0);
    }

    @Test
    public void testLoadConfigSource_nonExistentFile_throwsIOException() {
        // Build a URL that points to a file that does not exist
        File nonExistent = new File(temporaryFolder.getRoot(), "does-not-exist.properties");
        URL url = nonExistent.toURI().toURL();

        TestableFactory factory = new TestableFactory();
        try {
            factory.exposeLoadConfigSource(url, 0);
            fail("Expected an IOException because the file does not exist");
        } catch (IOException expected) {
            // Expected path – the underlying PropertiesConfigSource should try to read the file
            assertTrue("Exception message should contain file name",
                    expected.getMessage().contains("does-not-exist.properties"));
        }
    }

    @Test
    public void testLoadConfigSource_negativeOrdinal_isAccepted() throws Exception {
        File propFile = temporaryFolder.newFile("neg.properties");
        try (FileWriter writer = new FileWriter(propFile)) {
            writer.write("a=b\n");
        }
        URL url = propFile.toURI().toURL();

        TestableFactory factory = new TestableFactory();
        ConfigSource source = factory.exposeLoadConfigSource(url, -1);

        assertNotNull(source);
        assertEquals(-1, source.getOrdinal());
    }
}

package io.smallrye.config;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactoryTest {

    /**
     * Helper subclass that makes the protected {@code loadConfigSource}
     * method visible for testing.
     */
    private static class TestableFactory extends PropertiesLocationConfigSourceFactory {
        ConfigSource exposeLoadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    /**
     * Minimal {@link ConfigSourceContext} implementation required for the
     * {@code getConfigSources} tests. All methods return empty / null values.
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

    /* -------------------------------------------------------------
     *  Test 1 – getFileExtensions()
     * ------------------------------------------------------------- */
    @Test
    public void getFileExtensions_shouldReturnOnlyPropertiesExtension() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        String[] extensions = factory.getFileExtensions();

        assertNotNull("Extensions array must not be null", extensions);
        assertThat("Exactly one extension is expected", extensions, arrayWithSize(1));
        assertEquals("The sole extension must be \"properties\"", "properties", extensions[0]);
    }

    /* -------------------------------------------------------------
     *  Test 2 – getConfigSources(ConfigSourceContext)
     * ------------------------------------------------------------- */
    @Test
    public void getConfigSources_withEmptyContext_returnsEmptyIterable() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        ConfigSourceContext emptyContext = new EmptyConfigSourceContext();

        Iterable<ConfigSource> sources = factory.getConfigSources(emptyContext);
        assertNotNull("Iterable must not be null", sources);

        // Convert to a list for easy assertions
        List<ConfigSource> sourceList = new ArrayList<>();
        for (ConfigSource cs : sources) {
            sourceList.add(cs);
        }

        assertTrue("No config sources should be discovered with an empty context",
                sourceList.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void getConfigSources_withNullContext_throwsNPE() {
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        factory.getConfigSources(null); // should throw NPE according to the contract of the super‑class
    }

    /* -------------------------------------------------------------
     *  Test 3 – loadConfigSource(URL,int) – happy path
     * ------------------------------------------------------------- */
    @Test
    public void loadConfigSource_withValidPropertiesFile_returnsPropertiesConfigSource() throws Exception {
        // Create a temporary .properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=hello\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        TestableFactory factory = new TestableFactory();
        ConfigSource configSource = factory.exposeLoadConfigSource(url, ordinal);

        assertNotNull("ConfigSource must not be null", configSource);
        assertEquals("ConfigSource class must be PropertiesConfigSource",
                PropertiesConfigSource.class.getName(),
                configSource.getClass().getName());

        // Verify that the source can read the property we wrote
        String value = configSource.getValue("my.key");
        assertEquals("The property value must be read correctly", "hello", value);
    }

    /* -------------------------------------------------------------
     *  Test 4 – loadConfigSource(URL,int) – missing file
     * ------------------------------------------------------------- */
    @Test
    public void loadConfigSource_withNonExistingFile_throwsIOException() throws Exception {
        // Build a URL that points to a location that does not exist
        File nonExisting = new File("this_file_does_not_exist_12345.properties");
        assertFalse("File must not exist before the test", nonExisting.exists());
        URL url = nonExisting.toURI().toURL();
        int ordinal = 100;

        TestableFactory factory = new TestableFactory();

        try {
            factory.exposeLoadConfigSource(url, ordinal);
            fail("Expected an IOException because the file does not exist");
        } catch (IOException expected) {
            // Expected path – the exception message typically mentions the missing file
            assertThat(expected.getMessage(), containsString("not found"));
        }
    }

    /* -------------------------------------------------------------
     *  Test 5 – loadConfigSource with malformed URL (edge case)
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void loadConfigSource_withMalformedURL_throwsIllegalArgumentException() throws Exception {
        // A malformed URL (missing protocol) – URL constructor will throw MalformedURLException,
        // but we want to verify that our wrapper propagates the problem.
        URL malformed = new URL("file://<>"); // illegal characters

        TestableFactory factory = new TestableFactory();
        factory.exposeLoadConfigSource(malformed, 1);
    }
}

package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryFileSystem_6_STest {

    /**
     * Tests {@link AbstractLocationConfigSourceLoader#tryFileSystem(URI, int)} for both an existing
     * properties file and a non‑existent file. The concrete loader used in the test implements the
     * abstract {@code loadConfigSources} method by reading a {@code .properties} file and exposing it
     * as a {@link ConfigSource}.
     */
    @Test
    public void testTryFileSystem() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary .properties file with a single key/value pair
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("testKey=testValue\n");
        }

        URI existingUri = tempFile.toURI();

        // --------------------------------------------------------------
        // 2. Invoke tryFileSystem on the existing file and verify the result
        // --------------------------------------------------------------
        TestLoader loader = new TestLoader();
        int testOrdinal = 123;
        List<ConfigSource> result = loader.invokeTryFileSystem(existingUri, testOrdinal);

        assertEquals("Exactly one ConfigSource should be returned for an existing file", 1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals("The ConfigSource must expose the property value from the file", "testValue", cs.getValue("testKey"));
        assertEquals("The ConfigSource ordinal must match the supplied ordinal", testOrdinal, cs.getOrdinal());

        // --------------------------------------------------------------
        // 3. Invoke tryFileSystem on a non‑existent file and verify emptiness
        // --------------------------------------------------------------
        Path nonExistentPath = Paths.get(tempFile.getParentFile().toPath().toString(), "does-not-exist.properties");
        URI nonExistentUri = nonExistentPath.toUri();

        List<ConfigSource> emptyResult = loader.invokeTryFileSystem(nonExistentUri, testOrdinal);
        assertTrue("No ConfigSource should be returned for a non‑existent file", emptyResult.isEmpty());
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that exposes the protected {@code tryFileSystem} method for testing and
     * provides a simple {@code loadConfigSources} implementation capable of
     * reading {@code .properties} files.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Public wrapper that forwards to the protected {@code tryFileSystem} method.
         */
        public List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return tryFileSystem(uri, ordinal);
        }

        /**
         * Reads a {@code .properties} file located at {@code uri} and returns a
         * single {@link ConfigSource} exposing its contents.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(URI uri, int ordinal) {
            try (InputStream is = Files.newInputStream(Paths.get(uri))) {
                Properties props = new Properties();
                props.load(is);
                ConfigSource source = new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        Map<String, String> map = new HashMap<>();
                        for (String name : props.stringPropertyNames()) {
                            map.put(name, props.getProperty(name));
                        }
                        return map;
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        return props.stringPropertyNames();
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return props.getProperty(propertyName);
                    }

                    @Override
                    public String getName() {
                        return "test-properties-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }
                };
                return Collections.singletonList(source);
            } catch (Exception e) {
                // In case of any error (e.g., file not found) return an empty list,
                // mirroring the behaviour of the real implementation.
                return Collections.emptyList();
            }
        }

        /**
         * The {@code loadConfigSource(URL,int)} variant is not needed for this test,
         * so we simply return an empty list.
         */
        @Override
        protected List<ConfigSource> loadConfigSource(URL url, int ordinal) {
            return Collections.emptyList();
        }

        /**
         * The abstract {@code loadConfigSources(ConfigSourceContext)} method is not used
         * in this test suite.
         */
        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }
    }
}

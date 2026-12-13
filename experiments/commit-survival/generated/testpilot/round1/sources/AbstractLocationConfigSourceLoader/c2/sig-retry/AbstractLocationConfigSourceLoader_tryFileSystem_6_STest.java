package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryFileSystem_6_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code tryFileSystem} method
     * and provides a minimal implementation of the abstract {@code loadConfigSource}
     * method required by {@link AbstractLocationConfigSourceLoader}.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            // Not needed for this test
            return null;
        }

        /**
         * Minimal implementation that reads a {@code .properties} file from the supplied URL
         * and returns a {@link ConfigSource} exposing its contents with the given ordinal.
         */
        @Override
        public ConfigSource loadConfigSource(URL url, int ordinal) {
            try (InputStream is = url.openStream()) {
                Properties props = new Properties();
                props.load(is);
                return new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        Map<String, String> map = new HashMap<>();
                        for (String name : props.stringPropertyNames()) {
                            map.put(name, props.getProperty(name));
                        }
                        return map;
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return props.getProperty(propertyName);
                    }

                    @Override
                    public String getName() {
                        return "TestLoader:" + url;
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }
                };
            } catch (IOException e) {
                // In case of any I/O problem return null – the caller will treat it as “not loaded”.
                return null;
            }
        }

        /**
         * Helper that simply forwards to the protected {@code tryFileSystem} method.
         */
        List<ConfigSource> callTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        // ----- successful load from an existing file -----
        Path tempFile = Files.createTempFile("config", ".properties");
        Files.write(tempFile, "my.prop=123".getBytes(StandardCharsets.UTF_8));

        URI fileUri = tempFile.toUri();
        TestLoader loader = new TestLoader();

        List<ConfigSource> loaded = loader.callTryFileSystem(fileUri, 300);
        assertNotNull("Result must not be null", loaded);
        assertEquals("Exactly one ConfigSource should be returned", 1, loaded.size());

        ConfigSource cs = loaded.get(0);
        assertEquals("Ordinal must be the one supplied", 300, cs.getOrdinal());
        assertEquals("Property value must be read correctly", "123", cs.getValue("my.prop"));

        // ----- non‑existent file should yield an empty list -----
        Path nonExistent = tempFile.getParent().resolve("does-not-exist-" + System.nanoTime());
        List<ConfigSource> empty = loader.callTryFileSystem(nonExistent.toUri(), 100);
        assertTrue("Non‑existent file must return an empty list", empty.isEmpty());

        // ----- unsupported scheme (e.g., http) should also yield an empty list -----
        URI httpUri = new URI("http://example.com/config.properties");
        List<ConfigSource> emptyScheme = loader.callTryFileSystem(httpUri, 100);
        assertTrue("Unsupported URI scheme must return an empty list", emptyScheme.isEmpty());

        // clean up
        Files.deleteIfExists(tempFile);
    }
}

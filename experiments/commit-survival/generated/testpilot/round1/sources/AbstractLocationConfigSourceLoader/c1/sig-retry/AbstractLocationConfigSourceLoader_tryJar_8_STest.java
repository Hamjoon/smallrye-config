package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceLoader_tryJar_8_STest {

    /**
     * Tests {@link AbstractLocationConfigSourceLoader#tryJar(URI, int)} for two situations:
     * <ul>
     *   <li>a valid JAR file containing a properties file matching the loader's extension – the method must return a
     *   non‑empty list with a {@link ConfigSource} that yields the expected property value and ordinal;</li>
     *   <li>a non‑JAR URI – the method must return an empty list.</li>
     * </ul>
     */
    @Test
    public void testTryJar() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a temporary JAR containing a single properties file
        // -----------------------------------------------------------------
        Path jarPath = Files.createTempFile("test-config", ".jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
            JarEntry entry = new JarEntry("my-config.properties");
            jos.putNextEntry(entry);
            String propsContent = "my.key=my.value";
            jos.write(propsContent.getBytes());
            jos.closeEntry();
        }

        // -----------------------------------------------------------------
        // 2. Create a concrete loader that knows how to handle ".properties"
        // -----------------------------------------------------------------
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected Set<String> getFileExtensions() {
                // The loader expects the extension *including* the dot.
                return Collections.singleton(".properties");
            }

            @Override
            protected ConfigSource loadConfigSource(URI uri, int ordinal) throws IOException {
                // Load the properties from the given URI and wrap them in a simple ConfigSource
                try (InputStream is = uri.toURL().openStream()) {
                    Properties props = new Properties();
                    props.load(is);
                    Map<String, String> map = new HashMap<>();
                    for (String name : props.stringPropertyNames()) {
                        map.put(name, props.getProperty(name));
                    }
                    return new SimpleConfigSource(map, ordinal);
                }
            }

            // The abstract class also defines a protected overload that receives a URL;
            // delegate to the URI‑based implementation.
            @Override
            protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) throws IOException {
                return loadConfigSource(url.toURI(), ordinal);
            }
        };

        // -----------------------------------------------------------------
        // 3. Invoke tryJar on the JAR URI and verify the result
        // -----------------------------------------------------------------
        List<ConfigSource> sources = loader.tryJar(jarPath.toUri(), 777);
        assertThat("A properties file inside the JAR should be discovered", sources, hasSize(1));
        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the one supplied to tryJar", 777, cs.getOrdinal());
        assertEquals("my.value", cs.getValue("my.key"));

        // -----------------------------------------------------------------
        // 4. Invoke tryJar on a non‑JAR URI (a plain temporary file) – expect empty list
        // -----------------------------------------------------------------
        Path plainFile = Files.createTempFile("plain", ".txt");
        Files.writeString(plainFile, "nothing to see here");
        List<ConfigSource> emptyList = loader.tryJar(plainFile.toUri(), 123);
        assertThat("Non‑JAR URIs must yield an empty list", emptyList, is(empty()));

        // -----------------------------------------------------------------
        // Cleanup temporary files
        // -----------------------------------------------------------------
        Files.deleteIfExists(jarPath);
        Files.deleteIfExists(plainFile);
    }

    /**
     * Minimal {@link ConfigSource} implementation used by the test loader.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final Map<String, String> properties;
        private final int ordinal;

        SimpleConfigSource(Map<String, String> properties, int ordinal) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return "SimpleConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }
}

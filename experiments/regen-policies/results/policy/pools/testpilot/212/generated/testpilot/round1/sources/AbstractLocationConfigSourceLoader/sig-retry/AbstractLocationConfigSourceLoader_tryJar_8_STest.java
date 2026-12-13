package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import

import java.io.ByteArrayInputStream;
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
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/**
 * Test for {@link AbstractLocationConfigSourceLoader#tryJar(URI, int)}.
 */
public class AbstractLocationConfigSourceLoader_tryJar_8_STest {

    /**
     * Concrete loader used only for the test. It looks for files with the
     * {@code .properties} extension and creates a simple {@link ConfigSource}
     * that exposes the properties read from the entry.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String getFileExtension() {
            return "properties";
        }

        @Override
        protected ConfigSource loadConfigSource(final InputStream inputStream, final int ordinal) throws IOException {
            // Load the properties from the stream
            Properties props = new Properties();
            props.load(inputStream);
            // Convert to a Map<String, String>
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
            // Return a minimal ConfigSource implementation
            return new ConfigSource() {
                @Override
                public String getName() {
                    return "test-properties-source";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public String getValue(final String propertyName) {
                    return map.get(propertyName);
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.unmodifiableMap(map);
                }

                @Override
                public Iterable<String> getPropertyNames() {
                    return map.keySet();
                }
            };
        }
    }

    @Test
    public void testTryJar() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary JAR file containing a single .properties entry
        // -----------------------------------------------------------------
        Path jarPath = Files.createTempFile("test-config", ".jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath))) {
            // The entry that should be recognised by the loader
            JarEntry entry = new JarEntry("my-config.properties");
            jos.putNextEntry(entry);
            jos.write("my.key=myValue".getBytes());
            jos.closeEntry();

            // An entry that must be ignored (different extension)
            JarEntry ignored = new JarEntry("ignore.txt");
            jos.putNextEntry(ignored);
            jos.write("nothing".getBytes());
            jos.closeEntry();
        }

        // -----------------------------------------------------------------
        // 2. Invoke the protected tryJar method via a concrete subclass
        // -----------------------------------------------------------------
        TestLoader loader = new TestLoader();
        URI jarUri = jarPath.toUri();
        int testOrdinal = 123;

        List<ConfigSource> sources = loader.tryJar(jarUri, testOrdinal);

        // -----------------------------------------------------------------
        // 3. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Resulting list must not be null", sources);
        assertThat("Exactly one ConfigSource should be loaded from the JAR", sources, Matchers.hasSize(1));

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the one supplied to tryJar", testOrdinal, cs.getOrdinal());
        assertEquals("myValue", cs.getValue("my.key"));
        assertEquals("test-properties-source", cs.getName());

        // -----------------------------------------------------------------
        // 4. Clean up temporary file
        // -----------------------------------------------------------------
        Files.deleteIfExists(jarPath);
    }
}

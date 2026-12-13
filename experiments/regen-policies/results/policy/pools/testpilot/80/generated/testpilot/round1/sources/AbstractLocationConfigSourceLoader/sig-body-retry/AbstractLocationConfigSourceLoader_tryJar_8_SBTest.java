package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code tryJar(URI,int)} method of {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_tryJar_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that can load {@code *.properties} files from a JAR.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /** Expose the protected {@code tryJar} for the test. */
        List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource createConfigSource(Path path, int ordinal) {
            Properties props = new Properties();
            try (InputStream is = Files.newInputStream(path)) {
                props.load(is);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            Map<String, String> map = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
            final String name = path.toString();
            return new ConfigSource() {
                @Override
                public String getName() {
                    return name;
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Map<String, String> getProperties() {
                    return map;
                }
            };
        }
    }

    @Test
    public void testTryJar() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary JAR containing a single properties file.
        // -----------------------------------------------------------------
        Path jarFile = Files.createTempFile("test-config", ".jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarFile))) {
            JarEntry entry = new JarEntry("test.properties");
            jos.putNextEntry(entry);
            jos.write("my.key=myValue".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        // Build a proper jar: URI of the form jar:file:/...!/
        URI jarUri = URI.create("jar:" + jarFile.toUri().toString() + "!/");

        // -----------------------------------------------------------------
        // 2. Load the JAR via the protected tryJar method.
        // -----------------------------------------------------------------
        TestLoader loader = new TestLoader();
        List<ConfigSource> sources = loader.invokeTryJar(jarUri, 123);

        // -----------------------------------------------------------------
        // 3. Verify that exactly one ConfigSource was produced and that it
        //    contains the expected property.
        // -----------------------------------------------------------------
        assertNotNull("Result list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be loaded", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertTrue("ConfigSource name should contain the properties file name",
                cs.getName().endsWith("test.properties"));
        assertEquals("Ordinal must be the one supplied to tryJar", 123, cs.getOrdinal());

        Map<String, String> props = cs.getProperties();
        assertNotNull("Properties map must not be null", props);
        assertEquals("Property value must match the one written in the JAR",
                "myValue", props.get("my.key"));

        // -----------------------------------------------------------------
        // 4. Clean up the temporary JAR file.
        // -----------------------------------------------------------------
        Files.deleteIfExists(jarFile);
    }
}

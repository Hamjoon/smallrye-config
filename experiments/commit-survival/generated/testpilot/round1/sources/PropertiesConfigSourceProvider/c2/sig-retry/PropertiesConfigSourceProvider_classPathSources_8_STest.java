package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_classPathSources_8_STest {

    @Test
    public void testClassPathSources() throws IOException {
        // -------------------------------------------------
        // 1. Create a temporary directory that will act as a
        //    class‑path root and write a simple properties file
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("props-test-");
        Path propFile = tempDir.resolve("myconfig.properties");
        Properties props = new Properties();
        props.setProperty("greeting", "hello");
        try (OutputStream out = Files.newOutputStream(propFile)) {
            props.store(out, "test properties");
        }

        // -------------------------------------------------
        // 2. Build a URLClassLoader that points to the temp directory
        // -------------------------------------------------
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader loader = new URLClassLoader(urls, null)) {
            // -------------------------------------------------
            // 3. Invoke the method under test
            // -------------------------------------------------
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("myconfig.properties", loader);

            // -------------------------------------------------
            // 4. Verify that a ConfigSource was created and contains the property
            // -------------------------------------------------
            assertNotNull("Resulting list must not be null", sources);
            assertEquals("Exactly one ConfigSource should be returned", 1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("hello", cs.getValue("greeting"));
            assertTrue("ConfigSource name should contain the location",
                    cs.getName().contains("myconfig.properties"));
        } finally {
            // -------------------------------------------------
            // 5. Clean up temporary files
            // -------------------------------------------------
            Files.deleteIfExists(propFile);
            Files.deleteIfExists(tempDir);
        }

        // -------------------------------------------------
        // 6. Verify that a non‑existent location yields an empty list
        // -------------------------------------------------
        try (URLClassLoader emptyLoader = new URLClassLoader(new URL[0], null)) {
            List<ConfigSource> empty = PropertiesConfigSourceProvider.classPathSources("does-not-exist.properties", emptyLoader);
            assertNotNull("Result should never be null", empty);
            assertTrue("Result should be empty for a missing resource", empty.isEmpty());
        }
    }
}

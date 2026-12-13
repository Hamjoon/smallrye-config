package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;

public class PropertiesConfigSourceProvider_classPathSources_8_STest {

    @Test
    public void testClassPathSources() throws IOException {
        // -------------------------------------------------
        // 1. Prepare a temporary directory with a properties file
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("config-test");
        try {
            Path propFile = tempDir.resolve("myconfig.properties");
            Properties props = new Properties();
            props.setProperty("foo", "bar");
            props.setProperty("hello", "world");
            try (OutputStream out = Files.newOutputStream(propFile)) {
                props.store(out, "test properties");
            }

            // -------------------------------------------------
            // 2. Create a ClassLoader that can load the file from the temp directory
            // -------------------------------------------------
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader cl = new URLClassLoader(urls, null)) {

                // -------------------------------------------------
                // 3. Invoke the method under test
                // -------------------------------------------------
                List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources("myconfig.properties", cl);

                // -------------------------------------------------
                // 4. Verify that a ConfigSource was created and contains the expected data
                // -------------------------------------------------
                assertNotNull("Resulting list must not be null", sources);
                assertThat("Exactly one ConfigSource should be returned", sources, hasSize(1));

                ConfigSource cs = sources.get(0);
                assertThat("ConfigSource name should contain the location", cs.getName(), containsString("myconfig.properties"));
                assertEquals("Property 'foo' should be resolved", "bar", cs.getValue("foo"));
                assertEquals("Property 'hello' should be resolved", "world", cs.getValue("hello"));

                // -------------------------------------------------
                // 5. Verify that a non‑existent location yields an empty list
                // -------------------------------------------------
                List<ConfigSource> empty = PropertiesConfigSourceProvider.classPathSources("does-not-exist.properties", cl);
                assertNotNull("Resulting list for missing resource must not be null", empty);
                assertThat("No ConfigSource should be returned for a missing resource", empty, hasSize(0));
            }
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}

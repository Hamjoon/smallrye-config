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
import java.util.Optional;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_propertiesSources_7_STest {

    @Test
    public void testPropertiesSources() throws IOException {
        // -------------------------------------------------
        // 1. Create a temporary properties file on disk
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("props-test-");
        Path propFile = tempDir.resolve("mytest.properties");
        try (OutputStream out = Files.newOutputStream(propFile)) {
            Properties p = new Properties();
            p.setProperty("foo", "bar");
            p.setProperty("baz", "qux");
            p.store(out, "test properties");
        }

        // -------------------------------------------------
        // 2. Build a ClassLoader that can see the temporary file
        // -------------------------------------------------
        URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

        // -------------------------------------------------
        // 3. Invoke the method under test with a valid location
        // -------------------------------------------------
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources("mytest.properties", cl);
        assertNotNull("Resulting list must not be null", sources);
        // The provider may return more than one ConfigSource (e.g., one per URL found);
        // we only need to ensure that at least one of them contains the expected data.
        assertTrue("At least one ConfigSource should be created for the existing file", sources.size() >= 1);

        // Find a ConfigSource that actually contains the properties we wrote.
        Optional<ConfigSource> maybeCs = sources.stream()
                .filter(cs -> "bar".equals(cs.getValue("foo")) && "qux".equals(cs.getValue("baz")))
                .findFirst();

        assertTrue("A ConfigSource with the expected properties must be present", maybeCs.isPresent());
        ConfigSource cs = maybeCs.get();

        // Verify the values again (redundant but explicit)
        assertEquals("bar", cs.getValue("foo"));
        assertEquals("qux", cs.getValue("baz"));

        // The name should contain the location we asked for
        assertTrue("ConfigSource name should contain the location string",
                cs.getName().contains("mytest.properties"));

        // -------------------------------------------------
        // 4. Invoke the method with a non‑existent location
        // -------------------------------------------------
        List<ConfigSource> missing = PropertiesConfigSourceProvider.propertiesSources("does-not-exist.properties", cl);
        assertNotNull("Resulting list must not be null even when location is missing", missing);
        assertTrue("No ConfigSource should be returned for a missing resource", missing.isEmpty());

        // -------------------------------------------------
        // 5. Clean up temporary files
        // -------------------------------------------------
        cl.close();
        Files.deleteIfExists(propFile);
        Files.deleteIfExists(tempDir);
    }
}

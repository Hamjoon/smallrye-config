package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_classPathSources_8_SBTest {

    @Test
    public void testClassPathSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a custom class‑path.
        // -----------------------------------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "props-config-test-" + System.nanoTime());
        assertTrue("Unable to create temp directory", tempDir.mkdirs());

        // -----------------------------------------------------------------
        // 2. Write a simple properties file into that directory.
        // -----------------------------------------------------------------
        String fileName = "mytest.properties";
        File propFile = new File(tempDir, fileName);
        try (FileWriter writer = new FileWriter(propFile)) {
            writer.write("my.key=expectedValue\n");
            writer.write("another.key=anotherValue\n");
        }

        // -----------------------------------------------------------------
        // 3. Build a URLClassLoader that points to the temporary directory.
        // -----------------------------------------------------------------
        URL[] urls = new URL[]{tempDir.toURI().toURL()};
        try (URLClassLoader customCl = new URLClassLoader(urls, null)) {

            // -----------------------------------------------------------------
            // 4. Invoke the method under test.
            // -----------------------------------------------------------------
            List<ConfigSource> sources = PropertiesConfigSourceProvider
                    .classPathSources(fileName, customCl);

            // -----------------------------------------------------------------
            // 5. Verify that a ConfigSource was produced and that it contains the
            //    expected properties.
            // -----------------------------------------------------------------
            assertNotNull("Returned list must not be null", sources);
            assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

            // The provider creates a single ConfigSource for the given file.
            ConfigSource cs = sources.get(0);
            assertNotNull("ConfigSource must not be null", cs);
            assertTrue("ConfigSource name should contain the file name",
                    cs.getName().contains(fileName));

            // Verify property values.
            assertEquals("expectedValue", cs.getValue("my.key"));
            assertEquals("anotherValue", cs.getValue("another.key"));
        } finally {
            // -----------------------------------------------------------------
            // 6. Clean up the temporary files.
            // -----------------------------------------------------------------
            propFile.delete();
            tempDir.delete();
        }
    }
}

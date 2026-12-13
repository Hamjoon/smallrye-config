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

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_classPathSources_8_SBTest {

    @Test
    public void testClassPathSources() throws IOException {
        // 1. Create a temporary properties file on the file‑system
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        // 2. Write a known key/value pair into the file
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myvalue\n");
        }

        // 3. Build a ClassLoader that can load the temporary file from its parent directory
        URL parentUrl = tempFile.getParentFile().toURI().toURL();
        try (URLClassLoader urlClassLoader = new URLClassLoader(new URL[]{parentUrl}, null)) {
            // 4. Invoke the method under test
            List<ConfigSource> sources = PropertiesConfigSourceProvider.classPathSources(tempFile.getName(), urlClassLoader);

            // 5. Verify that at least one ConfigSource was discovered
            assertNotNull("Returned list must not be null", sources);
            assertFalse("At least one ConfigSource should be found", sources.isEmpty());

            // 6. Find a ConfigSource that contains our key
            ConfigSource matching = null;
            for (ConfigSource cs : sources) {
                if (cs.getValue("my.key") != null) {
                    matching = cs;
                    break;
                }
            }

            assertNotNull("A ConfigSource containing the test property should be present", matching);
            assertEquals("The value of the property must match the one written to the file",
                    "myvalue", matching.getValue("my.key"));
        }
    }
}

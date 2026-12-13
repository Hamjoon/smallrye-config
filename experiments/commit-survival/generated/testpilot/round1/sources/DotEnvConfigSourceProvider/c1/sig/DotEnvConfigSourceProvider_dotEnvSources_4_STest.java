package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;

public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("FOO=bar\nBAZ=qux").getBytes());

            // Build a ClassLoader that only knows about the temporary directory
            try (URLClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null)) {
                // Invoke the method under test
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

                // Basic sanity checks
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // Find the ConfigSource that loaded our .env file
                ConfigSource envSource = null;
                for (ConfigSource cs : sources) {
                    if (cs.getProperties().containsKey("FOO")) {
                        envSource = cs;
                        break;
                    }
                }
                assertNotNull("Could not locate a ConfigSource containing the 'FOO' property", envSource);

                // Verify that the properties are read correctly
                assertEquals("bar", envSource.getValue("FOO"));
                assertEquals("qux", envSource.getValue("BAZ"));
            }
        } finally {
            // Clean up the temporary files
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}

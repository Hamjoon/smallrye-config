package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Tests for {@link DotEnvConfigSourceProvider#dotEnvSources(String, ClassLoader)}.
 */
public class DotEnvConfigSourceProvider_dotEnvSources_5_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve("my.env");
            Files.write(envFile, Arrays.asList(
                    "FOO=bar",
                    "BAZ=qux"
            ));

            // Build a ClassLoader that can load resources from the temporary directory
            URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

            // Invoke the method under test
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("my.env", loader);

            // Verify that a single ConfigSource is returned and that it contains the expected properties
            assertNotNull("Returned list must not be null", sources);
            assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

            ConfigSource cs = sources.get(0);
            assertEquals("bar", cs.getValue("FOO"));
            assertEquals("qux", cs.getValue("BAZ"));
            assertThat("ConfigSource name should contain the file name", cs.getName(),
                    Matchers.containsString("my.env"));
        } finally {
            // Clean up the temporary files
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }
}

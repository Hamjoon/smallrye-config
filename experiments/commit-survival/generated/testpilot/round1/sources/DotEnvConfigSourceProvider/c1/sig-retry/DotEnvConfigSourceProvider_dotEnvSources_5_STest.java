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
import java.util.Optional;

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

            // Verify that the list is not null and contains at least one ConfigSource
            assertNotNull("Returned list must not be null", sources);
            assertFalse("At least one ConfigSource should be created", sources.isEmpty());

            // Find the ConfigSource that corresponds to the file we created
            Optional<ConfigSource> maybeCs = sources.stream()
                    .filter(cs -> cs.getName() != null && cs.getName().contains("my.env"))
                    .findFirst();

            ConfigSource cs = maybeCs.orElseThrow(() ->
                    new AssertionError("No ConfigSource with name containing 'my.env' was found"));

            // Verify the properties from the .env file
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

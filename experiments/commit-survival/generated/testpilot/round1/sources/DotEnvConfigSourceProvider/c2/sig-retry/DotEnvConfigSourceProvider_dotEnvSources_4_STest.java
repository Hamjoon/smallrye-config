package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws IOException {
        // Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, Arrays.asList(
                    "FOO=bar",
                    "BAZ=qux"
            ));

            // Build a ClassLoader that knows about the temporary directory.
            // Use the current context ClassLoader as parent so that the
            // provider can still load any auxiliary resources it may need.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()},
                    Thread.currentThread().getContextClassLoader())) {

                // Some implementations of DotEnvConfigSourceProvider look at the
                // thread‑context ClassLoader.  To be safe we set it explicitly.
                ClassLoader previous = Thread.currentThread().getContextClassLoader();
                Thread.currentThread().setContextClassLoader(cl);
                try {
                    // Invoke the method under test
                    List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

                    // Basic sanity checks
                    assertNotNull("Returned list must not be null", sources);
                    assertThat("Exactly one ConfigSource should be created", sources, hasSize(1));

                    ConfigSource cs = sources.get(0);
                    // Verify that the properties from the .env file are present
                    assertEquals("bar", cs.getValue("FOO"));
                    assertEquals("qux", cs.getValue("BAZ"));
                    // The name of the source should contain the file name for easier debugging
                    assertThat(cs.getName(), containsString(".env"));
                } finally {
                    // Restore the original context ClassLoader
                    Thread.currentThread().setContextClassLoader(previous);
                }
            }
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}

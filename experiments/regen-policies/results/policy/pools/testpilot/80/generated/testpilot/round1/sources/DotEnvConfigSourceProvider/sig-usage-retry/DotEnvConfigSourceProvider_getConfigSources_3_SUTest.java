package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envFile))) {
                writer.println("FOO=bar");
                writer.println("BAZ=qux");
            }

            // 3. Build a ClassLoader that loads resources from the temporary directory.
            //    Use the current class‑loader as parent so that the provider can still
            //    resolve any internal resources it may need.
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader classLoader = new URLClassLoader(urls,
                    this.getClass().getClassLoader())) {

                // 4. Invoke the method under test
                DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
                List<ConfigSource> sources = provider.getConfigSources(classLoader);

                // 5. Verify that at least one ConfigSource was returned
                assertNotNull("ConfigSource list must not be null", sources);
                assertFalse("ConfigSource list must not be empty", sources.isEmpty());

                // 6. Find a ConfigSource that contains the key we wrote
                ConfigSource envSource = null;
                for (ConfigSource cs : sources) {
                    if (cs.getValue("FOO") != null) {
                        envSource = cs;
                        break;
                    }
                }
                assertNotNull("A ConfigSource containing the key 'FOO' should be present", envSource);

                // 7. Assert that the values are correctly read from the .env file
                assertEquals("bar", envSource.getValue("FOO"));
                assertEquals("qux", envSource.getValue("BAZ"));
            }
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}

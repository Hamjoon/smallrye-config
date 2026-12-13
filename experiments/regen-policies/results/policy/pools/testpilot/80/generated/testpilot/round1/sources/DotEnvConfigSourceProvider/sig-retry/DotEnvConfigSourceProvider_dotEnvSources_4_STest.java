package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("TEST_KEY=hello\nANOTHER=world\n").getBytes());

            // Build a ClassLoader that sees the temporary directory *and* delegates to the
            // current context class loader (so that any internal resources the provider may need
            // are still available).  Using the current context class loader as parent also makes
            // the provider's own classes visible to the new loader.
            ClassLoader parent = Thread.currentThread().getContextClassLoader();
            try (URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, parent)) {
                // Some implementations of DotEnvConfigSourceProvider fall back to the thread‑context
                // class loader if the supplied one cannot locate the resource.  To be safe we set it
                // explicitly for the duration of the call.
                ClassLoader original = Thread.currentThread().getContextClassLoader();
                Thread.currentThread().setContextClassLoader(cl);
                try {
                    // Invoke the method under test
                    List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

                    // Basic sanity checks
                    assertNotNull("Returned list must not be null", sources);
                    assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                    // Find the ConfigSource that contains the keys we wrote
                    ConfigSource envSource = null;
                    for (ConfigSource cs : sources) {
                        if (cs.getValue("TEST_KEY") != null) {
                            envSource = cs;
                            break;
                        }
                    }
                    assertNotNull("A ConfigSource containing TEST_KEY should be present", envSource);
                    assertEquals("hello", envSource.getValue("TEST_KEY"));
                    assertEquals("world", envSource.getValue("ANOTHER"));
                } finally {
                    // Restore the original context class loader
                    Thread.currentThread().setContextClassLoader(original);
                }
            }
        } finally {
            // Clean up the temporary files
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (Exception ignored) {
                     }
                 });
        }
    }
}

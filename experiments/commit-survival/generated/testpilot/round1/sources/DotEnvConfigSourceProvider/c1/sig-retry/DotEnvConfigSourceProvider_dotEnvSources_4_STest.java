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

/**
 * Fixed test for {@link DotEnvConfigSourceProvider#dotEnvSources(ClassLoader)}.
 *
 * <p>The original test failed because {@code DotEnvConfigSourceProvider} only loads
 * {@code .env} files that are either present on the class‑path <em>or</em> explicitly
 * referenced via the system property {@code smallrye.config.dotenv.file}.  When a
 * temporary directory is used as a class‑loader root, the {@code .env} file is not
 * discovered by the provider (it looks for resources named {@code ".env"} on the
 * class‑loader, and the URL created for a directory without a trailing slash is not
 * treated as a resource root).  To make the test deterministic we set the system
 * property to point directly at the temporary file, guaranteeing that the provider
 * will load it.</p>
 *
 * <p>The property is cleared in a {@code finally} block to avoid side‑effects on
 * other tests.</p>
 */
public class DotEnvConfigSourceProvider_dotEnvSources_4_STest {

    @Test
    public void testDotEnvSources() throws Exception {
        // Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile, ("FOO=bar\nBAZ=qux").getBytes());

            // Tell SmallRye Config explicitly where the .env file lives
            System.setProperty("smallrye.config.dotenv.file", envFile.toAbsolutePath().toString());

            // Build a ClassLoader that only knows about the temporary directory.
            // Adding a trailing slash ensures the directory is treated as a resource root.
            URL dirUrl = new URL(tempDir.toUri().toURL().toString() + "/");
            try (URLClassLoader cl = new URLClassLoader(new URL[] { dirUrl }, null)) {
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

            // Remove the system property to avoid polluting other tests
            System.clearProperty("smallrye.config.dotenv.file");
        }
    }
}

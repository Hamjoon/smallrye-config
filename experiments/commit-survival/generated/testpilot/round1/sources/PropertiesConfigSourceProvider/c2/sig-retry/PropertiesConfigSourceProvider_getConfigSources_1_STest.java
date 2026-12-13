package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertiesConfigSourceProvider_getConfigSources_1_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("config-test");
        try {
            // 2. Inside it create META-INF/microprofile-config.properties with a known property
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF"));
            Path propFile = metaInf.resolve("microprofile-config.properties");
            Files.write(propFile, Collections.singletonList("test.key=hello"));

            // 3. Build a ClassLoader that can load resources from the temporary directory
            URLClassLoader testClassLoader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

            // 4. Invoke the provider – use the constructor that matches the current API
            //    (location, classloader, optional). The location is the default one used by
            //    SmallRye Config, the classloader is the one we just created, and we mark the
            //    source as non‑optional (false) so that a missing file would be an error.
            PropertiesConfigSourceProvider provider =
                    new PropertiesConfigSourceProvider("META-INF/microprofile-config.properties",
                                                      testClassLoader,
                                                      false);

            // 5. Retrieve the config sources using the same classloader
            List<ConfigSource> sources = provider.getConfigSources(testClassLoader);

            // 6. Verify that exactly one ConfigSource is returned and it contains the property
            assertThat(sources, hasSize(1));
            ConfigSource cs = sources.get(0);
            assertEquals("hello", cs.getValue("test.key"));
        } finally {
            // Clean up the temporary files
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}

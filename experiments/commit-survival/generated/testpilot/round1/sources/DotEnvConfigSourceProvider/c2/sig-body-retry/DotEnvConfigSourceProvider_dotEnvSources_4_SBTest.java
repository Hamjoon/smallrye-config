package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_4_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // 1. Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            String content = "TEST_KEY=hello\nANOTHER_KEY=world";
            Files.write(envFile, content.getBytes());

            // 3. Build a URLClassLoader that points to the temporary directory.
            //    Use the current context class loader as parent so that the
            //    provider can still resolve any internal resources it may need.
            ClassLoader parent = Thread.currentThread().getContextClassLoader();
            try (URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, parent)) {
                // 4. Invoke the method under test
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(loader);

                // 5. Basic sanity checks
                assertNotNull("Returned list must not be null", sources);
                assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

                // 6. Find the ConfigSource that contains our test property
                ConfigSource envSource = null;
                for (ConfigSource cs : sources) {
                    if (cs.getProperties().containsKey("TEST_KEY")) {
                        envSource = cs;
                        break;
                    }
                }
                assertNotNull("A ConfigSource containing TEST_KEY should be present", envSource);
                assertEquals("hello", envSource.getValue("TEST_KEY"));
                assertEquals("world", envSource.getValue("ANOTHER_KEY"));
            }
        } finally {
            // 7. Clean up the temporary files
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }
}

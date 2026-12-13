package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tests for {@link DotEnvConfigSourceProvider#dotEnvSources(ClassLoader)}.
 */
public class DotEnvConfigSourceProvider_dotEnvSources_4_SBTest {

    @Test
    public void testDotEnvSources() throws Exception {
        // -------------------------------------------------
        // 1. Create a temporary directory containing a .env file
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("dotenv-test");
        Path envFile = tempDir.resolve(".env");
        Files.write(envFile, ("TEST_KEY=hello\nANOTHER=world\n").getBytes());

        // -------------------------------------------------
        // 2. Load that directory with a URLClassLoader and invoke the method
        // -------------------------------------------------
        try (URLClassLoader loaderWithEnv = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null)) {
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(loaderWithEnv);

            // The provider should have produced at least one ConfigSource
            assertThat(sources, Matchers.not(Matchers.empty()));

            // Find the ConfigSource that originates from the .env file
            ConfigSource envSource = sources.stream()
                    .filter(cs -> cs.getName().contains(".env"))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("No .env ConfigSource found"));

            // Verify that the properties from the .env file are present
            assertEquals("hello", envSource.getValue("TEST_KEY"));
            assertEquals("world", envSource.getValue("ANOTHER"));
        }

        // -------------------------------------------------
        // 3. Use a classloader that does NOT contain a .env file
        // -------------------------------------------------
        try (URLClassLoader loaderWithoutEnv = new URLClassLoader(new URL[]{}, null)) {
            List<ConfigSource> emptySources = DotEnvConfigSourceProvider.dotEnvSources(loaderWithoutEnv);
            assertThat(emptySources, Matchers.empty());
        }

        // -------------------------------------------------
        // 4. Clean up temporary files
        // -------------------------------------------------
        Files.deleteIfExists(envFile);
        Files.deleteIfExists(tempDir);
    }
}

package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ---------- Scenario 1: .env file is present ----------
        // Create a temporary directory and write a .env file into it
        Path tempDirWithEnv = Files.createTempDirectory("dotenv-test-");
        tempDirWithEnv.toFile().deleteOnExit();

        String envContent = "FOO=bar\nBAZ=qux\n# a comment line\nEMPTY=\n";
        Path envFile = tempDirWithEnv.resolve(".env");
        Files.write(envFile, envContent.getBytes(StandardCharsets.UTF_8));
        envFile.toFile().deleteOnExit();

        // Build a ClassLoader that points to the temporary directory.
        // Use the current classloader as parent so that the provider can still load its own classes.
        try (URLClassLoader loaderWithEnv = new URLClassLoader(
                new URL[]{tempDirWithEnv.toUri().toURL()},
                this.getClass().getClassLoader())) {

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sourcesWithEnv = provider.getConfigSources(loaderWithEnv);

            // Verify that a ConfigSource list is returned
            assertNotNull("ConfigSource list must not be null", sourcesWithEnv);
            assertFalse("ConfigSource list must contain at least one element when .env exists", sourcesWithEnv.isEmpty());

            // Find the ConfigSource that originates from the .env file (its name usually contains ".env")
            Optional<ConfigSource> maybeEnvSource = sourcesWithEnv.stream()
                    .filter(cs -> cs.getName() != null && cs.getName().contains(".env"))
                    .findFirst();

            ConfigSource envSource = maybeEnvSource.orElse(null);
            assertNotNull("A ConfigSource representing the .env file should be present", envSource);

            // Verify the values parsed from the .env file
            assertEquals("bar", envSource.getValue("FOO"));
            assertEquals("qux", envSource.getValue("BAZ"));
            // Empty value should be returned as an empty string (not null)
            assertEquals("", envSource.getValue("EMPTY"));
            // Unknown key should be null
            assertNull(envSource.getValue("UNKNOWN"));
        }

        // ---------- Scenario 2: No .env file ----------
        // Create another temporary directory without a .env file
        Path tempDirWithoutEnv = Files.createTempDirectory("dotenv-test-noenv-");
        tempDirWithoutEnv.toFile().deleteOnExit();

        try (URLClassLoader loaderWithoutEnv = new URLClassLoader(
                new URL[]{tempDirWithoutEnv.toUri().toURL()},
                this.getClass().getClassLoader())) {

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sourcesWithoutEnv = provider.getConfigSources(loaderWithoutEnv);

            // When there is no .env file the provider should return an empty list
            assertNotNull("ConfigSource list must not be null even when no .env is present", sourcesWithoutEnv);
            assertTrue("ConfigSource list must be empty when .env does not exist", sourcesWithoutEnv.isEmpty());
        }
    }
}

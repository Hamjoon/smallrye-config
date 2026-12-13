package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        // Remember the original context class loader so we can restore it later
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        try {
            // Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            Files.write(envFile,
                    ("FOO=bar\n" +
                     "BAZ=qux\n").getBytes(StandardCharsets.UTF_8));

            // Build a ClassLoader that loads resources from the temporary directory
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()},
                    null); // parent null to avoid picking up other .env files

            // Make the new class‑loader the thread context class‑loader – the provider
            // falls back to the context class‑loader when the supplied one is null.
            Thread.currentThread().setContextClassLoader(classLoader);

            // Instantiate the provider and ask for config sources using the (null) argument
            // – the provider will use the context class‑loader we just set.
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(null);

            // Basic sanity checks
            assertNotNull("ConfigSource list must not be null", sources);
            assertThat("At least one ConfigSource should be returned", sources,
                    hasSize(greaterThanOrEqualTo(1)));

            // The provider creates a single ConfigSource for the .env file
            ConfigSource envSource = sources.get(0);
            assertEquals("Ordinal should be 295 as defined by the provider", 295, envSource.getOrdinal());

            // Verify that the values from the .env file are visible
            assertEquals("bar", envSource.getValue("FOO"));
            assertEquals("qux", envSource.getValue("BAZ"));
        } finally {
            // Restore the original context class loader
            Thread.currentThread().setContextClassLoader(originalContextCl);
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}

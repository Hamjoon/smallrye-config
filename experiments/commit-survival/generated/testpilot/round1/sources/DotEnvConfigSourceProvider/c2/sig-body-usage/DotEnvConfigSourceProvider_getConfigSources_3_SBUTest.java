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

public class DotEnvConfigSourceProvider_getConfigSources_3_SBUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a class‑path root.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("dotenv-test");
        tempDir.toFile().deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Write a simple .env file (named test.env) into that directory.
        // -----------------------------------------------------------------
        Path envFile = tempDir.resolve("test.env");
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envFile))) {
            writer.println("FOO=bar");
            writer.println("BAZ=qux");
        }
        envFile.toFile().deleteOnExit();

        // -----------------------------------------------------------------
        // 3. Build a ClassLoader that loads resources from the temporary dir.
        // -----------------------------------------------------------------
        URL[] urls = new URL[]{tempDir.toUri().toURL()};
        try (URLClassLoader classLoader = new URLClassLoader(urls, null)) {

            // -----------------------------------------------------------------
            // 4. Create the provider, pointing it to the file we just created.
            // -----------------------------------------------------------------
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("test.env");

            // -----------------------------------------------------------------
            // 5. Invoke the method under test.
            // -----------------------------------------------------------------
            List<ConfigSource> sources = provider.getConfigSources(classLoader);

            // -----------------------------------------------------------------
            // 6. Verify that a ConfigSource was produced and that it contains the
            //    expected properties.
            // -----------------------------------------------------------------
            assertNotNull("ConfigSource list must not be null", sources);
            assertFalse("ConfigSource list must contain at least one element", sources.isEmpty());

            // The provider creates a single PropertiesConfigSource for the file.
            ConfigSource envSource = sources.get(0);
            assertEquals("Ordinal must match the one used by the provider (295)", 295, envSource.getOrdinal());
            assertEquals("bar", envSource.getValue("FOO"));
            assertEquals("qux", envSource.getValue("BAZ"));
        } finally {
            // Cleanup the temporary files (best‑effort – the JVM will also delete them on exit)
            Files.deleteIfExists(envFile);
            Files.deleteIfExists(tempDir);
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // -------------------------------------------------
        // 1) Positive case – a .env file is present on the classpath
        // -------------------------------------------------
        Path tempDir = Files.createTempDirectory("dotenv-test-");
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // create a .env file with a single property
            Path envFile = tempDir.resolve(".env");
            try (OutputStream out = Files.newOutputStream(envFile)) {
                out.write("TEST_KEY=the‑value\n".getBytes());
            }

            // a classloader that can see the temporary directory
            URLClassLoader loaderWithEnv = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);
            Thread.currentThread().setContextClassLoader(loaderWithEnv);

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            // the provider internally uses the context class loader, so we pass null here
            List<ConfigSource> sources = provider.getConfigSources(null);

            // we expect at least one source (the .env file)
            assertFalse("Expected at least one ConfigSource when .env is present", sources.isEmpty());

            // the first source should contain the property we wrote
            ConfigSource envSource = sources.get(0);
            assertEquals("the‑value", envSource.getValue("TEST_KEY"));
            assertTrue("ConfigSource name should contain '.env'", envSource.getName().contains(".env"));
        } finally {
            // restore original context class loader
            Thread.currentThread().setContextClassLoader(original);
            // clean up the temporary directory
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }

        // -------------------------------------------------
        // 2) Negative case – no .env file on the classpath
        // -------------------------------------------------
        // an empty classloader (no resources)
        URLClassLoader emptyLoader = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(emptyLoader);
        try {
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> emptySources = provider.getConfigSources(null);

            // should be empty when no .env can be found
            assertTrue("Expected no ConfigSource when .env is absent", emptySources.isEmpty());
        } finally {
            // restore original context class loader for good measure
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}

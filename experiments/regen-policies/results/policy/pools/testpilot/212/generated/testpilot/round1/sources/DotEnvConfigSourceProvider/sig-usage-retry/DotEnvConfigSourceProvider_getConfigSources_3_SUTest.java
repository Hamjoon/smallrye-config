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

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. When no .env resource is present the provider must return an empty list
        // -----------------------------------------------------------------
        Path emptyDir = Files.createTempDirectory("dotenv-test-empty");
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader emptyLoader = new URLClassLoader(new URL[]{emptyDir.toUri().toURL()}, null)) {
            Thread.currentThread().setContextClassLoader(emptyLoader);
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            // The provider ignores the argument and uses the thread‑context classloader,
            // therefore we pass null here.
            List<ConfigSource> emptyResult = provider.getConfigSources(null);
            assertThat("Result should be empty when no .env file is found", emptyResult, is(empty()));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
            deleteRecursively(emptyDir);
        }

        // -----------------------------------------------------------------
        // 2. When a .env file is present the provider must return a ConfigSource
        //    containing the properties defined in the file.
        // -----------------------------------------------------------------
        Path dirWithEnv = Files.createTempDirectory("dotenv-test-with-file");
        Path envFile = dirWithEnv.resolve(".env");
        // write a simple .env file
        String content = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";
        try (OutputStream out = Files.newOutputStream(envFile)) {
            out.write(content.getBytes());
        }

        try (URLClassLoader loader = new URLClassLoader(new URL[]{dirWithEnv.toUri().toURL()}, null)) {
            Thread.currentThread().setContextClassLoader(loader);
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            // Again we pass null because the provider looks at the thread‑context classloader.
            List<ConfigSource> sources = provider.getConfigSources(null);

            // The provider should return exactly one ConfigSource for the .env file
            assertThat("Should return a single ConfigSource", sources, hasSize(1));

            ConfigSource envSource = sources.get(0);
            // Verify that the properties are correctly read
            assertThat(envSource.getValue("FOO"), is("bar"));
            assertThat(envSource.getValue("BAZ"), is("qux"));
            // Empty value should be present (as an empty string)
            assertThat(envSource.getValue("EMPTY"), is(""));
            // Comment lines must be ignored
            assertThat(envSource.getValue("# comment line"), is(nullValue()));
            // A non‑existent key must return null
            assertThat(envSource.getValue("MISSING"), is(nullValue()));
        } finally {
            Thread.currentThread().setContextClassLoader(original);
            deleteRecursively(dirWithEnv);
        }
    }

    // -----------------------------------------------------------------
    // Helper to delete a temporary directory recursively
    // -----------------------------------------------------------------
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}

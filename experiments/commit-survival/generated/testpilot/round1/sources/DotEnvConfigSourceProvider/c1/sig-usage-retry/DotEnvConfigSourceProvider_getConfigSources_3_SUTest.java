package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SUTest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1️⃣ Create a temporary directory that will act as the class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2️⃣ Write a simple .env file into META‑INF (the location DotEnvConfigSourceProvider scans by default)
            Path metaInf = tempDir.resolve("META-INF");
            Files.createDirectories(metaInf);
            Path envFile = metaInf.resolve(".env");
            Files.writeString(envFile, "FOO=bar\nBAZ=qux");

            // 3️⃣ Build a URLClassLoader that points to the temporary directory
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader cl = new URLClassLoader(urls, null)) {

                // 4️⃣ Instantiate the provider and ask it for config sources
                DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
                List<ConfigSource> sources = provider.getConfigSources(cl);

                // 5️⃣ Verify that at least one source was discovered
                assertNotNull("ConfigSource list must not be null", sources);
                assertFalse("ConfigSource list must contain at least one element", sources.isEmpty());

                // 6️⃣ Find the source that actually contains the properties we wrote
                Optional<ConfigSource> maybeEnvSource = sources.stream()
                        .filter(cs -> cs.getValue("FOO") != null)
                        .findFirst();

                assertTrue("A ConfigSource containing the .env properties must be present", maybeEnvSource.isPresent());

                ConfigSource envSource = maybeEnvSource.get();
                assertEquals("FOO property must be read from .env", "bar", envSource.getValue("FOO"));
                assertEquals("BAZ property must be read from .env", "qux", envSource.getValue("BAZ"));
            }
        } finally {
            // 7️⃣ Clean up the temporary files
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}

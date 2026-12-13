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
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // 1. Create a temporary directory that will act as a class‑path root
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory
            Path envFile = tempDir.resolve(".env");
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(envFile))) {
                writer.println("FOO=bar");
                writer.println("BAZ=qux");
            }

            // 3. Build a ClassLoader that loads resources from the temporary directory
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            try (URLClassLoader cl = new URLClassLoader(urls, null)) {
                // 4. The provider uses the thread‑context ClassLoader internally,
                //    therefore we must install our temporary ClassLoader as the context one.
                Thread currentThread = Thread.currentThread();
                ClassLoader previous = currentThread.getContextClassLoader();
                try {
                    currentThread.setContextClassLoader(cl);

                    // 5. Invoke the provider (null tells it to use the context ClassLoader)
                    DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
                    List<ConfigSource> sources = provider.getConfigSources(null);

                    // 6. Verify that a ConfigSource was produced
                    assertThat("Exactly one ConfigSource should be returned", sources, hasSize(1));
                    ConfigSource cs = sources.get(0);

                    // 7. The name should contain the file name ".env"
                    assertThat(cs.getName(), containsString(".env"));

                    // 8. The properties map must contain the entries we wrote
                    Map<String, String> props = cs.getProperties();
                    assertThat(props, allOf(
                            hasEntry("FOO", "bar"),
                            hasEntry("BAZ", "qux")
                    ));

                    // 9. The ConfigSource should be able to resolve the values via getValue()
                    assertThat(cs.getValue("FOO"), is("bar"));
                    assertThat(cs.getValue("BAZ"), is("qux"));
                } finally {
                    // restore the original context ClassLoader
                    currentThread.setContextClassLoader(previous);
                }
            }
        } finally {
            // Clean up the temporary directory recursively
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

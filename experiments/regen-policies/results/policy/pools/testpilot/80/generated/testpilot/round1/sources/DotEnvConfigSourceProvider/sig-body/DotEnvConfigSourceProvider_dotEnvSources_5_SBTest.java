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

public class DotEnvConfigSourceProvider_dotEnvSources_5_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // 1. Create a temporary directory that will act as a fake class‑path root.
        Path tempDir = Files.createTempDirectory("dotenv-test");
        try {
            // 2. Write a simple .env file into that directory.
            Path envFile = tempDir.resolve("my.env");
            String content = "FOO=bar\nBAZ=qux\n# comment line\nEMPTY=\n";
            Files.write(envFile, content.getBytes());

            // 3. Build a URLClassLoader that points to the temporary directory.
            URL[] urls = new URL[]{tempDir.toUri().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, null)) {
                // 4. Invoke the method under test.
                List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources("my.env", loader);

                // 5. Basic sanity checks.
                assertNotNull("Returned list must not be null", sources);
                assertFalse("At least one ConfigSource should be returned", sources.isEmpty());

                // 6. The provider creates a single ConfigSource for the given file.
                //    (If the implementation changes to return multiple sources, the assertions
                //    below will still hold for each of them.)
                boolean foundFoo = false;
                boolean foundBaz = false;
                boolean foundEmpty = false;
                for (ConfigSource cs : sources) {
                    // Verify that the source can read the properties we wrote.
                    if ("bar".equals(cs.getValue("FOO"))) {
                        foundFoo = true;
                    }
                    if ("qux".equals(cs.getValue("BAZ"))) {
                        foundBaz = true;
                    }
                    if ("".equals(cs.getValue("EMPTY"))) {
                        foundEmpty = true;
                    }
                    // The source name should contain the location we passed.
                    assertTrue("ConfigSource name should contain the location",
                            cs.getName().contains("my.env"));
                }

                assertTrue("ConfigSource must expose FOO=bar", foundFoo);
                assertTrue("ConfigSource must expose BAZ=qux", foundBaz);
                assertTrue("ConfigSource must expose EMPTY with empty value", foundEmpty);
            }
        } finally {
            // Clean up the temporary directory recursively.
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

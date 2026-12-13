package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_4_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a class‑path root
        // -----------------------------------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "dotenv-test-" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdirs());

        // --------------------------------------------------------------
        // 2. Write a simple .env file into that directory (class‑path root)
        // --------------------------------------------------------------
        File envFile = new File(tempDir, ".env");
        try (FileWriter writer = new FileWriter(envFile)) {
            writer.write("FOO=bar\n");
            writer.write("BAZ=qux\n");
        }

        // --------------------------------------------------------------
        // 3. Build a ClassLoader that points to the temporary directory
        // --------------------------------------------------------------
        URL[] urls = new URL[]{tempDir.toURI().toURL()};
        ClassLoader originalTccl = Thread.currentThread().getContextClassLoader();

        try (URLClassLoader cl = new URLClassLoader(urls, null)) {
            // --------------------------------------------------------------
            // 4. The provider looks at the *context* class‑loader, so we set it
            // --------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(cl);

            // --------------------------------------------------------------
            // 5. Invoke the method under test
            // --------------------------------------------------------------
            List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(cl);

            // --------------------------------------------------------------
            // 6. Basic sanity checks
            // --------------------------------------------------------------
            assertNotNull("Returned list must not be null", sources);
            assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

            // --------------------------------------------------------------
            // 7. Find the ConfigSource that originates from the .env file we created
            // --------------------------------------------------------------
            ConfigSource envSource = null;
            for (ConfigSource cs : sources) {
                // The provider usually names the source ".env" or includes the file name
                if (cs.getName().contains(".env")) {
                    envSource = cs;
                    break;
                }
            }
            assertNotNull("A ConfigSource for the .env file should be present", envSource);

            // --------------------------------------------------------------
            // 8. Verify that the properties are correctly read
            // --------------------------------------------------------------
            assertEquals("bar", envSource.getValue("FOO"));
            assertEquals("qux", envSource.getValue("BAZ"));
        } finally {
            // --------------------------------------------------------------
            // 9. Restore the original context class‑loader
            // --------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalTccl);

            // --------------------------------------------------------------
            // 10. Clean up temporary files
            // --------------------------------------------------------------
            if (envFile.exists()) {
                envFile.delete();
            }
            if (tempDir.exists()) {
                tempDir.delete();
            }
        }
    }
}

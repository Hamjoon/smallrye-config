package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_STest {

    @Test
    public void testGetConfigSources() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will act as the working directory
        Path tempDir = Files.createTempDirectory("dotEnvTest");
        Path envFile = tempDir.resolve(".env");
        Files.write(envFile, Arrays.asList("FOO=bar", "BAZ=qux"));

        // remember the original user.dir and point it to the temporary directory
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toString());

        try {
            // ----- act ---------------------------------------------------------
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread()
                    .getContextClassLoader());

            // ----- assert ------------------------------------------------------
            assertNotNull("The returned list must not be null", sources);
            assertFalse("At least one ConfigSource should be discovered", sources.isEmpty());

            // locate the ConfigSource that contains the keys we wrote
            ConfigSource dotEnvSource = null;
            for (ConfigSource cs : sources) {
                if (cs.getValue("FOO") != null) {
                    dotEnvSource = cs;
                    break;
                }
            }

            assertNotNull("A DotEnv ConfigSource containing the test keys should be present", dotEnvSource);
            assertEquals("bar", dotEnvSource.getValue("FOO"));
            assertEquals("qux", dotEnvSource.getValue("BAZ"));
        } finally {
            // ----- cleanup ------------------------------------------------------
            // restore original user.dir
            if (originalUserDir != null) {
                System.setProperty("user.dir", originalUserDir);
            } else {
                System.clearProperty("user.dir");
            }
            // delete temporary files
            Files.deleteIfExists(envFile);
            Files.deleteIfExists(tempDir);
        }
    }
}

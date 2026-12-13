package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.Collections;
import java.util.Comparator;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_forClassLoader_19_SUTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Create a temporary directory that will act as a custom class‑loader repository
        Path tempDir = Files.createTempDirectory("config-test");
        try {
            // Write a META-INF/microprofile-config.properties file that the builder should pick up
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF"));
            Path propFile = metaInf.resolve("microprofile-config.properties");
            Files.write(propFile, Collections.singletonList("test.prop=hello"));

            // Build a URLClassLoader that only sees the temporary directory
            try (URLClassLoader customCl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null)) {
                // Build the configuration using the custom class loader
                SmallRyeConfig config = new SmallRyeConfigBuilder()
                        .forClassLoader(customCl)   // <-- method under test
                        .addDefaultSources()       // include class‑path properties source
                        .build();

                // Verify that the property defined in the temporary properties file is visible
                String value = config.getValue("test.prop", String.class);
                assertEquals("hello", value);
            }
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SUTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a temporary directory that will act as a custom class‑loader root
        Path tempDir = Files.createTempDirectory("config-test");
        try {
            // Write the ServiceLoader file for ConfigSource
            Path servicesDir = tempDir.resolve("META-INF/services");
            Files.createDirectories(servicesDir);
            Path serviceFile = servicesDir.resolve("org.eclipse.microprofile.config.spi.ConfigSource");
            String implName = TestConfigSource.class.getName(); // fully‑qualified name
            Files.write(serviceFile, implName.getBytes(StandardCharsets.UTF_8));

            // Build a class‑loader that can see the service file (the test class itself is already visible)
            URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, this.getClass().getClassLoader());

            // Build the configuration using the discovered source
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .forClassLoader(cl)          // tell the builder to use our custom loader
                    .addDiscoveredSources()      // the method under test
                    .build();

            // Verify that the discovered source contributed its property
            assertEquals("testValue", config.getValue("test.key", String.class));
        } finally {
            // Clean up the temporary directory
            deleteRecursively(tempDir);
        }
    }

    /** Simple ConfigSource that provides a single property. */
    public static class TestConfigSource implements ConfigSource {
        private static final Map<String, String> PROPS = Collections.singletonMap("test.key", "testValue");

        @Override
        public Map<String, String> getProperties() {
            return PROPS;
        }

        @Override
        public String getValue(String key) {
            return PROPS.get(key);
        }

        @Override
        public String getName() {
            return "test-source";
        }

        @Override
        public int getOrdinal() {
            return 1000;
        }

        @Override
        public Set<String> getPropertyNames() {
            return PROPS.keySet();
        }
    }

    /** Recursively delete a directory tree. */
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SUTest {

    /**
     * Verifies that {@code SmallRyeConfigBuilder#addDiscoveredSources()} discovers a {@link ConfigSource}
     * that is provided via the ServiceLoader mechanism. The test creates a temporary class‑loader that
     * contains a service definition for a custom {@code TestConfigSource}. After invoking
     * {@code addDiscoveredSources()} the built {@link SmallRyeConfig} must contain the property
     * supplied by the discovered source.
     */
    @Test
    public void testAddDiscoveredSources() throws IOException {
        // ---------------------------------------------------------------------
        // 1. Create a temporary directory that will act as a class‑path element.
        // ---------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("smallrye-config-test");
        try {
            // ---------------------------------------------------------------
            // 2. Write the ServiceLoader file: META-INF/services/ConfigSource
            // ---------------------------------------------------------------
            Path servicesDir = tempDir.resolve("META-INF/services");
            Files.createDirectories(servicesDir);
            Path serviceFile = servicesDir.resolve(ConfigSource.class.getName());
            // The fully‑qualified name of the inner test class.
            String implClassName = SmallRyeConfigBuilder_addDiscoveredSources_2_SUTest.TestConfigSource.class.getName();
            Files.write(serviceFile, implClassName.getBytes());

            // ---------------------------------------------------------------
            // 3. Build a URLClassLoader that loads from the temporary directory.
            // ---------------------------------------------------------------
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader testClassLoader = new URLClassLoader(urls, getClass().getClassLoader())) {

                // -----------------------------------------------------------
                // 4. Build the configuration using the custom class‑loader.
                // -----------------------------------------------------------
                SmallRyeConfig config = new SmallRyeConfigBuilder()
                        .forClassLoader(testClassLoader)   // tell the builder where to look for services
                        .addDiscoveredSources()            // the method under test
                        .build();

                // -----------------------------------------------------------
                // 5. Verify that the discovered source contributed its property.
                // -----------------------------------------------------------
                assertEquals("value", config.getValue("test.prop", String.class));

                // -----------------------------------------------------------
                // 6. Verify that the source is present in the config's source list.
                // -----------------------------------------------------------
                boolean sourceFound = false;
                for (ConfigSource cs : config.getConfigSources()) {
                    if ("TestConfigSource".equals(cs.getName())) {
                        sourceFound = true;
                        break;
                    }
                }
                assertTrue("Discovered TestConfigSource should be present", sourceFound);
            }
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempDir);
        }
    }

    // -------------------------------------------------------------------------
    // Helper method to delete a directory tree (Java 8 compatible).
    // -------------------------------------------------------------------------
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }

    // -------------------------------------------------------------------------
    // Simple ConfigSource implementation used for the ServiceLoader test.
    // -------------------------------------------------------------------------
    public static class TestConfigSource implements ConfigSource {

        private static final Map<String, String> PROPS = Collections.singletonMap("test.prop", "value");

        @Override
        public Map<String, String> getProperties() {
            return PROPS;
        }

        @Override
        public String getValue(String propertyName) {
            return PROPS.get(propertyName);
        }

        @Override
        public String getName() {
            return "TestConfigSource";
        }

        @Override
        public int getOrdinal() {
            // A low ordinal ensures it does not override higher‑priority sources.
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return PROPS.keySet();
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.spi.ConfigSourceProvider;
import io.smallrye.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SUTest {

    /**
     * A simple {@link ConfigSourceProvider} that supplies a single {@link ConfigSource}
     * containing the property {@code test.key=value}.
     */
    public static class TestConfigSourceProvider implements ConfigSourceProvider {
        @Override
        public Iterable<ConfigSource> getConfigSources(final ClassLoader classLoader) {
            ConfigSource source = new ConfigSource() {
                private final Map<String, String> props = new HashMap<>();

                {
                    props.put("test.key", "value");
                }

                @Override
                public String getName() {
                    return "test-provider";
                }

                @Override
                public int getOrdinal() {
                    return 100;
                }

                @Override
                public Map<String, String> getProperties() {
                    return Collections.unmodifiableMap(props);
                }

                @Override
                public String getValue(final String propertyName) {
                    return props.get(propertyName);
                }
            };
            return Collections.singletonList(source);
        }
    }

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as a custom class‑loader
        //    root and write the ServiceLoader definition file into it.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("sp-test");
        Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = metaInf.resolve("io.smallrye.config.spi.ConfigSourceProvider");
        // The fully‑qualified name of the provider defined above.
        String providerFqn = TestConfigSourceProvider.class.getName();
        Files.write(serviceFile, providerFqn.getBytes());

        // -----------------------------------------------------------------
        // 2. Build a URLClassLoader that can see both the temporary directory
        //    (containing the service definition) and the current classpath
        //    (so it can load the provider class itself).
        // -----------------------------------------------------------------
        URL[] urls = new URL[] { tempDir.toUri().toURL() };
        try (URLClassLoader ucl = new URLClassLoader(urls, getClass().getClassLoader())) {

            // -----------------------------------------------------------------
            // 3. Build the configuration using the custom class‑loader and ask
            //    the builder to discover sources.
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .forClassLoader(ucl)
                    .addDiscoveredSources();

            SmallRyeConfig config = builder.build();

            // -----------------------------------------------------------------
            // 4. Verify that the property supplied by our test provider is
            //    present in the resulting configuration.
            // -----------------------------------------------------------------
            String value = config.getValue("test.key", String.class);
            assertEquals("value", value);
        } finally {
            // Clean up the temporary directory recursively.
            // (Java 8+ – walk file tree and delete)
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (Exception ignored) {
                     }
                 });
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_SBTest {

    /**
     * A simple {@link Converter} implementation that will be discovered via {@link java.util.ServiceLoader}
     * when the test supplies a custom {@link ClassLoader} containing the appropriate
     * {@code META-INF/services} descriptor.
     */
    public static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testDiscoverConverters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory that will act as the class‑path for a
        //    custom URLClassLoader. Inside it we create the service descriptor
        //    required by ServiceLoader for the Converter interface.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("converter-spi");
        try {
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve(Converter.class.getName());
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
                writer.println(DummyConverter.class.getName());
            }

            // -----------------------------------------------------------------
            // 2. Build a URLClassLoader that loads from the temporary directory.
            // -----------------------------------------------------------------
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            URLClassLoader customLoader = new URLClassLoader(urls, null); // parent null to avoid leakage

            // -----------------------------------------------------------------
            // 3. Instantiate the builder and inject the custom ClassLoader via
            //    reflection (the field is named "classLoader" in SmallRyeConfigBuilder).
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            Field clField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
            clField.setAccessible(true);
            clField.set(builder, customLoader);

            // -----------------------------------------------------------------
            // 4. Invoke the method under test.
            // -----------------------------------------------------------------
            // The concrete return type of discoverConverters() is List<io.smallrye.config.Converter<?>>,
            // but we only need to inspect the runtime class, so we use a raw List.
            @SuppressWarnings("unchecked")
            List<Converter<?>> converters = (List<Converter<?>>) (List<?>) builder.discoverConverters();

            // -----------------------------------------------------------------
            // 5. Verify that our DummyConverter was discovered.
            // -----------------------------------------------------------------
            assertNotNull("discoverConverters() must not return null", converters);
            assertEquals("Exactly one converter should be discovered", 1, converters.size());
            assertTrue("Discovered converter should be an instance of DummyConverter",
                    converters.get(0).getClass().equals(DummyConverter.class));
        } finally {
            // -----------------------------------------------------------------
            // Clean up the temporary directory recursively.
            // -----------------------------------------------------------------
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree (Java 8 compatible)
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converter;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverConverters_8_SBTest {

    /**
     * Simple {@link Converter} implementation used only for this test.
     */
    public static class TestConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "converted:" + value;
        }
    }

    @Test
    public void testDiscoverConverters() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a temporary directory that will act as a class‑path entry
        //    containing the ServiceLoader configuration file.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("src-test-converter");
        try {
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve(Converter.class.getName());

            // Write the fully‑qualified name of the test converter to the file.
            // The class is an inner class, therefore the name contains a '$'.
            String converterFqn = TestConverter.class.getName();
            Files.write(serviceFile, converterFqn.getBytes());

            // -----------------------------------------------------------------
            // 2) Build a URLClassLoader that points to the temporary directory.
            //    It delegates to the current class loader so that the test
            //    converter class itself can be loaded.
            // -----------------------------------------------------------------
            URL[] urls = new URL[] { tempDir.toUri().toURL() };
            try (URLClassLoader testClassLoader = new URLClassLoader(urls,
                    SmallRyeConfigBuilder_discoverConverters_8_SBTest.class.getClassLoader())) {

                // -----------------------------------------------------------------
                // 3) Create a builder and inject the custom class loader.
                //    The builder class provides a public `setClassLoader` method.
                // -----------------------------------------------------------------
                SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
                builder.setClassLoader(testClassLoader);

                // -----------------------------------------------------------------
                // 4) Invoke the method under test.
                // -----------------------------------------------------------------
                List<Converter<?>> converters = builder.discoverConverters();

                // -----------------------------------------------------------------
                // 5) Verify that our test converter is present in the discovered list.
                // -----------------------------------------------------------------
                assertNotNull("discoverConverters() must not return null", converters);
                assertFalse("discoverConverters() must return at least one converter", converters.isEmpty());

                boolean found = converters.stream()
                        .anyMatch(c -> c.getClass().equals(TestConverter.class));
                assertTrue("The TestConverter should have been discovered via ServiceLoader", found);
            }
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempDir);
        }
    }

    // -------------------------------------------------------------------------
    // Helper to delete a directory tree.
    // -------------------------------------------------------------------------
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

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SUTest {

    // Simple type used for the custom converter test
    public static class MyType {
        final String value;

        MyType(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyType)) return false;
            MyType myType = (MyType) o;
            return value.equals(myType.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyType{" + "value='" + value + '\'' + '}';
        }
    }

    // Converter that will be discovered via ServiceLoader
    public static class MyTypeConverter implements Converter<MyType> {
        @Override
        public MyType convert(String value) {
            return new MyType(value);
        }
    }

    @Test
    public void testAddDiscoveredConverters() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create a temporary class‑loader that contains a service definition
        //    for the custom converter.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("srye-config-test");
        try {
            // META-INF/services/org.eclipse.microprofile.config.spi.Converter
            Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
            Path serviceFile = metaInf.resolve("org.eclipse.microprofile.config.spi.Converter");
            try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
                // Fully‑qualified name of the converter implementation
                pw.println(MyTypeConverter.class.getName());
            }

            URLClassLoader testClassLoader = new URLClassLoader(
                    new URL[]{tempDir.toUri().toURL()},
                    this.getClass().getClassLoader());

            // -----------------------------------------------------------------
            // 2. Build a SmallRyeConfig using that class‑loader and ask it to
            //    discover converters.
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                    .forClassLoader(testClassLoader)   // ensure discovery uses our loader
                    .addDiscoveredConverters();        // the method under test

            SmallRyeConfig config = builder.build();

            // -----------------------------------------------------------------
            // 3. Verify that the custom converter is now available.
            // -----------------------------------------------------------------
            Optional<Converter<MyType>> optionalConverter = config.getConverter(MyType.class);
            assertTrue("Converter for MyType should have been discovered", optionalConverter.isPresent());

            Converter<MyType> converter = optionalConverter.get();
            assertTrue("Discovered converter should be an instance of MyTypeConverter",
                    converter instanceof MyTypeConverter);

            // Also verify that conversion works as expected.
            MyType result = converter.convert("hello");
            assertEquals(new MyType("hello"), result);
        } finally {
            // Clean up the temporary directory (best‑effort, ignore failures)
            try {
                Files.walk(tempDir)
                        .sorted((a, b) -> b.compareTo(a)) // delete children first
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }
    }
}

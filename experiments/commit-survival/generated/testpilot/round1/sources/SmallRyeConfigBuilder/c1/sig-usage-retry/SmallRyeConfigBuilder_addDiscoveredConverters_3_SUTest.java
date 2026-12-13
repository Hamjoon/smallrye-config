package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SUTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary class‑loader that contains a service file for
        //    our custom converter (MyCustomConverter). The service file must be
        //    located at META-INF/services/org.eclipse.microprofile.config.spi.Converter
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("srye-config-test");
        Path metaInf = tempDir.resolve("META-INF/services");
        Files.createDirectories(metaInf);
        Path serviceFile = metaInf.resolve("org.eclipse.microprofile.config.spi.Converter");
        Files.write(serviceFile,
                (MyCustomConverter.class.getName() + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));

        ClassLoader originalCl = Thread.currentThread().getContextClassLoader();
        URLClassLoader testCl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, originalCl);
        Thread.currentThread().setContextClassLoader(testCl);

        try {
            // -----------------------------------------------------------------
            // 2. Build a SmallRyeConfig that contains a property we want to convert.
            // -----------------------------------------------------------------
            Map<String, String> props = Collections.singletonMap("my.custom", "42");
            ConfigSource testSource = new TestConfigSource(props);

            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .withSources(testSource)          // add our test source
                    .addDiscoveredConverters()        // discover converters via ServiceLoader
                    .build();

            // -----------------------------------------------------------------
            // 3. Retrieve the value as MyCustom – the custom converter must have been
            //    discovered, otherwise an exception would be thrown.
            // -----------------------------------------------------------------
            MyCustom result = config.getValue("my.custom", MyCustom.class);
            assertNotNull("Converter should have produced a MyCustom instance", result);
            assertEquals("Converted value must match the property value", 42, result.getValue());
        } finally {
            // -----------------------------------------------------------------
            // 4. Restore the original context class‑loader and clean up.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(originalCl);
            deleteRecursively(tempDir);
        }
    }

    // -----------------------------------------------------------------
    // Helper: a very small ConfigSource implementation that simply returns
    // the supplied map.
    // -----------------------------------------------------------------
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        TestConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String name) {
            return properties.get(name);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    // -----------------------------------------------------------------
    // Domain type used only for this test – not a built‑in type.
    // -----------------------------------------------------------------
    public static class MyCustom {
        private final int value;

        public MyCustom(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    // -----------------------------------------------------------------
    // Converter that turns a String into a MyCustom instance.
    // -----------------------------------------------------------------
    public static class MyCustomConverter implements Converter<MyCustom> {
        @Override
        public MyCustom convert(String value) {
            return new MyCustom(Integer.parseInt(value));
        }
    }

    // -----------------------------------------------------------------
    // Recursive delete of the temporary directory created for the test.
    // -----------------------------------------------------------------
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

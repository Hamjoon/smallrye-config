package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_loadConfigSource_3_STest {

    /**
     * Subclass that makes the protected {@code loadConfigSource} method visible for testing.
     * The superclass {@link PropertiesConfigSourceProvider} does not have a no‑arg constructor,
     * so we provide the required arguments (a dummy name, the current thread's context
     * class loader and {@code false} for the {@code optional} flag).
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        TestableProvider() {
            super("", Thread.currentThread().getContextClassLoader(), false);
        }

        ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        // 1. Create a temporary .properties file with known content
        File tempFile = Files.createTempFile("test", ".properties").toFile();
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("app.name=SmallRye\n");
            writer.write("app.version=1.0.0\n");
        }

        // 2. Obtain the URL of the temporary file
        URL url = tempFile.toURI().toURL();

        // 3. Use the testable provider to load the ConfigSource
        int expectedOrdinal = 123;
        TestableProvider provider = new TestableProvider();
        ConfigSource configSource = provider.load(url, expectedOrdinal);

        // 4. Verify the ConfigSource is not null and has the expected ordinal
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

        // 5. Verify the name contains the file name (implementation detail, but typical)
        assertTrue("ConfigSource name should contain the file name",
                configSource.getName().contains(tempFile.getName()));

        // 6. Verify the properties are correctly read
        Map<String, String> props = configSource.getProperties();
        assertEquals("There should be exactly two properties", 2, props.size());
        assertEquals("SmallRye", props.get("app.name"));
        assertEquals("1.0.0", props.get("app.version"));

        // 7. Verify getValue works as expected
        assertEquals("SmallRye", configSource.getValue("app.name"));
        assertEquals("1.0.0", configSource.getValue("app.version"));
        assertNull("Unknown key should return null", configSource.getValue("non.existent"));
    }
}

package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_loadConfigSource_3_STest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("app.name=SmallRye\n");
            writer.write("app.version=1.0.0\n");
        }

        // Convert the file to a URL
        URL url = tempFile.toURI().toURL();

        // Use a distinct ordinal to verify it is honoured
        int expectedOrdinal = 456;

        // The constructor of PropertiesConfigSourceProvider requires:
        //   (String location, ClassLoader classLoader, boolean optional)
        // We do not need a specific location for this test, so we pass null.
        // The current thread's context class loader is appropriate.
        // The provider is not optional for this test, so we pass false.
        PropertiesConfigSourceProvider provider =
                new PropertiesConfigSourceProvider(null,
                                                   Thread.currentThread().getContextClassLoader(),
                                                   false);

        // Invoke the method under test
        ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

        // Basic sanity checks
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

        // Verify that the properties are correctly loaded
        Map<String, String> props = configSource.getProperties();
        assertEquals("There should be exactly two properties", 2, props.size());
        assertEquals("SmallRye", props.get("app.name"));
        assertEquals("1.0.0", props.get("app.version"));

        // Verify getValue works as expected
        assertEquals("SmallRye", configSource.getValue("app.name"));
        assertEquals("1.0.0", configSource.getValue("app.version"));
        assertNull("Non‑existent key should return null", configSource.getValue("non.existent"));
    }
}

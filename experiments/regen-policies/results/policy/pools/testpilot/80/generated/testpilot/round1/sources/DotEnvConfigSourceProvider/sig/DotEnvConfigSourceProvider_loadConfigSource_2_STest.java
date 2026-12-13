package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_loadConfigSource_2_STest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Create a temporary .env file with a single property
        Path tempFile = Files.createTempFile("test", ".env");
        try {
            Files.write(tempFile, "TEST_KEY=TEST_VALUE".getBytes());

            // Obtain the URL of the temporary file
            URL url = tempFile.toUri().toURL();

            // Instantiate the provider (the class under test)
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

            // Call the protected method – we are in the same package, so it is accessible
            int expectedOrdinal = 123;
            ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

            // Basic assertions about the returned ConfigSource
            assertNotNull("ConfigSource should not be null", configSource);
            assertEquals("Ordinal should be the one supplied", expectedOrdinal, configSource.getOrdinal());

            // The name should contain the file name (implementation detail, but guaranteed by the provider)
            assertTrue("ConfigSource name should contain the file name",
                    configSource.getName().contains(tempFile.getFileName().toString()));

            // The property we wrote must be present
            assertEquals("Property value must match the file content",
                    "TEST_VALUE", configSource.getValue("TEST_KEY"));

            // The underlying map should contain exactly one entry
            Map<String, String> props = configSource.getProperties();
            assertNotNull("Properties map must not be null", props);
            assertEquals("Properties map should contain exactly one entry", 1, props.size());
            assertTrue("Properties map must contain the key we wrote", props.containsKey("TEST_KEY"));
            assertEquals("Map value must match the file content", "TEST_VALUE", props.get("TEST_KEY"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

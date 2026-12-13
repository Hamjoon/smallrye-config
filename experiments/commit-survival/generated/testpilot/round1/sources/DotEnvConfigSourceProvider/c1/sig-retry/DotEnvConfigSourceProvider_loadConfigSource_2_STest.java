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
        // Prepare a temporary .env file with various lines
        Path tempFile = Files.createTempFile("test", ".env");
        try {
            String content = ""
                    + "# This is a comment line\n"
                    + "FOO=bar\n"
                    + "EMPTY=\n"
                    + "\n"                     // blank line
                    + "SPACED = value with spaces\n"   // removed trailing space after the value
                    + "QUOTED=\"quoted value\"\n";
            Files.write(tempFile, content.getBytes());

            URL url = tempFile.toUri().toURL();
            int ordinal = 123;

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            ConfigSource configSource = provider.loadConfigSource(url, ordinal);

            // Basic non‑null checks
            assertNotNull("ConfigSource should not be null", configSource);
            assertEquals("Ordinal should be the one supplied", ordinal, configSource.getOrdinal());

            // Verify that the properties were parsed correctly
            Map<String, String> props = configSource.getProperties();

            assertEquals("bar", props.get("FOO"));
            assertEquals("", props.get("EMPTY"));
            assertEquals("value with spaces", props.get("SPACED"));
            assertEquals("\"quoted value\"", props.get("QUOTED"));

            // Ensure comment and blank lines are ignored
            assertFalse("Comment line should not be present", props.containsKey("# This is a comment line"));
            assertFalse("Blank line should not create an empty key", props.containsKey(""));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

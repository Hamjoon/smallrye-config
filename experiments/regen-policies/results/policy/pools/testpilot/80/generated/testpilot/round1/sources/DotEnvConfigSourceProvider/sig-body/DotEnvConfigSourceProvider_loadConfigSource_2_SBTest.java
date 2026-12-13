package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_loadConfigSource_2_SBTest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Create a temporary .env file with a few entries, a comment and an empty value
        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        try {
            String content = ""
                    + "# this is a comment line\n"
                    + "FOO=bar\n"
                    + "BAZ=qux\n"
                    + "EMPTY=\n";
            Files.writeString(tempFile, content);

            URL url = tempFile.toUri().toURL();
            int ordinal = 123;

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            ConfigSource configSource = provider.loadConfigSource(url, ordinal);

            // Basic sanity checks
            assertNotNull("ConfigSource should not be null", configSource);
            assertEquals("Ordinal should be preserved", ordinal, configSource.getOrdinal());

            // Name must contain the source URL as defined in the overridden getName()
            assertTrue("ConfigSource name should contain the URL",
                    configSource.getName().contains("[source=" + url + "]"));

            // Verify that the properties have been read correctly
            assertEquals("Value for FOO should be 'bar'", "bar", configSource.getValue("FOO"));
            assertEquals("Value for BAZ should be 'qux'", "qux", configSource.getValue("BAZ"));
            // Empty value should be represented as an empty string (not null)
            assertEquals("Empty value should be an empty string", "", configSource.getValue("EMPTY"));
            // Comment line must be ignored
            assertNull("Comment line should not be present as a property", configSource.getValue("# this is a comment line"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

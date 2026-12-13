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
        // ----- arrange -------------------------------------------------------
        // Create a temporary .env file with a few lines covering typical cases
        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        try {
            String content = ""
                    + "# this is a comment line and must be ignored\n"
                    + "FOO=bar\n"
                    + "BAZ=\"qux\"\n"
                    + "EMPTY=\n"
                    + "SPACED = value with spaces \n";
            Files.writeString(tempFile, content);

            URL url = tempFile.toUri().toURL();
            int expectedOrdinal = 123;

            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

            // ----- act -----------------------------------------------------------
            ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

            // ----- assert --------------------------------------------------------
            // ordinal should be the one we passed
            assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

            // the ConfigSource must expose the parsed properties
            Map<String, String> props = configSource.getProperties();

            // expected keys
            assertTrue("FOO key must be present", props.containsKey("FOO"));
            assertTrue("BAZ key must be present", props.containsKey("BAZ"));
            assertTrue("EMPTY key must be present", props.containsKey("EMPTY"));
            assertTrue("SPACED key must be present", props.containsKey("SPACED"));

            // expected values (quotes are retained, spaces trimmed)
            assertEquals("bar", props.get("FOO"));
            // The provider keeps the surrounding quotes for quoted values
            assertEquals("\"qux\"", props.get("BAZ"));
            assertEquals("", props.get("EMPTY"));
            assertEquals("value with spaces", props.get("SPACED"));

            // comment line must not appear as a property
            assertFalse("Comment lines must be ignored", props.containsKey("# this is a comment line and must be ignored"));
        } finally {
            // clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

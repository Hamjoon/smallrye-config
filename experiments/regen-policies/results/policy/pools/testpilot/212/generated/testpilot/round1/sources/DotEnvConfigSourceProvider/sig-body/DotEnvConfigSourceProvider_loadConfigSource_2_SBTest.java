package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

public class DotEnvConfigSourceProvider_loadConfigSource_2_SBTest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // 1. Create a temporary .env file with a few entries
        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        try {
            Files.write(tempFile, (
                    "FOO=bar\n" +
                    "BAZ=qux\n" +
                    "# this is a comment line that should be ignored\n" +
                    "EMPTY=\n"
            ).getBytes());

            // 2. Convert the file path to a URL
            URL url = tempFile.toUri().toURL();

            // 3. Instantiate the provider and invoke the protected method
            DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
            int expectedOrdinal = 123;
            ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

            // 4. Verify the ConfigSource is not null
            assertNotNull("ConfigSource should not be null", configSource);

            // 5. Verify the ordinal is the one we passed
            assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

            // 6. Verify the name contains the source URL as defined in the overridden getName()
            String name = configSource.getName();
            assertThat("ConfigSource name should contain the source URL", name, containsString("[source=" + url + "]"));

            // 7. Verify that the properties from the .env file are present
            assertEquals("Value for key FOO should be 'bar'", "bar", configSource.getValue("FOO"));
            assertEquals("Value for key BAZ should be 'qux'", "qux", configSource.getValue("BAZ"));
            // Empty value should be represented as an empty string (not null)
            assertEquals("Value for key EMPTY should be empty string", "", configSource.getValue("EMPTY"));

            // 8. Verify that the whole property map contains the expected entries
            // (the map may contain more entries, but at least these must be present)
            assertEquals("FOO should map to 'bar' in the property map", "bar", configSource.getProperties().get("FOO"));
            assertEquals("BAZ should map to 'qux' in the property map", "qux", configSource.getProperties().get("BAZ"));
            assertEquals("EMPTY should map to empty string in the property map", "", configSource.getProperties().get("EMPTY"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

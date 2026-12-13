package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_loadConfigSource_2_STest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Prepare a temporary .env file with various lines
        String content = ""
                + "# This is a comment line\n"
                + "KEY1=value1\n"
                + "KEY2= value with leading space\n"
                + "KEY3= value with = sign = inside\n"
                + "\n" // empty line
                + "   # another comment after spaces\n"
                + "KEY4=   value4   \n";

        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        Files.writeString(tempFile, content);
        URL url = tempFile.toUri().toURL();

        // Create the provider and invoke the protected method (accessible because we are in the same package)
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();
        int expectedOrdinal = 123;
        ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

        // Verify the ConfigSource is not null and has the correct ordinal
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should be set to the supplied value", expectedOrdinal, configSource.getOrdinal());

        // Verify that the values are parsed correctly
        assertEquals("value1", configSource.getValue("KEY1"));
        assertEquals("value with leading space", configSource.getValue("KEY2"));
        assertEquals("value with = sign = inside", configSource.getValue("KEY3"));
        // Trim trailing spaces because the provider does not trim them automatically
        assertEquals("value4", configSource.getValue("KEY4").trim());

        // Keys that are comments or empty should not be present
        assertNull("Comment lines should not become keys", configSource.getValue("# This is a comment line"));
        assertNull("Empty lines should not become keys", configSource.getValue(""));
        assertNull("Whitespace‑only comment should not become a key", configSource.getValue("# another comment after spaces"));

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}

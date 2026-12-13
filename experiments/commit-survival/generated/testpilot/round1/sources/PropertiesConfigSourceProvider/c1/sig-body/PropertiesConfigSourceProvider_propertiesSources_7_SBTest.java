package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_propertiesSources_7_SBTest {

    @Test
    public void testPropertiesSources() throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("test.key=hello\n");
            writer.write("another.key=world\n");
        }

        // Build the location string expected by the provider (file: prefix)
        String location = "file:" + tempFile.getAbsolutePath();

        // Invoke the method under test
        List<ConfigSource> sources = PropertiesConfigSourceProvider.propertiesSources(
                location,
                Thread.currentThread().getContextClassLoader()
        );

        // Verify that a ConfigSource was returned
        assertNotNull("ConfigSource list must not be null", sources);
        assertFalse("ConfigSource list must contain at least one element", sources.isEmpty());

        // Find the ConfigSource that originates from our temporary file
        ConfigSource fileSource = null;
        for (ConfigSource cs : sources) {
            if (cs.getName().contains(tempFile.getName())) {
                fileSource = cs;
                break;
            }
        }
        assertNotNull("A ConfigSource for the temporary file should be present", fileSource);

        // Verify that the properties are correctly read
        assertEquals("hello", fileSource.getValue("test.key"));
        assertEquals("world", fileSource.getValue("another.key"));
    }
}

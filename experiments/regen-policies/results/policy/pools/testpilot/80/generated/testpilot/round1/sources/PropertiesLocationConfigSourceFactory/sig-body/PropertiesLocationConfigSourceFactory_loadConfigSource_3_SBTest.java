package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_SBTest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
            writer.write("another.key=anotherValue\n");
        }

        URL url = tempFile.toURI().toURL();

        // Instantiate the factory (protected method is accessible because we are in the same package)
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Load the ConfigSource with a custom ordinal
        int expectedOrdinal = 250;
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        // Verify the type
        assertTrue("ConfigSource should be a PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);

        // Verify the ordinal is honoured
        assertEquals("Ordinal should match the one supplied", expectedOrdinal, configSource.getOrdinal());

        // Verify the properties are correctly read
        assertEquals("myValue", configSource.getValue("my.key"));
        assertEquals("anotherValue", configSource.getValue("another.key"));

        // Verify the name contains the file name (implementation detail of PropertiesConfigSource)
        assertTrue("ConfigSource name should contain the file name",
                configSource.getName().contains(tempFile.getName()));
    }
}

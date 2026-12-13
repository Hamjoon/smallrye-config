package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_STest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("key1=value1\n");
            writer.write("key2=value2\n");
        }

        URL url = tempFile.toURI().toURL();
        int expectedOrdinal = 123;

        // Instantiate the factory (it may be abstract, so we use an anonymous subclass)
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory() {};

        // Invoke the protected method (accessible because the test is in the same package)
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        // Verify the ConfigSource is not null
        assertNotNull("ConfigSource should not be null", configSource);

        // Verify the ordinal is set correctly
        assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

        // Verify the properties are loaded correctly
        Map<String, String> props = configSource.getProperties();
        assertNotNull("Properties map should not be null", props);
        assertEquals("There should be exactly 2 properties", 2, props.size());
        assertEquals("value1", configSource.getValue("key1"));
        assertEquals("value2", configSource.getValue("key2"));
        assertEquals("value1", props.get("key1"));
        assertEquals("value2", props.get("key2"));
    }
}

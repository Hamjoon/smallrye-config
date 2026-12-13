package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_SBTest {

    @Test
    public void testLoadConfigSource() throws Exception {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("foo=bar\n");
            writer.write("hello=world\n");
        }

        URL url = tempFile.toURI().toURL();

        // Sub‑class the factory to expose the protected method
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory() {
            // no additional behaviour needed
        };

        // Invoke the method under test
        ConfigSource configSource = factory.loadConfigSource(url, 200);

        // Verify the returned ConfigSource
        assertNotNull("ConfigSource should not be null", configSource);
        assertTrue("ConfigSource should be a PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);
        assertEquals("Ordinal should be the one supplied", 200, configSource.getOrdinal());

        // Verify that the properties were loaded correctly
        assertEquals("bar", configSource.getValue("foo"));
        assertEquals("world", configSource.getValue("hello"));
        // The underlying map should contain at least the two entries we wrote
        assertTrue("Properties map should contain key 'foo'", configSource.getProperties().containsKey("foo"));
        assertTrue("Properties map should contain key 'hello'", configSource.getProperties().containsKey("hello"));
    }
}

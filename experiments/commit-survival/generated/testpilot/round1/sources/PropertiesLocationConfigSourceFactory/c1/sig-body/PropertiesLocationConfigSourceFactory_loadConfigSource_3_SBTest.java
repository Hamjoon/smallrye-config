package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_SBTest {

    @Test
    public void testLoadConfigSource() throws Exception {
        // Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (Writer writer = new FileWriter(tempFile)) {
            writer.write("foo=bar\n");
            writer.write("hello=world\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        // Instantiate the factory (the class is not abstract in the source, but we use an anonymous subclass
        // to be safe in case it becomes abstract in the future)
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory() {
        };

        // Invoke the protected method (accessible because the test is in the same package)
        ConfigSource configSource = factory.loadConfigSource(url, ordinal);

        // Basic sanity checks
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should be the one supplied", ordinal, configSource.getOrdinal());

        // Verify that the properties were loaded correctly
        Map<String, String> props = configSource.getProperties();
        assertEquals("bar", props.get("foo"));
        assertEquals("world", props.get("hello"));

        // The name of the ConfigSource should contain the file name (implementation detail, but a reasonable check)
        assertTrue("ConfigSource name should contain the file name",
                configSource.getName().contains(tempFile.getName()));
    }
}

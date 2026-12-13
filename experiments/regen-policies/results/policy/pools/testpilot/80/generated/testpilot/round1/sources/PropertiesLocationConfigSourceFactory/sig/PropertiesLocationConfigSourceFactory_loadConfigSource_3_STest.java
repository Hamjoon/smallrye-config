package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_STest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a temporary .properties file with a known key/value pair
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("test", ".properties");
        tempFile.toFile().deleteOnExit();

        Properties props = new Properties();
        props.setProperty("my.key", "myValue");
        try (OutputStream out = Files.newOutputStream(tempFile)) {
            props.store(out, "test properties");
        }

        URL url = tempFile.toUri().toURL();
        int expectedOrdinal = 123;

        // -----------------------------------------------------------------
        // The method under test is protected, but we are in the same package,
        // so we can call it directly on an instance of the concrete class.
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        // -----------------------------------------------------------------
        // Verify that the returned ConfigSource contains the property and
        // reports the ordinal we passed.
        // -----------------------------------------------------------------
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should be the one supplied", expectedOrdinal, configSource.getOrdinal());
        assertEquals("Property value should match", "myValue", configSource.getValue("my.key"));
        // The name usually contains the URL; we just check that it is not empty
        assertNotNull("ConfigSource name should not be null", configSource.getName());
        assertFalse("ConfigSource name should not be empty", configSource.getName().isEmpty());
    }
}

package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_SBTest {

    /**
     * Subclass that makes the protected {@code loadConfigSource} method public for testing.
     */
    private static class TestableFactory extends PropertiesLocationConfigSourceFactory {
        @Override
        public ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
            writer.flush();
        }

        URL url = tempFile.toURI().toURL();
        int expectedOrdinal = 456;

        // -----------------------------------------------------------------
        // 2. Invoke the method under test.
        // -----------------------------------------------------------------
        TestableFactory factory = new TestableFactory();
        ConfigSource configSource = factory.loadConfigSource(url, expectedOrdinal);

        // -----------------------------------------------------------------
        // 3. Verify the returned ConfigSource is a PropertiesConfigSource,
        //    has the correct ordinal, and can read the property we wrote.
        // -----------------------------------------------------------------
        assertNotNull("ConfigSource should not be null", configSource);
        assertTrue("ConfigSource should be an instance of PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);

        // ordinal
        assertEquals("Ordinal should be the one supplied to loadConfigSource",
                expectedOrdinal, configSource.getOrdinal());

        // property value
        assertEquals("Property value should match the one defined in the file",
                "myValue", configSource.getValue("my.key"));

        // name (conventionally includes the file name)
        String name = configSource.getName();
        assertNotNull("ConfigSource name should not be null", name);
        assertTrue("ConfigSource name should contain the temporary file name",
                name.contains(tempFile.getName()));
    }
}

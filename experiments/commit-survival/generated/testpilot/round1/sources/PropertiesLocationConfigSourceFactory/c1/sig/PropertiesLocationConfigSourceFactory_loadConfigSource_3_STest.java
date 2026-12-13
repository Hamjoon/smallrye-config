package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_STest {

    // expose the protected method via a concrete subclass
    private static class TestFactory extends PropertiesLocationConfigSourceFactory {
        ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        // 1. Create a temporary properties file
        File tempFile = Files.createTempFile("test", ".properties").toFile();
        tempFile.deleteOnExit();

        Properties props = new Properties();
        props.setProperty("alpha", "A");
        props.setProperty("beta", "B");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            props.store(out, "test properties");
        }

        // 2. Obtain its URL
        URL url = tempFile.toURI().toURL();

        // 3. Load the ConfigSource using the factory
        TestFactory factory = new TestFactory();
        int expectedOrdinal = 123;
        ConfigSource cs = factory.load(url, expectedOrdinal);

        // 4. Verify the ConfigSource is not null
        assertNotNull("ConfigSource should not be null", cs);

        // 5. Verify the ordinal is the one we passed
        assertEquals("Ordinal should match the supplied value", expectedOrdinal, cs.getOrdinal());

        // 6. Verify the name contains the file name (implementation detail)
        assertTrue("ConfigSource name should contain the file name",
                cs.getName().contains(tempFile.getName()));

        // 7. Verify the properties are correctly read
        assertEquals("Value for key 'alpha' should be 'A'", "A", cs.getValue("alpha"));
        assertEquals("Value for key 'beta' should be 'B'", "B", cs.getValue("beta"));
        assertNull("Non‑existent key should return null", cs.getValue("gamma"));

        // 8. Verify the whole property map matches the original
        assertEquals("Property map size should match", 2, cs.getProperties().size());
        assertEquals("Map entry for 'alpha' should be 'A'", "A", cs.getProperties().get("alpha"));
        assertEquals("Map entry for 'beta' should be 'B'", "B", cs.getProperties().get("beta"));
    }
}

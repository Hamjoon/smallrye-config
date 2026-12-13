package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_loadConfigSource_3_STest {

    /**
     * Sub‑class that makes the protected {@code loadConfigSource} method visible for testing.
     */
    private static class TestableFactory extends PropertiesLocationConfigSourceFactory {
        ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a temporary *.properties file with a couple of entries
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("test", ".properties");
        try {
            String content = "alpha=one\nbeta=two\n";
            Files.write(tempFile, content.getBytes());

            URL url = tempFile.toUri().toURL();

            // -------------------------------------------------------------
            // 2️⃣  Invoke the method under test via the testable subclass
            // -------------------------------------------------------------
            TestableFactory factory = new TestableFactory();
            int expectedOrdinal = 456;
            ConfigSource cs = factory.load(url, expectedOrdinal);

            // -------------------------------------------------------------
            // 3️⃣  Verify the resulting ConfigSource
            // -------------------------------------------------------------
            assertNotNull("ConfigSource must not be null", cs);
            assertEquals("Ordinal must be the one supplied", expectedOrdinal, cs.getOrdinal());

            // The name is usually derived from the URL – we only check that it contains the file name
            assertTrue("ConfigSource name should contain the file name",
                    cs.getName().contains(tempFile.getFileName().toString()));

            // Verify that the properties have been read correctly
            Map<String, String> props = cs.getProperties();
            assertEquals("Exactly two properties should be present", 2, props.size());
            assertEquals("Value for key 'alpha' must match", "one", cs.getValue("alpha"));
            assertEquals("Value for key 'beta' must match", "two", cs.getValue("beta"));
        } finally {
            // Clean up the temporary file irrespective of test outcome
            Files.deleteIfExists(tempFile);
        }
    }
}

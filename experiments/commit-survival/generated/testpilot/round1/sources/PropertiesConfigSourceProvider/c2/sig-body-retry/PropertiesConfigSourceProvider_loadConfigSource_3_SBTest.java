package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_loadConfigSource_3_SBTest {

    // Expose the protected method as public for testing
    private static class TestProvider extends PropertiesConfigSourceProvider {
        public TestProvider() {
            // The constructor of PropertiesConfigSourceProvider requires a base path,
            // a ClassLoader and a flag indicating whether to scan for resources.
            // For the purpose of this test we can pass dummy values.
            super("", Thread.currentThread().getContextClassLoader(), false);
        }

        @Override
        public ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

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
        int expectedOrdinal = 123;

        // Use the test provider to call the protected method
        TestProvider provider = new TestProvider();
        ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

        // Verify the returned ConfigSource
        assertNotNull("ConfigSource should not be null", configSource);
        assertTrue("ConfigSource should be a PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);
        assertEquals("Ordinal should be preserved", expectedOrdinal, configSource.getOrdinal());

        // Verify that properties are correctly loaded
        assertEquals("bar", configSource.getValue("foo"));
        assertEquals("world", configSource.getValue("hello"));
    }
}

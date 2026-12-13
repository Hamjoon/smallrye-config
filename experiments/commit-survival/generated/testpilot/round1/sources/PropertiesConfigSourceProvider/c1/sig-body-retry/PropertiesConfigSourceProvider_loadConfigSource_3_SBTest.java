package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_loadConfigSource_3_SBTest {

    /**
     * Subclass that exposes the protected {@code loadConfigSource} method as a public one
     * so that it can be invoked from the test.
     *
     * The {@link PropertiesConfigSourceProvider} class does not have a no‑arg constructor.
     * It requires a location, a {@link ClassLoader} and a flag indicating whether the
     * location is optional. For the purpose of this test we can pass {@code null}
     * for the location, the current thread's context class loader and {@code false}
     * for the optional flag – none of these values are used by the {@code loadConfigSource}
     * method we are exercising.
     */
    private static class TestProvider extends PropertiesConfigSourceProvider {
        TestProvider() {
            super(null, Thread.currentThread().getContextClassLoader(), false);
        }

        public ConfigSource load(URL url, int ordinal) throws IOException {
            return super.loadConfigSource(url, ordinal);
        }
    }

    @Test
    public void testLoadConfigSource() throws Exception {
        // 1. Create a temporary properties file with a known key/value pair.
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myValue\n");
        }

        // 2. Obtain the URL of the temporary file.
        URL url = tempFile.toURI().toURL();

        // 3. Use the test provider to load a ConfigSource from that URL.
        int expectedOrdinal = 123;
        TestProvider provider = new TestProvider();
        ConfigSource configSource = provider.load(url, expectedOrdinal);

        // 4. Verify that the returned ConfigSource is a PropertiesConfigSource.
        assertNotNull("ConfigSource should not be null", configSource);
        assertTrue("ConfigSource should be an instance of PropertiesConfigSource",
                configSource instanceof PropertiesConfigSource);

        // 5. Verify that the ordinal is correctly set.
        assertEquals("Ordinal should match the supplied value", expectedOrdinal, configSource.getOrdinal());

        // 6. Verify that the property defined in the file is accessible.
        assertEquals("Property value should be read from the file", "myValue", configSource.getValue("my.key"));

        // 7. Verify that the ConfigSource reports the correct property names set.
        assertTrue("ConfigSource should contain the defined key",
                configSource.getPropertyNames().contains("my.key"));
    }
}

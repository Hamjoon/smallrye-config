package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests the {@code DotEnvConfigSourceProvider#loadConfigSource(URL, int)} method.
 */
public class DotEnvConfigSourceProvider_loadConfigSource_2_SBTest {

    @Test
    public void testLoadConfigSource() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Create a temporary .env‑style file
        File tempFile = File.createTempFile("test", ".env");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=value\n");
            writer.write("another-key=123\n");
        }

        URL url = tempFile.toURI().toURL();
        int ordinal = 123;

        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // ----- act -----------------------------------------------------------
        ConfigSource configSource = provider.loadConfigSource(url, ordinal);

        // ----- assert --------------------------------------------------------
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should be preserved", ordinal, configSource.getOrdinal());

        Map<String, String> props = configSource.getProperties();
        assertNotNull("Properties map should not be null", props);
        assertEquals("Exactly two properties should be loaded", 2, props.size());

        // Keys are transformed: non‑alphanumeric characters become underscores
        assertEquals("value", props.get("my_key"));
        assertEquals("123", props.get("another_key"));
        assertNull("Original key with dot should not be present", props.get("my.key"));
        assertNull("Original key with hyphen should not be present", props.get("another-key"));

        // The name must contain the source URL as defined in the overridden getName()
        String name = configSource.getName();
        assertThat("ConfigSource name should contain the source URL",
                name, Matchers.containsString("[source=" + url + "]"));
    }
}

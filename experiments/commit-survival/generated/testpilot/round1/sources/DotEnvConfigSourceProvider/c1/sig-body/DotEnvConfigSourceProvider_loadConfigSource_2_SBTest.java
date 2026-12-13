package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_loadConfigSource_2_SBTest {

    /**
     * Tests that {@link DotEnvConfigSourceProvider#loadConfigSource(URL, int)} correctly:
     * <ul>
     *   <li>reads a simple .env file</li>
     *   <li>replaces non‑alphanumeric characters in keys with underscores</li>
     *   <li>preserves the supplied ordinal</li>
     *   <li>exposes a name that contains the source URL</li>
     * </ul>
     */
    @Test
    public void testLoadConfigSource() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary .env file with a few entries
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("dotenv-test", ".env");
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(tempFile))) {
            writer.println("my.key=val1");
            writer.println("another-key=val2");
            writer.println("normal=val3");
        }

        URL url = tempFile.toUri().toURL();

        // -----------------------------------------------------------------
        // 2. Sub‑class the provider to expose the protected method as public
        // -----------------------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider() {
            @Override
            public ConfigSource loadConfigSource(URL u, int ordinal) throws IOException {
                return super.loadConfigSource(u, ordinal);
            }
        };

        int expectedOrdinal = 123;
        ConfigSource configSource = provider.loadConfigSource(url, expectedOrdinal);

        // -----------------------------------------------------------------
        // 3. Verify the returned ConfigSource
        // -----------------------------------------------------------------
        assertNotNull("ConfigSource should not be null", configSource);
        assertEquals("Ordinal should be preserved", expectedOrdinal, configSource.getOrdinal());

        // Name must contain the URL string
        assertThat("ConfigSource name should contain the source URL",
                configSource.getName(), containsString(url.toString()));

        // -----------------------------------------------------------------
        // 4. Verify key transformation and values
        // -----------------------------------------------------------------
        Map<String, String> props = configSource.getProperties();

        // Original keys with non‑alphanumeric characters must be transformed
        assertThat("Transformed key 'my_key' should be present", props, hasKey("my_key"));
        assertEquals("val1", props.get("my_key"));

        assertThat("Transformed key 'another_key' should be present", props, hasKey("another_key"));
        assertEquals("val2", props.get("another_key"));

        // Keys without special characters stay unchanged
        assertThat("Key 'normal' should be present unchanged", props, hasKey("normal"));
        assertEquals("val3", props.get("normal"));

        // Original keys should not be present
        assertThat("Original key 'my.key' should not be present", props, not(hasKey("my.key")));
        assertThat("Original key 'another-key' should not be present", props, not(hasKey("another-key")));

        // -----------------------------------------------------------------
        // 5. Clean up temporary file
        // -----------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}

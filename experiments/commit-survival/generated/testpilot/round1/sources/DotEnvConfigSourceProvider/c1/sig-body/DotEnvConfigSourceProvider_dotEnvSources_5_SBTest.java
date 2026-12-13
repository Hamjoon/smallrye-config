package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_dotEnvSources_5_SBTest {

    @Test
    public void testDotEnvSources() throws IOException {
        // Create a temporary .env file with a known property
        File tempEnv = File.createTempFile("test", ".env");
        tempEnv.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempEnv)) {
            writer.write("FOO=bar\n");
            writer.write("BAZ=qux\n");
        }

        // Invoke the method under test
        List<ConfigSource> sources = DotEnvConfigSourceProvider.dotEnvSources(
                tempEnv.getAbsolutePath(),
                Thread.currentThread().getContextClassLoader());

        // Verify that a ConfigSource was produced
        assertNotNull("Returned list must not be null", sources);
        assertFalse("Returned list must contain at least one ConfigSource", sources.isEmpty());

        // The provider creates a single ConfigSource for the given file
        ConfigSource envSource = sources.get(0);
        assertEquals("FOO property must be read correctly", "bar", envSource.getValue("FOO"));
        assertEquals("BAZ property must be read correctly", "qux", envSource.getValue("BAZ"));

        // The name of the ConfigSource should contain the file name (helps to ensure the right source is used)
        assertTrue("ConfigSource name should contain the file name",
                envSource.getName().contains(tempEnv.getName()));
    }
}

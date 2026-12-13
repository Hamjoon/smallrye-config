package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getConfigSources_3_SBUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a temporary .env file with a couple of key/value pairs
        // -----------------------------------------------------------------
        Path tempEnv = Files.createTempFile("dotenv-test", ".env");
        tempEnv.toFile().deleteOnExit();
        Files.writeString(tempEnv,
                "FOO=bar\n" +
                "BAZ=qux\n");

        // ---------------------------------------------------------------
        // 2️⃣  Initialise the provider with the *absolute* location of the file
        // ---------------------------------------------------------------
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider(tempEnv.toString());

        // ---------------------------------------------------------------
        // 3️⃣  Ask the provider for its ConfigSources using the current loader
        // ---------------------------------------------------------------
        List<ConfigSource> sources = provider.getConfigSources(Thread.currentThread().getContextClassLoader());

        // ---------------------------------------------------------------
        // 4️⃣  Verify the result
        // ---------------------------------------------------------------
        assertNotNull("The returned list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be produced", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("The property FOO should be read correctly", "bar", cs.getValue("FOO"));
        assertEquals("The property BAZ should be read correctly", "qux", cs.getValue("BAZ"));
        // The implementation uses an ordinal of 295 (see source comment)
        assertEquals("The ConfigSource ordinal must be 295", 295, cs.getOrdinal());
    }
}

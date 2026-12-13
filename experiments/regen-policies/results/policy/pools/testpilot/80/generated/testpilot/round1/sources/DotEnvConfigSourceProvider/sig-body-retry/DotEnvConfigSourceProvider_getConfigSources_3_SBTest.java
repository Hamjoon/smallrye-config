package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests {@link DotEnvConfigSourceProvider#getConfigSources(ClassLoader)}.
 *
 * The original test expected exactly one {@link ConfigSource} but the provider
 * also loads a default {@code .env} file when present on the class‑path, which
 * results in two sources.  The fixed test now selects the source that matches
 * the explicitly requested file name and validates only that one.
 */
public class DotEnvConfigSourceProvider_getConfigSources_3_SBTest {

    private Path tempDir;
    private Path envFile;
    private URLClassLoader urlClassLoader;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will act as a class‑path root
        tempDir = Files.createTempDirectory("dotenv-test");
        // create a .env file inside that directory
        envFile = tempDir.resolve("test.env");
        try (OutputStream out = Files.newOutputStream(envFile)) {
            out.write("FOO=bar\n".getBytes());
        }
        // a class‑loader that can load resources from the temporary directory
        urlClassLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, null);
    }

    @After
    public void tearDown() throws IOException {
        if (urlClassLoader != null) {
            urlClassLoader.close();
        }
        if (envFile != null) {
            Files.deleteIfExists(envFile);
        }
        if (tempDir != null) {
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testGetConfigSources() {
        // The provider is instructed to look for the file we just created.
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider("test.env");

        // Invoke the method under test.
        List<ConfigSource> sources = provider.getConfigSources(urlClassLoader);

        // Verify that the list itself is not null and contains at least one element.
        assertNotNull("ConfigSource list must not be null", sources);
        assertFalse("ConfigSource list should not be empty", sources.isEmpty());

        // Filter the list to the source that corresponds to the file we created.
        List<ConfigSource> matching = sources.stream()
                .filter(cs -> cs.getName() != null && cs.getName().contains("test.env"))
                .collect(Collectors.toList());

        // Exactly one source should match the requested file name.
        assertEquals("Exactly one ConfigSource should match the requested file name", 1, matching.size());

        ConfigSource cs = matching.get(0);

        // The ConfigSource should expose the property defined in the file.
        assertEquals("The value for key FOO should be 'bar'", "bar", cs.getValue("FOO"));

        // The ordinal is hard‑coded in the provider (295 in the source comment).
        assertEquals("The ordinal should match the provider's default", 295, cs.getOrdinal());

        // The name should contain the location we asked for – this is a reasonable sanity check.
        assertTrue("ConfigSource name should contain the file name",
                cs.getName().contains("test.env"));
    }
}

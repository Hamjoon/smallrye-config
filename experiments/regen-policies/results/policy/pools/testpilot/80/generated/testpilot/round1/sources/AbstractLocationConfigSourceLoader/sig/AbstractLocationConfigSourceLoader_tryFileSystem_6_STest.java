package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryFileSystem(URI, int)}.
 */
public class AbstractLocationConfigSourceLoader_tryFileSystem_6_STest {

    /**
     * Subclass that exposes the protected {@code tryFileSystem} method for testing.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(URI uri) {
            // Not used in this test.
            return null;
        }

        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        TestLoader loader = new TestLoader();

        // -------------------------------------------------
        // 1. Positive case – a real file on the file system
        // -------------------------------------------------
        Path tempFile = Files.createTempFile("config", ".properties");
        try {
            // write a simple property so the ConfigSource can read it
            Files.write(tempFile, "my.key=myValue".getBytes());

            URI fileUri = tempFile.toUri();
            int fileOrdinal = 123;

            List<ConfigSource> fileSources = loader.invokeTryFileSystem(fileUri, fileOrdinal);
            assertNotNull("Result list must not be null", fileSources);
            assertThat("Exactly one ConfigSource should be created for the file", fileSources, Matchers.hasSize(1));

            ConfigSource cs = fileSources.get(0);
            assertEquals("Ordinal must be the one supplied to tryFileSystem", fileOrdinal, cs.getOrdinal());
            assertEquals("ConfigSource must expose the property written to the file", "myValue", cs.getValue("my.key"));
        } finally {
            Files.deleteIfExists(tempFile);
        }

        // -------------------------------------------------
        // 2. Negative case – a non‑file URI (e.g., http)
        // -------------------------------------------------
        URI httpUri = URI.create("http://example.com");
        int httpOrdinal = 456;

        List<ConfigSource> httpSources = loader.invokeTryFileSystem(httpUri, httpOrdinal);
        assertNotNull("Result list must not be null for non‑file URIs", httpSources);
        assertTrue("Result list must be empty for a non‑file URI", httpSources.isEmpty());
    }
}

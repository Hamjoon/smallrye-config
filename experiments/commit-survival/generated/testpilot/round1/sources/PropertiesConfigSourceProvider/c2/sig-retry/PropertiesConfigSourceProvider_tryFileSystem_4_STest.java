package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_tryFileSystem_4_STest {

    /**
     * Subclass that makes the protected {@code tryFileSystem} method accessible for testing.
     * The superclass {@link PropertiesConfigSourceProvider} does not have a no‑arg constructor,
     * so we provide the required arguments (empty location, the current thread's context
     * class loader and {@code false} for the optional flag).
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        TestableProvider() {
            super("", Thread.currentThread().getContextClassLoader(), false);
        }

        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    @Test
    public void testTryFileSystem() throws IOException {
        // Create a temporary properties file with a known key/value pair
        Path tempFile = Files.createTempFile("test", ".properties");
        try {
            Files.write(tempFile, "my.key=myValue".getBytes());

            // Build the URI that points to the temporary file
            URI fileUri = tempFile.toUri();

            // Use a distinct ordinal to verify that it is propagated to the ConfigSource
            int expectedOrdinal = 1234;

            // Invoke the protected method via the testable subclass
            TestableProvider provider = new TestableProvider();
            List<ConfigSource> sources = provider.invokeTryFileSystem(fileUri, expectedOrdinal);

            // Verify that a single ConfigSource is returned
            assertNotNull("Resulting list must not be null", sources);
            assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

            ConfigSource cs = sources.get(0);

            // Verify that the ConfigSource contains the expected property
            assertEquals("Property value must match the file content", "myValue", cs.getValue("my.key"));

            // Verify that the ordinal supplied to tryFileSystem is used by the ConfigSource
            assertEquals("Ordinal must be propagated to the ConfigSource", expectedOrdinal, cs.getOrdinal());

            // The name of the ConfigSource should contain the file path (implementation detail, but useful sanity check)
            assertTrue("ConfigSource name should contain the file name",
                    cs.getName().contains(tempFile.getFileName().toString()));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}

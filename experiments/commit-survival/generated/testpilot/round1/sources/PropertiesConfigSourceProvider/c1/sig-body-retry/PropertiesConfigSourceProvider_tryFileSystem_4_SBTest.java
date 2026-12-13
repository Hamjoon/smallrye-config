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

public class PropertiesConfigSourceProvider_tryFileSystem_4_SBTest {

    /**
     * Tests the protected {@code tryFileSystem(URI, int)} method of {@link PropertiesConfigSourceProvider}.
     * <p>
     * The test creates a temporary properties file, invokes the method with {@code includeFileSystem}
     * enabled and verifies that a {@link ConfigSource} is returned containing the expected property.
     * It then repeats the call with {@code includeFileSystem} disabled and verifies that an empty
     * list is returned.
     * </p>
     */
    @Test
    public void testTryFileSystem() throws IOException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary properties file on the real file system
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("test", ".properties");
        try {
            Files.writeString(tempFile, "my.prop=hello\nanother=world");
            URI fileUri = tempFile.toUri();

            // -----------------------------------------------------------------
            // 2. Provider with includeFileSystem = true – should delegate to super
            // -----------------------------------------------------------------
            TestProvider providerWithFs = new TestProvider(true);
            List<ConfigSource> resultWithFs = providerWithFs.invokeTryFileSystem(fileUri, 123);
            assertNotNull("Result list must not be null", resultWithFs);
            assertFalse("Result list must contain at least one ConfigSource", resultWithFs.isEmpty());

            ConfigSource cs = resultWithFs.get(0);
            assertEquals("Ordinal must be the one supplied", 123, cs.getOrdinal());
            assertEquals("Property value must be read from file", "hello", cs.getValue("my.prop"));
            assertEquals("Second property must be read as well", "world", cs.getValue("another"));

            // -----------------------------------------------------------------
            // 3. Provider with includeFileSystem = false – should return empty list
            // -----------------------------------------------------------------
            TestProvider providerWithoutFs = new TestProvider(false);
            List<ConfigSource> resultWithoutFs = providerWithoutFs.invokeTryFileSystem(fileUri, 456);
            assertNotNull("Result list must not be null even when disabled", resultWithoutFs);
            assertTrue("Result list must be empty when includeFileSystem is false", resultWithoutFs.isEmpty());
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Subclass of {@link PropertiesConfigSourceProvider} that exposes the protected
     * {@code tryFileSystem} method for testing and allows configuring the
     * {@code includeFileSystem} flag via constructor.
     */
    private static class TestProvider extends PropertiesConfigSourceProvider {
        TestProvider(boolean includeFileSystem) {
            // The superclass constructor requires a name, a ClassLoader and the includeFileSystem flag.
            // We can safely pass an empty name and the current thread's context ClassLoader.
            super("", Thread.currentThread().getContextClassLoader(), includeFileSystem);
        }

        List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            // Calls the protected method in the superclass.
            return super.tryFileSystem(uri, ordinal);
        }
    }
}

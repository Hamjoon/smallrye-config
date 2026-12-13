package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.net.URI;
import java.util.List;

/**
 * Tests the protected {@code tryFileSystem(URI, int)} method of {@link PropertiesConfigSourceProvider}.
 * The test creates a temporary properties file on the file‑system, invokes the method via a
 * public wrapper in a subclass, and verifies that a {@link ConfigSource} is returned with the
 * expected property value and ordinal.
 */
public class PropertiesConfigSourceProvider_tryFileSystem_4_SBTest {

    /**
     * Subclass exposing the protected {@code tryFileSystem} method for testing.
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        public List<ConfigSource> invokeTryFileSystem(URI uri, int ordinal) {
            return super.tryFileSystem(uri, ordinal);
        }
    }

    @Test
    public void testTryFileSystem() throws Exception {
        // 1. Create a temporary properties file
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("my.key=myvalue\n");
        }

        // 2. Build the URI pointing to the file
        URI fileUri = tempFile.toURI();

        // 3. Instantiate the testable provider and invoke the protected method
        TestableProvider provider = new TestableProvider();
        int testOrdinal = 123;
        List<ConfigSource> sources = provider.invokeTryFileSystem(fileUri, testOrdinal);

        // 4. Verify that exactly one ConfigSource is returned
        assertNotNull("Resulting list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

        ConfigSource cs = sources.get(0);
        // 5. Verify the property value is correctly read
        assertEquals("Property value must match the file content", "myvalue", cs.getValue("my.key"));
        // 6. Verify the ordinal is set as supplied
        assertEquals("Ordinal must be the one passed to tryFileSystem", testOrdinal, cs.getOrdinal());
        // 7. Verify the name contains the file path (implementation detail, but useful sanity check)
        assertTrue("ConfigSource name should contain the file name",
                cs.getName().contains(tempFile.getName()));
    }
}

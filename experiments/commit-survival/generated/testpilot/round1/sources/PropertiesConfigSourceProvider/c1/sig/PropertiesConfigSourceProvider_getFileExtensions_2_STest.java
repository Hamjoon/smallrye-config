package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getFileExtensions_2_STest {

    /**
     * Subclass that makes the protected {@code getFileExtensions()} method visible for testing.
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        String[] exposeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestableProvider provider = new TestableProvider();

        String[] extensions = provider.exposeGetFileExtensions();

        // The method must never return {@code null}
        assertNotNull("File extensions array should not be null", extensions);

        // The current implementation returns exactly one extension: "properties"
        assertEquals("There should be exactly one file extension", 1, extensions.length);
        assertEquals("The file extension should be \"properties\"", "properties", extensions[0]);
    }
}

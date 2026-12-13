package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getFileExtensions_2_SBTest {

    /**
     * Subclass that exposes the protected {@code getFileExtensions()} method for testing.
     * The superclass {@link PropertiesConfigSourceProvider} does not have a no‑arg constructor,
     * so we provide the required arguments (null name, null class loader, and {@code false}
     * for the optional flag) to the super‑constructor.
     */
    private static class TestProvider extends PropertiesConfigSourceProvider {
        TestProvider() {
            super(null, null, false);
        }

        String[] exposeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestProvider provider = new TestProvider();
        String[] extensions = provider.exposeGetFileExtensions();

        // The contract of the method is to return exactly one element: "properties"
        assertNotNull("Returned array should not be null", extensions);
        assertEquals("Array should contain exactly one element", 1, extensions.length);
        assertEquals("The only supported extension should be \"properties\"", "properties", extensions[0]);
    }
}

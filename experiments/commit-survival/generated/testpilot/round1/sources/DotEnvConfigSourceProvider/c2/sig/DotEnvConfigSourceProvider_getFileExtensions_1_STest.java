package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    // Subclass to expose the protected method for testing
    private static class TestProvider extends DotEnvConfigSourceProvider {
        public String[] getFileExtensionsPublic() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestProvider provider = new TestProvider();
        String[] extensions = provider.getFileExtensionsPublic();

        // Verify the result is not null
        assertNotNull("The returned extensions array should not be null", extensions);
        // Verify the expected number of extensions
        assertEquals("There should be exactly one file extension", 1, extensions.length);
        // Verify the actual extension value
        assertEquals("The file extension should be \".env\"", ".env", extensions[0]);
    }
}

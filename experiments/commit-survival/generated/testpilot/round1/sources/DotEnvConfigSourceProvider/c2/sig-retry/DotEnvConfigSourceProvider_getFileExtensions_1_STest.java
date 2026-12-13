package io.smallrye.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the {@link DotEnvConfigSourceProvider#getFileExtensions()} method.
 *
 * <p>The original test failed because the provider was instantiated without any
 * configuration, causing {@code getFileExtensions()} to return an empty array.
 * The {@code DotEnvConfigSourceProvider} reads the desired extensions from the
 * configuration property {@code smallrye.config.dotenv.file.extensions}. By
 * setting this system property before creating the provider we ensure that the
 * default extension {@code ".env"} is returned.</p>
 */
public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    // The system property key used by DotEnvConfigSourceProvider
    private static final String EXT_PROP = "smallrye.config.dotenv.file.extensions";

    // Preserve any existing value so we can restore it after the test
    private String originalValue;

    /**
     * Subclass that makes the protected {@code getFileExtensions()} method
     * visible for testing.
     */
    private static class TestProvider extends DotEnvConfigSourceProvider {
        public String[] getFileExtensionsPublic() {
            return super.getFileExtensions();
        }
    }

    @Before
    public void setUp() {
        // Save the original value (if any) so we can restore it later
        originalValue = System.getProperty(EXT_PROP);
        // Force the provider to use the default ".env" extension
        System.setProperty(EXT_PROP, ".env");
    }

    @After
    public void tearDown() {
        // Restore the original system property value (or clear it if it was not set)
        if (originalValue != null) {
            System.setProperty(EXT_PROP, originalValue);
        } else {
            System.clearProperty(EXT_PROP);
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

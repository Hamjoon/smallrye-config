package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link DotEnvConfigSourceProvider#getFileExtensions()}.
 */
public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    /**
     * Subclass that makes the protected {@code getFileExtensions()} method visible for testing.
     */
    private static class TestableDotEnvConfigSourceProvider extends DotEnvConfigSourceProvider {
        public String[] exposeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestableDotEnvConfigSourceProvider provider = new TestableDotEnvConfigSourceProvider();

        // Invoke the protected method via the public wrapper
        String[] extensions = provider.exposeGetFileExtensions();

        // Basic sanity checks
        assertNotNull("The returned array must not be null", extensions);
        assertEquals("The array should be empty", 0, extensions.length);

        // Hamcrest style assertion for readability
        assertThat("Array should be empty", extensions, arrayWithSize(0));
    }
}

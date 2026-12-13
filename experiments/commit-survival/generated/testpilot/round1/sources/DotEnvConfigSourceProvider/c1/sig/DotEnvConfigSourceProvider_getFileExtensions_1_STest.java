package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        assertEquals("The array should contain exactly one element", 1, extensions.length);
        assertEquals("The expected file extension is \"env\"", "env", extensions[0]);

        // Hamcrest style assertion for readability
        assertThat("Array should contain only \"env\"", extensions, Matchers.arrayContaining("env"));
    }
}

package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertiesConfigSourceProvider#getFileExtensions()}.
 */
public class PropertiesConfigSourceProvider_getFileExtensions_2_STest {

    /**
     * Subclass that makes the protected {@code getFileExtensions()} method visible for testing.
     * Provides a constructor that matches the superclass requirements.
     */
    private static class TestableProvider extends PropertiesConfigSourceProvider {
        TestableProvider() {
            // The superclass constructor requires (String name, ClassLoader classLoader, boolean optional)
            // For the purpose of this test we can safely pass nulls and false.
            super(null, null, false);
        }

        public String[] exposeFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestableProvider provider = new TestableProvider();
        String[] extensions = provider.exposeFileExtensions();

        // The method should never return null
        assertNotNull("File extensions array must not be null", extensions);

        // The expected extensions for the properties provider are exactly one: "properties"
        assertThat("File extensions should contain only \"properties\"",
                extensions, Matchers.arrayContaining("properties"));
    }
}

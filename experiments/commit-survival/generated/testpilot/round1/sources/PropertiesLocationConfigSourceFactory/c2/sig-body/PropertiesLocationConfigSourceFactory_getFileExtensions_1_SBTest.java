package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() {
        // Arrange: create the factory instance
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act: retrieve the file extensions
        String[] extensions = factory.getFileExtensions();

        // Assert: verify the result is as expected
        assertNotNull("The returned array should not be null", extensions);
        assertArrayEquals("The factory should return exactly one extension: \"properties\"",
                new String[] { "properties" }, extensions);
        // Additional Hamcrest check for readability
        assertThat(extensions, Matchers.arrayContaining("properties"));
    }
}

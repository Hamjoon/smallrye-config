package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act
        String[] extensions = factory.getFileExtensions();

        // Assert
        assertNotNull("The returned array should not be null", extensions);
        assertEquals("The array should contain exactly one element", 1, extensions.length);
        assertEquals("The sole element should be \"properties\"", "properties", extensions[0]);

        // Additionally verify using Hamcrest matcher for clarity
        assertThat("Array should contain only \"properties\"",
                extensions, Matchers.arrayContaining("properties"));
    }
}

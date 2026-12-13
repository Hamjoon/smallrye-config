package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act
        String[] extensions = factory.getFileExtensions();

        // Assert
        assertNotNull("The returned array must not be null", extensions);
        assertThat("The array should contain at least one element", extensions.length, greaterThan(0));
        // The factory is expected to support the standard .properties extension
        assertThat("The extensions should contain \"properties\"", extensions, hasItemInArray("properties"));
        // Ensure there are no null entries
        for (String ext : extensions) {
            assertNotNull("Extension entries must not be null", ext);
        }
    }
}

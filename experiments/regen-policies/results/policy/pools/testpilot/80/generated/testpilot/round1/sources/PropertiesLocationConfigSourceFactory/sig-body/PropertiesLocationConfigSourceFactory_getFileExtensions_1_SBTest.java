package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act
        String[] extensions = factory.getFileExtensions();

        // Assert
        assertNotNull("The returned array should not be null", extensions);
        assertArrayEquals("The factory should report only the 'properties' extension",
                new String[] { "properties" }, extensions);
    }
}

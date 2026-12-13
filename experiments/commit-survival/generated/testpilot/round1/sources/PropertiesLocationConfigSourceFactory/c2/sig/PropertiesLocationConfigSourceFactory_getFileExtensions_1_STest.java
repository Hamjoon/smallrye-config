package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act
        String[] extensions = factory.getFileExtensions();

        // Assert
        assertNotNull("The returned array must not be null", extensions);
        assertTrue("The returned array must contain at least one element", extensions.length > 0);
        // The SmallRye implementation must support the standard 'properties' extension.
        assertThat("The extensions should include 'properties'",
                Arrays.asList(extensions), Matchers.hasItem("properties"));
    }
}

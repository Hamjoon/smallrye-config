package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertiesLocationConfigSourceFactory_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // Act
        String[] extensions = factory.getFileExtensions();

        // Assert
        assertNotNull("The returned array must not be null", extensions);
        // The expected extensions are the ones supported by SmallRye Config for property files.
        // The order is not guaranteed, so we use an order‑agnostic matcher.
        assertThat("The extensions array should contain the expected values",
                extensions,
                Matchers.arrayContainingInAnyOrder("properties", "conf", "yaml", "yml"));
    }
}

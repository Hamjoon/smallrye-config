package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DotEnvConfigSourceProvider_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Act
        String[] extensions = provider.getFileExtensions();

        // Assert
        assertNotNull("The returned array must not be null", extensions);
        assertThat("The array should contain at least one element", extensions.length, Matchers.greaterThan(0));

        for (int i = 0; i < extensions.length; i++) {
            String ext = extensions[i];
            assertNotNull("Extension at index " + i + " must not be null", ext);
            assertThat("Extension at index " + i + " must not be empty", ext, Matchers.not(Matchers.isEmptyOrNullString()));
        }
    }
}

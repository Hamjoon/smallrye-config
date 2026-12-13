package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code getFileExtensions()} method of {@link DotEnvConfigSourceProvider}.
 */
public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() throws Exception {
        // Arrange: create an instance of the class under test
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Act: use reflection to invoke the protected method
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        String[] extensions = (String[]) method.invoke(provider);

        // Assert: the result should not be null, contain at least one element,
        // and the expected default extension "env" must be present.
        assertNotNull("The extensions array must not be null", extensions);
        assertTrue("The extensions array must contain at least one element", extensions.length > 0);
        assertThat("The extensions array should contain \"env\"",
                extensions, Matchers.arrayContainingInAnyOrder("env"));
    }
}

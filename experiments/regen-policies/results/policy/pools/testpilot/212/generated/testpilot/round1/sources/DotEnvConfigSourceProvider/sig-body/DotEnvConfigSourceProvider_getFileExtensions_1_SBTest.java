package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class DotEnvConfigSourceProvider_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() throws Exception {
        // Arrange: create an instance of the class under test
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Act: invoke the protected getFileExtensions() method via reflection
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        String[] extensions = (String[]) method.invoke(provider);

        // Assert: verify the returned array matches the expected implementation
        assertNotNull("The returned array should not be null", extensions);
        assertEquals("The array should contain exactly one element", 1, extensions.length);
        assertEquals("The sole element should be the empty string", "", extensions[0]);
    }
}

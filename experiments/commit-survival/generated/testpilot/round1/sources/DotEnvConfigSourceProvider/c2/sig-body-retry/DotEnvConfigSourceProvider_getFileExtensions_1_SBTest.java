package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

public class DotEnvConfigSourceProvider_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() throws Exception {
        // Create an instance of the provider
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Access the protected getFileExtensions() method via reflection
        Method method = DotEnvConfigSourceProvider.class.getDeclaredMethod("getFileExtensions");
        method.setAccessible(true);
        String[] extensions = (String[]) method.invoke(provider);

        // Basic sanity checks
        assertNotNull("The returned extensions array should not be null", extensions);
        assertTrue("The returned extensions array should contain at least one element", extensions.length > 0);

        // For a .env file the "extension" is an empty string (the file has no suffix)
        // Verify that the array contains exactly one element and that element is the empty string
        assertEquals("The extensions array should contain exactly one element", 1, extensions.length);
        assertEquals("The only supported extension for .env files is the empty string", "", extensions[0]);

        // Additionally, ensure the empty string is indeed present in the collection view
        assertTrue("The extensions collection should contain the empty string",
                Arrays.asList(extensions).contains(""));
    }
}

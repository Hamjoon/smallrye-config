package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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

        // Verify that the array contains a non‑empty string (the typical ".env" extension)
        assertThat("Extensions should contain a non‑empty string",
                Arrays.asList(extensions), Matchers.hasItem(Matchers.not(Matchers.isEmptyOrNullString())));
    }
}

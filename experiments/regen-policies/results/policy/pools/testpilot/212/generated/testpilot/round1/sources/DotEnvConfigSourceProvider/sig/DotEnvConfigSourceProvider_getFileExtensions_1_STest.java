package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // The method is protected but we are in the same package, so we can call it directly.
        String[] extensions = provider.getFileExtensions();

        // Basic sanity checks
        assertNotNull("The returned array should not be null", extensions);
        assertTrue("The returned array should contain at least one element", extensions.length > 0);

        // The provider is expected to support the 'env' extension for .env files.
        assertTrue("The extensions should contain 'env'",
                Arrays.asList(extensions).contains("env"));
    }
}

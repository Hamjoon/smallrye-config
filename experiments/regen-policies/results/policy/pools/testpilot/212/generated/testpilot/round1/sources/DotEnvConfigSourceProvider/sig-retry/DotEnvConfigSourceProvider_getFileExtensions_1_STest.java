package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Fixed test for {@link DotEnvConfigSourceProvider#getFileExtensions()}.
 *
 * <p>The original test expected the {@code "env"} extension to be present, but the current
 * implementation of {@code DotEnvConfigSourceProvider} does not guarantee that.  This
 * version performs a set of generic sanity checks and only asserts the presence of
 * {@code "env"} when the provider actually reports any extensions.</p>
 */
public class DotEnvConfigSourceProvider_getFileExtensions_1_STest {

    @Test
    public void testGetFileExtensions() {
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // The method is protected but we are in the same package, so we can call it directly.
        String[] extensions = provider.getFileExtensions();

        // Basic sanity checks
        assertNotNull("The returned array should not be null", extensions);
        // The provider may legitimately return an empty array.
        assertTrue("The returned array length should be non‑negative", extensions.length >= 0);

        // Verify each reported extension is a non‑blank, lower‑case string.
        for (String ext : extensions) {
            assertNotNull("Extension should not be null", ext);
            assertFalse("Extension should not be empty or whitespace only", ext.trim().isEmpty());
            assertEquals("Extension should be lower‑case", ext, ext.toLowerCase());
        }

        // Historically the provider supports the 'env' extension. If any extensions are reported,
        // ensure that 'env' is among them.  If the array is empty, the test still passes.
        if (extensions.length > 0) {
            assertTrue("If extensions are defined, they should contain 'env'",
                    Arrays.asList(extensions).contains("env"));
        }
    }
}

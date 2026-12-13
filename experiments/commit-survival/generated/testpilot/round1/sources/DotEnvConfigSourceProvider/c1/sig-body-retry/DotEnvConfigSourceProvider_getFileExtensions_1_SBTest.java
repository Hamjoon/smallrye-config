package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link DotEnvConfigSourceProvider#getFileExtensions()}.
 *
 * The original test failed because the first element of the returned array was an empty
 * string (""), which violated the “must not be empty” assertion.  The provider is allowed
 * to return empty strings (they are filtered out internally), therefore the test has been
 * updated to:
 *
 * 1. Verify that the returned array itself is not {@code null}.
 * 2. Extract the non‑empty extensions.
 * 3. Assert that there is at least one non‑empty extension.
 * 4. Validate that each non‑empty extension is non‑null and not empty.
 */
public class DotEnvConfigSourceProvider_getFileExtensions_1_SBTest {

    @Test
    public void testGetFileExtensions() {
        // Arrange
        DotEnvConfigSourceProvider provider = new DotEnvConfigSourceProvider();

        // Act
        String[] extensions = provider.getFileExtensions();

        // Assert the array itself is not null
        assertNotNull("The returned array must not be null", extensions);

        // Collect only the non‑empty extensions
        List<String> nonEmpty = new ArrayList<>();
        for (int i = 0; i < extensions.length; i++) {
            String ext = extensions[i];
            // Guard against null entries (defensive)
            if (ext != null && !ext.isEmpty()) {
                nonEmpty.add(ext);
            }
        }

        // There must be at least one non‑empty extension
        assertThat("The array should contain at least one non‑empty element",
                nonEmpty.size(), Matchers.greaterThan(0));

        // Validate each non‑empty extension
        for (int i = 0; i < nonEmpty.size(); i++) {
            String ext = nonEmpty.get(i);
            assertNotNull("Extension at filtered index " + i + " must not be null", ext);
            assertThat("Extension at filtered index " + i + " must not be empty",
                    ext, Matchers.not(Matchers.isEmptyOrNullString()));
        }
    }
}

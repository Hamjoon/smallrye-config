package io.smallrye.config;

import io.smallrye.config.DotEnvConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DotEnvConfigSourceProvider_getFileExtensions_1_SBTest {

    /**
     * A concrete subclass that supplies a dummy implementation of the abstract
     * {@code getConfigSources} method and exposes the protected {@code getFileExtensions}
     * method for testing.
     */
    private static class TestProvider extends DotEnvConfigSourceProvider {
        @Override
        public List<ConfigSource> getConfigSources(ClassLoader classLoader) {
            // The actual config‑source logic is irrelevant for this test.
            return Collections.emptyList();
        }

        /** Exposes the protected method so the test can invoke it directly. */
        public String[] exposeGetFileExtensions() {
            return super.getFileExtensions();
        }
    }

    @Test
    public void testGetFileExtensions() {
        TestProvider provider = new TestProvider();
        String[] extensions = provider.exposeGetFileExtensions();

        // The method should never return {@code null}
        assertThat("File extensions array must not be null", extensions, is(notNullValue()));

        // The array should contain at least one element (the provider expects at least one extension)
        assertThat("File extensions array must contain at least one element", extensions.length, greaterThanOrEqualTo(1));

        // Every element should be a non‑null string (empty strings are allowed by the current implementation)
        for (String ext : extensions) {
            assertThat("Extension must not be null", ext, is(notNullValue()));
            // If you want to enforce non‑empty strings in the future, replace the line below with a stricter check.
            assertThat("Extension must be a string (may be empty)", ext, instanceOf(String.class));
        }
    }
}

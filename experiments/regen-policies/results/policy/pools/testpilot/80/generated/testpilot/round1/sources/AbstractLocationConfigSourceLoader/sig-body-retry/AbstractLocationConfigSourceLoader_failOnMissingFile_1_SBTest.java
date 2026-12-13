package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertFalse;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that simply returns an empty list of {@link ConfigSource}s.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            // No config sources are loaded for this test.
            return Collections.emptyList();
        }

        /**
         * Exposes the protected {@code failOnMissingFile()} method for testing.
         *
         * @return the value returned by {@code super.failOnMissingFile()}
         */
        public boolean publicFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        TestLoader loader = new TestLoader();
        // The default implementation of failOnMissingFile() returns false.
        assertFalse("failOnMissingFile() should return false by default", loader.publicFailOnMissingFile());
    }
}

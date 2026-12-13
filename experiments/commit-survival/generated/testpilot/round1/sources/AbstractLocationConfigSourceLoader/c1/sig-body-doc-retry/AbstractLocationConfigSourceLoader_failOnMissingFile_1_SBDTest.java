package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBDTest {

    // Minimal concrete subclass required to instantiate the abstract loader.
    static class MinimalLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ClassLoader classLoader, List<String> locations) {
            // No actual loading needed for this test.
            return Collections.emptyList();
        }
    }

    // Subclass that overrides failOnMissingFile() to return true.
    static class OverridingLoader extends MinimalLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // Default implementation should return false.
        MinimalLoader defaultLoader = new MinimalLoader();
        assertFalse("Default failOnMissingFile() should be false", defaultLoader.failOnMissingFile());

        // Overridden implementation should return true.
        OverridingLoader overriddenLoader = new OverridingLoader();
        assertTrue("Overridden failOnMissingFile() should be true", overriddenLoader.failOnMissingFile());
    }
}

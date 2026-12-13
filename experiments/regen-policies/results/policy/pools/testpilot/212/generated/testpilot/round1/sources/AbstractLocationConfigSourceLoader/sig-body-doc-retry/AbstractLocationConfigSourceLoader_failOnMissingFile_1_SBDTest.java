package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#failOnMissingFile()}.
 */
public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBDTest {

    /**
     * Verifies the default implementation returns {@code false} and that a subclass can
     * override the value to {@code true}.
     */
    @Test
    public void testFailOnMissingFile() {
        // Default behaviour – no override, should be false
        DefaultLoader defaultLoader = new DefaultLoader();
        assertFalse("The default failOnMissingFile() should return false", defaultLoader.isFailOnMissingFile());

        // Overridden behaviour – should return true
        OverrideLoader overrideLoader = new OverrideLoader();
        assertTrue("The overridden failOnMissingFile() should return true", overrideLoader.isFailOnMissingFile());
    }

    /**
     * Minimal concrete loader that does not override {@code failOnMissingFile()}.
     */
    static class DefaultLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String getFileExtension() {
            return "dummy";
        }

        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }

        /** Exposes the protected method for testing. */
        public boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Minimal concrete loader that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class OverrideLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String getFileExtension() {
            return "dummy";
        }

        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }

        /** Exposes the overridden protected method for testing. */
        public boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }
    }
}

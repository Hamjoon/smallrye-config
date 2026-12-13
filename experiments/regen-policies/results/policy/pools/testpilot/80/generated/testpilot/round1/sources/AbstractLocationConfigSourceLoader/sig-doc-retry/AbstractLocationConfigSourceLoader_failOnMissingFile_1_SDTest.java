package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SDTest {

    /**
     * Concrete subclass that implements the abstract contract of {@link AbstractLocationConfigSourceLoader}
     * and exposes the protected {@code failOnMissingFile()} method for testing.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected String getFileExtension() {
            return "test";
        }

        @Override
        protected Iterable<ConfigSource> getConfigSources(URL url) {
            // No actual config sources are needed for this test.
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not needed for this test – return null.
            return null;
        }

        /** Exposes the protected method for the test. */
        boolean isFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class OverrideFailLoader extends TestLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // Default implementation should return {@code false}
        TestLoader defaultLoader = new TestLoader();
        assertFalse("The default failOnMissingFile() should be false", defaultLoader.isFailOnMissingFile());

        // When overridden, it should return {@code true}
        OverrideFailLoader overriddenLoader = new OverrideFailLoader();
        assertTrue("The overridden failOnMissingFile() should be true", overriddenLoader.isFailOnMissingFile());
    }
}

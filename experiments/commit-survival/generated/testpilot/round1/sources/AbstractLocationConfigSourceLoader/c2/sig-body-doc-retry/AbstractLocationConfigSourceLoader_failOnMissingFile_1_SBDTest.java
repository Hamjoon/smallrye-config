package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code failOnMissingFile()} method.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected void loadConfigSources(ConfigSourceContext context) {
            // No‑op – we are not interested in loading any config sources for this test.
        }

        /** Exposes the protected method for testing. */
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class TrueLoader extends TestLoader {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // Default implementation should return false.
        TestLoader defaultLoader = new TestLoader();
        assertFalse("Default failOnMissingFile() should be false", defaultLoader.isFailOnMissingFile());

        // Overridden implementation should return true.
        TrueLoader overriddenLoader = new TrueLoader();
        assertTrue("Overridden failOnMissingFile() should be true", overriddenLoader.isFailOnMissingFile());
    }
}

package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_STest {

    /**
     * Tests the {@code failOnMissingFile()} method. The method should return {@code false}
     * when the configuration property {@code smallrye.config.fail-on-missing-location}
     * is not set, and {@code true} when the property is set to {@code true}.
     */
    @Test
    public void testFailOnMissingFile() {
        // Ensure the property is not set – default should be false
        System.clearProperty("smallrye.config.fail-on-missing-location");
        TestLoader loader = new TestLoader();

        assertFalse("failOnMissingFile() should be false when the property is absent",
                loader.publicFailOnMissingFile());

        // Set the property to true – method should now return true
        System.setProperty("smallrye.config.fail-on-missing-location", "true");
        assertTrue("failOnMissingFile() should be true when the property is set to true",
                loader.publicFailOnMissingFile());

        // Clean up
        System.clearProperty("smallrye.config.fail-on-missing-location");
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceLoader}
     * that exposes the protected {@code failOnMissingFile()} method via a public wrapper.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            // Not needed for this test
            return null;
        }

        /** Exposes the protected method for testing purposes. */
        public boolean publicFailOnMissingFile() {
            return failOnMissingFile();
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code failOnMissingFile()} method
     * for verification.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public List<ConfigSource> loadConfigSources(ClassLoader classLoader) {
            // No actual config sources are needed for this test.
            return Collections.emptyList();
        }

        /** Required abstract method – not used in this test. */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Return {@code null} because the test does not need a real ConfigSource.
            return null;
        }

        /** Public wrapper to invoke the protected method under test. */
        boolean isFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        TestLoader loader = new TestLoader();

        // By default the loader should *not* fail on a missing file.
        assertFalse("failOnMissingFile() should return false when no explicit configuration is provided",
                loader.isFailOnMissingFile());
    }
}

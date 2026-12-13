package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 * The method is {@code protected}, so we expose it via a concrete subclass.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_SBTest {

    /**
     * Concrete subclass that simply forwards the protected {@code failOnMissingFile()}
     * method through a public wrapper. All other abstract members are given minimal
     * stub implementations because they are irrelevant for this test.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(String location, SmallRyeConfig config) {
            // Stub implementation – not used in this test.
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Stub implementation – not used in this test.
            return null;
        }

        /**
         * Public wrapper that calls the protected method we want to test.
         */
        public boolean callFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        TestFactory factory = new TestFactory();
        // The default implementation of failOnMissingFile() should return true.
        assertTrue("failOnMissingFile() must return true", factory.callFailOnMissingFile());
    }
}

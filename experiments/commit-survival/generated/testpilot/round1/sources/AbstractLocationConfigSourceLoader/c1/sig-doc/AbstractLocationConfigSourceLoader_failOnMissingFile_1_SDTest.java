package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_failOnMissingFile_1_SDTest {

    /**
     * Simple concrete subclass that exposes the protected {@code failOnMissingFile()} method.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        public Iterable<ConfigSource> loadConfigSources(ConfigSourceContext context) {
            // No actual config sources are needed for this test.
            return Collections.emptyList();
        }

        boolean callFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        final String PROP = "smallrye.config.fail-on-missing-file";
        String original = System.getProperty(PROP);
        try {
            // 1. Default behaviour – property not set → should be false
            System.clearProperty(PROP);
            TestLoader loaderDefault = new TestLoader();
            assertFalse("When the property is not set, failOnMissingFile() must return false",
                    loaderDefault.callFailOnMissingFile());

            // 2. Property set to true → should return true
            System.setProperty(PROP, "true");
            TestLoader loaderTrue = new TestLoader();
            assertTrue("When the property is set to true, failOnMissingFile() must return true",
                    loaderTrue.callFailOnMissingFile());

            // 3. Property set to false → should return false
            System.setProperty(PROP, "false");
            TestLoader loaderFalse = new TestLoader();
            assertFalse("When the property is set to false, failOnMissingFile() must return false",
                    loaderFalse.callFailOnMissingFile());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(PROP, original);
            } else {
                System.clearProperty(PROP);
            }
        }
    }
}

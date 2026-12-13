package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 * The method is {@code protected}, but because this test resides in the same package it can be
 * accessed directly. An anonymous concrete subclass is created to provide implementations for the
 * abstract methods required by {@link AbstractLocationConfigSourceFactory}.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_SBTest {

    @Test
    public void testFailOnMissingFile() {
        // Create a concrete instance of the abstract class with dummy implementations
        AbstractLocationConfigSourceFactory factory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected ConfigSource getConfigSource(URL url) {
                // Not needed for this test
                return null;
            }

            @Override
            protected String getConfigSourceName() {
                return "test";
            }

            @Override
            protected int getOrdinal() {
                return 0;
            }
        };

        // Invoke the method under test
        boolean result = factory.failOnMissingFile();

        // Verify the expected behaviour (the default is to fail on missing files)
        assertTrue("failOnMissingFile() should return true", result);
    }
}

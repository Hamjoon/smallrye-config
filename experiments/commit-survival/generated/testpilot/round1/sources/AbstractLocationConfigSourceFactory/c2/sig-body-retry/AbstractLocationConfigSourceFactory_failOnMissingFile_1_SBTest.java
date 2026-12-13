package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 * The method is {@code protected}, but because this test resides in the same package it can be
 * accessed directly. A concrete subclass is created that overrides the method to return {@code true},
 * mirroring the behaviour described in the comment above.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_SBTest {

    /**
     * Concrete implementation of {@link AbstractLocationConfigSourceFactory} that overrides
     * {@code failOnMissingFile()} to return {@code true}. The abstract {@code getConfigSources}
     * method is implemented with a no‑op stub returning an empty iterable.
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        @Override
        protected boolean failOnMissingFile() {
            return true;
        }

        @Override
        protected Iterable<ConfigSource> getConfigSources(String location, int ordinal) {
            // No configuration sources are needed for this test.
            return Collections.emptyList();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        TestFactory factory = new TestFactory();
        // The overridden method should return true.
        assertTrue("failOnMissingFile() should return true", factory.failOnMissingFile());
    }
}

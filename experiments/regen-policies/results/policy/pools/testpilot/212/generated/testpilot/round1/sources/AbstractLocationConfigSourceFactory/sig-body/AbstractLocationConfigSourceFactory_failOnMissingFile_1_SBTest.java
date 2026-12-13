package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 * The method is protected, but because this test resides in the same package it can be
 * accessed directly. A Mockito mock with {@code CALLS_REAL_METHODS} is used so that the
 * concrete implementation of {@code failOnMissingFile()} is exercised without needing to
 * provide implementations for any abstract members of the class.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_SBTest {

    @Test
    public void testFailOnMissingFile() {
        // Create a mock that calls real methods for concrete implementations.
        AbstractLocationConfigSourceFactory factory =
                Mockito.mock(AbstractLocationConfigSourceFactory.class, Mockito.CALLS_REAL_METHODS);

        // The method is expected to always return true according to the source code.
        assertTrue("failOnMissingFile() should return true", factory.failOnMissingFile());
    }
}

package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code failOnMissingFile()} method of {@link AbstractLocationConfigSourceFactory}.
 * The method is {@code protected}, but because this test resides in the same package it can be
 * accessed directly. A mock of the abstract class is created with {@code CALLS_REAL_METHODS}
 * so that the real implementation of {@code failOnMissingFile()} is exercised while the
 * abstract methods are stubbed.
 */
public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_SBTest {

    @Test
    public void testFailOnMissingFile() {
        // Create a mock that calls real methods for non‑abstract members
        AbstractLocationConfigSourceFactory factory =
                Mockito.mock(AbstractLocationConfigSourceFactory.class, Mockito.CALLS_REAL_METHODS);

        // Stub the abstract methods required for instantiation
        Mockito.when(factory.getLocation(Mockito.anyString())).thenReturn(null);
        Mockito.when(factory.getConfigSourceName()).thenReturn("test");
        Mockito.when(factory.getOrdinal()).thenReturn(0);

        // Invoke the method under test
        boolean result = factory.failOnMissingFile();

        // Verify the expected behaviour
        assertTrue("failOnMissingFile() should return true", result);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getClassBytes()}.
 * The method delegates to {@code ConfigMappingGenerator.generate(this)} which
 * expects a valid {@code @ConfigMapping} interface. By providing a plain mock
 * we force the generator to fail and verify that the method correctly wraps
 * the thrown exception in the runtime exception produced by
 * {@code ConfigMessages.msg.couldNotGenerateMapping}.
 */
public class ConfigMappingInterface_getClassBytes_12_SBTest {

    @Test
    public void testGetClassBytes() {
        // Create a mock that calls real default methods.
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        try {
            // This should trigger the generation logic which will fail for the mock.
            mockMapping.getClassBytes();
            fail("Expected a RuntimeException because the mock is not a valid @ConfigMapping interface");
        } catch (RuntimeException e) {
            // The exception should be the one produced by ConfigMessages.msg.couldNotGenerateMapping(...)
            // Verify that it has a non‑null cause (the original generation failure).
            assertNotNull("The wrapped exception should have a cause", e.getCause());
        }
    }
}

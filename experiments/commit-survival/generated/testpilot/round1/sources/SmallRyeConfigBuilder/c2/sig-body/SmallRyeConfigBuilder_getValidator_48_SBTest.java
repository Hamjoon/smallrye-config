package io.smallrye.config;

import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getValidator()}.
 */
public class SmallRyeConfigBuilder_getValidator_48_SBTest {

    @Test
    public void testGetValidator() {
        // Create a mock ConfigValidator that will be returned by discoverValidator()
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);

        // Subclass SmallRyeConfigBuilder to control the discovery behaviour
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder() {
            @Override
            protected boolean isAddDiscoveredValidator() {
                // Force the builder to think it should discover a validator
                return true;
            }

            @Override
            protected ConfigValidator discoverValidator() {
                // Return the mock validator instead of performing real discovery
                return mockValidator;
            }
        };

        // First call should trigger discovery and return the mock validator
        ConfigValidator first = builder.getValidator();
        assertSame("First call should return the discovered validator", mockValidator, first);

        // Subsequent calls must return the same instance (cached) and must not invoke discovery again
        ConfigValidator second = builder.getValidator();
        assertSame("Subsequent call should return the cached validator", first, second);
    }
}

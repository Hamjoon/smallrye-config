package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getValidator()}.
 */
public class SmallRyeConfigBuilder_getValidator_48_SBTest {

    @Test
    public void testGetValidator() {
        // -----------------------------------------------------------------
        // Scenario 1: the builder is configured to add a discovered validator.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithValidator = new SmallRyeConfigBuilder() {
            @Override
            protected boolean isAddDiscoveredValidator() {
                return true;
            }

            @Override
            protected ConfigValidator discoverValidator() {
                // Return a mock validator so we can verify the returned instance.
                return Mockito.mock(ConfigValidator.class);
            }
        };

        // First call should trigger discoverValidator() and return a non‑null validator.
        SmallRyeConfigBuilder.ConfigValidator validator1 = builderWithValidator.getValidator();
        assertNotNull("Validator should be discovered and not null", validator1);

        // Subsequent calls must return the same instance (cached).
        SmallRyeConfigBuilder.ConfigValidator validator2 = builderWithValidator.getValidator();
        assertSame("Validator should be cached and identical on subsequent calls", validator1, validator2);

        // -----------------------------------------------------------------
        // Scenario 2: the builder is NOT configured to add a discovered validator.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithoutValidator = new SmallRyeConfigBuilder() {
            @Override
            protected boolean isAddDiscoveredValidator() {
                return false;
            }
        };

        // When discovery is disabled, getValidator() should return null.
        assertNull("Validator should be null when discovery is disabled",
                builderWithoutValidator.getValidator());
    }
}

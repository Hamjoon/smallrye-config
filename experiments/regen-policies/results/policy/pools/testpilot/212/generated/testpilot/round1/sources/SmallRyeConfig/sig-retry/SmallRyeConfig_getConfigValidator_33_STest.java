package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#getConfigValidator()}.
 */
public class SmallRyeConfig_getConfigValidator_33_STest {

    @Test
    public void testGetConfigValidator() {
        // 1. When no validator is added the method must return {@code null}
        SmallRyeConfig configWithoutValidator = new SmallRyeConfigBuilder()
                .addDefaultSources()          // any source, not relevant for this test
                .build();
        assertNull("ConfigValidator should be null when none is configured",
                configWithoutValidator.getConfigValidator());

        // 2. When a validator is added the same instance must be returned
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        SmallRyeConfig configWithValidator = new SmallRyeConfigBuilder()
                .withValidator(mockValidator) // correct builder method
                .build();

        assertSame("ConfigValidator should be the instance that was added to the builder",
                mockValidator, configWithValidator.getConfigValidator());
    }
}

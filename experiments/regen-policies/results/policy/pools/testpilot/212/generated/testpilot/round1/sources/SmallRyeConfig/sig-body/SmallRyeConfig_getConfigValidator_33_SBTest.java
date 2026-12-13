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
public class SmallRyeConfig_getConfigValidator_33_SBTest {

    @Test
    public void testGetConfigValidator() {
        // Arrange: create a mock ConfigValidator and build a SmallRyeConfig with it
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withValidator(mockValidator)
                .build();

        // Act: retrieve the validator from the config
        ConfigValidator returnedValidator = config.getConfigValidator();

        // Assert: the returned validator is the same instance that was supplied to the builder
        assertSame("The ConfigValidator returned by getConfigValidator() should be the one supplied to the builder",
                mockValidator, returnedValidator);
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValidator;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withValidator_39_STest {

    @Test
    public void testWithValidator() {
        // Arrange: create a builder and a mock validator
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = mock(ConfigValidator.class);

        // Act: register the validator and build the config
        builder.withValidator(validator);
        Config config = builder.build(); // SmallRyeConfig implements Config

        // Assert: the validator's validate method must have been invoked exactly once
        verify(validator, times(1)).validate(config);
        assertNotNull("Config should not be null after building", config);
    }
}

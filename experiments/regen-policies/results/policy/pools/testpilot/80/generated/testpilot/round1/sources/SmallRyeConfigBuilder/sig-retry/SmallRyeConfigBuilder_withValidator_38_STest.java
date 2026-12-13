package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

public class SmallRyeConfigBuilder_withValidator_38_STest {

    @Test
    public void testWithValidator() {
        // Arrange: create a mock validator
        ConfigValidator validator = mock(ConfigValidator.class);

        // Act: build a config with the validator attached
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withValidator(validator);
        SmallRyeConfig config = builder.build();

        // Assert: the validator's validate method was invoked exactly once with the built config
        verify(validator, times(1)).validate(any(Config.class));
        // No other interactions should have occurred
        verifyNoMoreInteractions(validator);

        // Additionally, ensure that the resulting config is not null (basic sanity check)
        assertNotNull("Config should be built successfully", config);
    }
}

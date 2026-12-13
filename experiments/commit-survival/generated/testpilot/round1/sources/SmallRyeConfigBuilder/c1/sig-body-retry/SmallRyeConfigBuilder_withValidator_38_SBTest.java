package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidator(ConfigValidator)}.
 */
public class SmallRyeConfigBuilder_withValidator_38_SBTest {

    @Test
    public void testWithValidator() {
        // Arrange: create a mock validator
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);

        // Act: configure the builder with the validator
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withValidator(mockValidator);

        // Assert: the method is fluent
        assertSame("withValidator should return the same builder instance", builder, returned);

        // Build a config instance – the default builder supplies system properties and env vars,
        // which is sufficient for this test.
        Config config = builder.build(); // SmallRyeConfig implements Config

        // Verify: the validator's validate method was invoked exactly once with the built config
        Mockito.verify(mockValidator, Mockito.times(1)).validate(config);
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_withValidator_38_SBTest {

    @Test
    public void testWithValidator() {
        // Arrange: create a builder and a mock validator
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);

        // Act: register the validator and build the config
        SmallRyeConfigBuilder returned = builder.withValidator(validator);
        assertSame("withValidator should return the same builder instance", builder, returned);

        SmallRyeConfig config = builder.build();

        // Assert: the validator's validate method was invoked exactly once with the built config
        // The ConfigValidator.validate method expects a Config, so we cast the SmallRyeConfig
        // to the appropriate type to make the verification compile.
        Mockito.verify(validator, Mockito.times(1)).validate((io.smallrye.config.Config) config);
    }
}

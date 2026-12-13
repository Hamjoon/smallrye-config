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
        // Arrange: create a mock validator
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);

        // Act: set the validator on the builder and build the config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withValidator(validator);
        // Verify that the builder returns itself for chaining
        assertSame("withValidator should return the same builder instance", builder, returned);

        SmallRyeConfig config = builder.build();

        // Assert: the validator's validate method was invoked exactly once with the built config
        Mockito.verify(validator, Mockito.times(1)).validate(config);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(validator);
    }
}

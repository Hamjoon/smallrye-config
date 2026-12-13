package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withValidator_38_STest {

    @Test
    public void testWithValidator() {
        // Arrange: create a mock validator
        ConfigValidator validator = mock(ConfigValidator.class);

        // Act: create a builder, register the validator and build the config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify that the builder returns itself (fluent API)
        assertSame("withValidator should return the same builder instance", builder, builder.withValidator(validator));

        SmallRyeConfig config = builder.build();

        // Assert: the validator's validate method was invoked exactly once with the built config
        // The ConfigValidator.validate method expects a Config, not a SmallRyeConfig,
        // so we verify using a matcher for the Config type.
        verify(validator, times(1)).validate(any(Config.class));
        verifyNoMoreInteractions(validator);
    }
}

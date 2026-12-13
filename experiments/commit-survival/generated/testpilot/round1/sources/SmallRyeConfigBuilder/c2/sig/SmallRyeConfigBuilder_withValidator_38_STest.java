package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_withValidator_38_STest {

    @Test
    public void testWithValidator() {
        // -----------------------------------------------------------------
        // 1. Successful validation – the validator should be invoked exactly once
        // -----------------------------------------------------------------
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withValidator(validator);
        SmallRyeConfig config = builder.build();

        // Verify that the validator was called with the built config
        Mockito.verify(validator, Mockito.times(1)).validate(config);

        // -----------------------------------------------------------------
        // 2. Validation failure – the builder must propagate the exception
        // -----------------------------------------------------------------
        ConfigValidator failingValidator = Mockito.mock(ConfigValidator.class);
        ConfigValidationException expected = new ConfigValidationException("validation failed");
        Mockito.doThrow(expected).when(failingValidator).validate(Mockito.any());

        SmallRyeConfigBuilder failingBuilder = new SmallRyeConfigBuilder()
                .withValidator(failingValidator);
        try {
            failingBuilder.build();
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The same exception instance should be propagated
            assertSame(expected, e);
        }

        // Verify that the failing validator was indeed invoked
        Mockito.verify(failingValidator, Mockito.times(1)).validate(Mockito.any());
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.Config;               // the MP Config interface
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SmallRyeConfigBuilder#withValidator(ConfigValidator)}.
 *
 * <p>The original test failed because the {@code ConfigValidator} API expects a
 * {@link Config} (the MicroProfile Config API) rather than {@code SmallRyeConfig},
 * and {@link ConfigValidationException} requires an array of {@code Problem}
 * objects, not a simple {@code String}.</p>
 */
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
        // Create a Problem instance required by ConfigValidationException
        ConfigValidationException expected = new ConfigValidationException(
                new ConfigValidationException.Problem("validation failed"));
        // Make the mock throw the exception when validate(..) is called
        Mockito.doThrow(expected).when(failingValidator).validate(Mockito.any(Config.class));

        SmallRyeConfigBuilder failingBuilder = new SmallRyeConfigBuilder()
                .withValidator(failingValidator);
        try {
            failingBuilder.build();
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The same exception instance should be propagated
            assertSame(expected, e);
        }

        // Verify that the failing validator was indeed invoked once
        Mockito.verify(failingValidator, Mockito.times(1)).validate(Mockito.any(Config.class));
    }
}

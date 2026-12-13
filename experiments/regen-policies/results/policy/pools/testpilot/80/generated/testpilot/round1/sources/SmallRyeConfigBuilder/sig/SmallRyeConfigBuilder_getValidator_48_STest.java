package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getValidator()}.
 */
public class SmallRyeConfigBuilder_getValidator_48_STest {

    @Test
    public void testGetValidator() {
        // Create a builder with the default configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default validator must never be null (the builder always supplies a NOOP validator)
        assertNotNull("Default validator should not be null", builder.getValidator());

        // Replace the validator with a mock and verify that the getter returns the same instance
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);

        assertSame("Validator returned by getValidator() should be the one set via withValidator()",
                mockValidator, builder.getValidator());
    }
}

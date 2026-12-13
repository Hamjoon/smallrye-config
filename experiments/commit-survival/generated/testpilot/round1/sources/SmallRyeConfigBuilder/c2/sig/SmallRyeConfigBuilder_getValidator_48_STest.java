package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getValidator_48_STest {

    @Test
    public void testGetValidator() {
        // Create a fresh builder – it should have no validator by default
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertNull("Validator should be null before any is set", builder.getValidator());

        // Create a mock validator and register it with the builder
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);

        // The builder should now return the same validator instance
        assertSame("Builder should return the validator that was set", mockValidator, builder.getValidator());
    }
}

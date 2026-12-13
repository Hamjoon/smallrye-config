package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getValidator_49_STest {

    @Test
    public void testGetValidator() {
        // Create a fresh builder – by default no validator should be configured.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertNull("Validator should be null before any configuration", builder.getValidator());

        // Add a mock validator and verify that getValidator returns the same instance.
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);
        ConfigValidator retrieved = builder.getValidator();

        assertSame("Builder should return the validator that was set", mockValidator, retrieved);
    }
}

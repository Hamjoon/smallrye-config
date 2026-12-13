package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getValidator_49_STest {

    @Test
    public void testGetValidator() {
        // Create a fresh builder – by default a validator is already present.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigValidator defaultValidator = builder.getValidator();
        assertNotNull("Validator should not be null by default", defaultValidator);
        // The default validator is typically an anonymous implementation of ConfigValidator.
        assertTrue("Default validator should be an instance of ConfigValidator",
                defaultValidator instanceof ConfigValidator);

        // Add a mock validator and verify that getValidator returns the same instance.
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);
        ConfigValidator retrieved = builder.getValidator();

        assertSame("Builder should return the validator that was set", mockValidator, retrieved);
    }
}

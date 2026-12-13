package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_getValidator_48_STest {

    @Test
    public void testGetValidator() {
        // Create a new builder – no validator should be present initially
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThat("Validator should be null before any is set", builder.getValidator(),
                Matchers.nullValue());

        // Install a mock validator
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);

        // The builder must now return the same validator instance
        assertThat("Validator should be the one that was set", builder.getValidator(),
                Matchers.sameInstance(mockValidator));
    }
}

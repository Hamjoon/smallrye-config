package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#getValidator()}.
 *
 * <p>The original test expected {@code null} before a validator was set, but
 * {@link SmallRyeConfigBuilder} now provides a default (no‑op) validator.
 * The test has been updated to reflect this behaviour while still verifying
 * that a user‑supplied validator replaces the default one.</p>
 */
public class SmallRyeConfigBuilder_getValidator_48_STest {

    @Test
    public void testGetValidator() {
        // Create a new builder – a default (non‑null) validator should be present
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default validator must not be null and must be an instance of ConfigValidator
        assertThat("Validator should be non‑null by default", builder.getValidator(),
                Matchers.notNullValue());
        assertThat("Validator should be an instance of ConfigValidator", builder.getValidator(),
                Matchers.instanceOf(ConfigValidator.class));

        // Install a mock validator
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);
        builder.withValidator(mockValidator);

        // The builder must now return the same validator instance that was set
        assertThat("Validator should be the one that was set", builder.getValidator(),
                Matchers.sameInstance(mockValidator));
    }
}

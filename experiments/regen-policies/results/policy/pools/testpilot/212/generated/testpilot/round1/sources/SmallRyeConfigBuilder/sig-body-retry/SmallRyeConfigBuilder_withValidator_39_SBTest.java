package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValidator;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidator(ConfigValidator)}.
 */
public class SmallRyeConfigBuilder_withValidator_39_SBTest {

    @Test
    public void testWithValidator() {
        // Arrange: create a builder and a mock validator
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = Mockito.mock(ConfigValidator.class);

        // Act: register the validator and build the config
        SmallRyeConfigBuilder returned = builder.withValidator(validator);
        assertSame("withValidator should return the same builder instance", builder, returned);
        Config config = builder.build(); // SmallRyeConfig implements Config

        // Assert: the validator's validate method was invoked exactly once with the built config
        Mockito.verify(validator, Mockito.times(1)).validate(config);
    }
}

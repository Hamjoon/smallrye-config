package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_38_SBDTest {

    @Test
    public void testWithValidateUnknown() {
        // Verify fluent API returns the same builder instance
        SmallRyeConfigBuilder fluentBuilder = new SmallRyeConfigBuilder();
        assertSame("withValidateUnknown should return the same builder instance",
                fluentBuilder, fluentBuilder.withValidateUnknown(true));

        // When validation is disabled, the built config must expose the property as false
        SmallRyeConfig configWhenDisabled = new SmallRyeConfigBuilder()
                .withValidateUnknown(false)
                .build();
        assertFalse("Validation should be disabled (false) when withValidateUnknown(false) is used",
                configWhenDisabled.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class));

        // When validation is enabled, the built config must expose the property as true
        SmallRyeConfig configWhenEnabled = new SmallRyeConfigBuilder()
                .withValidateUnknown(true)
                .build();
        assertTrue("Validation should be enabled (true) when withValidateUnknown(true) is used",
                configWhenEnabled.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class));
    }
}

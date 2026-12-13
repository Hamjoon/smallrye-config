package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_38_SBTest {

    @Test
    public void testWithValidateUnknown() {
        // Validate that setting the flag to true results in a true config value
        SmallRyeConfigBuilder builderTrue = new SmallRyeConfigBuilder();
        builderTrue.withValidateUnknown(true);
        SmallRyeConfig configTrue = builderTrue.build();
        Boolean valueTrue = configTrue.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class);
        assertNotNull("Config value should not be null when set to true", valueTrue);
        assertTrue("Validate unknown should be true when withValidateUnknown(true) is called", valueTrue);

        // Validate that setting the flag to false results in a false config value
        SmallRyeConfigBuilder builderFalse = new SmallRyeConfigBuilder();
        builderFalse.withValidateUnknown(false);
        SmallRyeConfig configFalse = builderFalse.build();
        Boolean valueFalse = configFalse.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class);
        assertNotNull("Config value should not be null when set to false", valueFalse);
        assertFalse("Validate unknown should be false when withValidateUnknown(false) is called", valueFalse);
    }
}

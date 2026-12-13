package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_34_SBTest {

    @Test
    public void testWithValidateUnknown() {
        // ----- validateUnknown = true -----
        SmallRyeConfigBuilder builderTrue = new SmallRyeConfigBuilder();
        builderTrue.withValidateUnknown(true);
        SmallRyeConfig configTrue = builderTrue.build();

        Boolean valueTrue = configTrue.getOptionalValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class).orElse(null);
        assertEquals("The config should contain the default value 'true' when validateUnknown is set to true",
                Boolean.TRUE, valueTrue);

        // ----- validateUnknown = false -----
        SmallRyeConfigBuilder builderFalse = new SmallRyeConfigBuilder();
        builderFalse.withValidateUnknown(false);
        SmallRyeConfig configFalse = builderFalse.build();

        Boolean valueFalse = configFalse.getOptionalValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class).orElse(null);
        assertEquals("The config should contain the default value 'false' when validateUnknown is set to false",
                Boolean.FALSE, valueFalse);
    }
}

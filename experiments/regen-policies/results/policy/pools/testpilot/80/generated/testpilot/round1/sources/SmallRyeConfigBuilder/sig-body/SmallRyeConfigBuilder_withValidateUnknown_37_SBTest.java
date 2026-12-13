package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_37_SBTest {

    @Test
    public void testWithValidateUnknown() {
        // ----- validateUnknown = true -----
        SmallRyeConfig configTrue = new SmallRyeConfigBuilder()
                .withValidateUnknown(true)
                .build();

        Boolean valueTrue = configTrue.getValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class);

        assertTrue("withValidateUnknown(true) should set the property to true", valueTrue);

        // ----- validateUnknown = false -----
        SmallRyeConfig configFalse = new SmallRyeConfigBuilder()
                .withValidateUnknown(false)
                .build();

        Boolean valueFalse = configFalse.getValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class);

        assertFalse("withValidateUnknown(false) should set the property to false", valueFalse);
    }
}

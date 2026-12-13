package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withValidateUnknown_34_SBTest {

    @Test
    public void testWithValidateUnknown() {
        // Create a builder and invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withValidateUnknown(true);

        // The method should be fluent – it must return the same builder instance
        assertSame("withValidateUnknown should return the same builder instance", builder, returned);

        // Build a config instance – the builder supplies a default value for the validation flag
        SmallRyeConfig config = builder.build();

        // Verify that the default value has been stored and can be read back as a Boolean
        Boolean flag = config.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class);
        assertNotNull("The validation flag should be present in the built config", flag);
        assertTrue("The validation flag should be true after withValidateUnknown(true)", flag);

        // Repeat the same steps for the false case to ensure the flag is correctly overridden
        SmallRyeConfigBuilder falseBuilder = new SmallRyeConfigBuilder();
        falseBuilder.withValidateUnknown(false);
        SmallRyeConfig falseConfig = falseBuilder.build();
        Boolean falseFlag = falseConfig.getValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class);
        assertNotNull("The validation flag should be present in the built config (false case)", falseFlag);
        assertFalse("The validation flag should be false after withValidateUnknown(false)", falseFlag);
    }
}

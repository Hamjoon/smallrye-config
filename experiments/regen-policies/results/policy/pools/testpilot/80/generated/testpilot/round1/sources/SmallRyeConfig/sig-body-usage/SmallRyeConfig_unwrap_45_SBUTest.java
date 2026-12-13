package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_45_SBUTest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // 1. Successful unwrap to Config.class (should return the same instance)
        io.smallrye.config.Config configAsConfig = config.unwrap(io.smallrye.config.Config.class);
        assertSame("Unwrapping to Config should return the same instance", config, configAsConfig);

        // 2. Successful unwrap to SmallRyeConfig.class (sub‑type of Config)
        SmallRyeConfig configAsSmallRye = config.unwrap(SmallRyeConfig.class);
        assertSame("Unwrapping to SmallRyeConfig should return the same instance", config, configAsSmallRye);

        // 3. Unwrap with an unsupported type should throw the expected exception
        try {
            config.unwrap(String.class);
            fail("Expected an exception when unwrapping to an unsupported type");
        } catch (RuntimeException e) {
            // The exact exception type is defined by ConfigMessages.msg.getTypeNotSupportedForUnwrapping
            // Verify that the message contains the class name we tried to unwrap
            String expectedFragment = String.class.getName();
            assertTrue("Exception message should mention the unsupported type",
                    e.getMessage().contains(expectedFragment));
        }
    }
}

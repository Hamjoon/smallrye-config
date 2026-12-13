package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigException;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_48_SBUTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder (no external sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Successful unwrapping to SmallRyeConfig.class should return the same instance
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) should return the same instance", config, unwrapped);

        // Successful unwrapping to the Config interface should also return the same instance
        // (Config is a super‑type of SmallRyeConfig)
        Config configInterface = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) should return the same instance", config, configInterface);

        // Unwrapping to an unsupported type must throw a ConfigException
        try {
            config.unwrap(String.class);
            fail("Expected ConfigException when unwrapping to an unsupported type");
        } catch (ConfigException expected) {
            // Verify that the exception message mentions the unsupported type
            assertTrue("Exception message should contain the unsupported type name",
                    expected.getMessage().contains(String.class.getName()));
        }
    }
}

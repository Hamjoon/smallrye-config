package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_45_SBTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder (no external configuration required)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Successful unwrapping: the Config interface is assignable from SmallRyeConfig
        Config unwrapped = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) should return the same instance", config, unwrapped);

        // 2. Unwrapping an unsupported type must throw the expected exception
        try {
            config.unwrap(String.class);
            fail("Expected an exception when unwrapping an unsupported type");
        } catch (RuntimeException e) {
            // The exact exception type is defined by ConfigMessages.msg.getTypeNotSupportedForUnwrapping
            // Verify that the message mentions the unsupported type
            assertTrue("Exception message should contain the unsupported type name",
                    e.getMessage().contains(String.class.getName()));
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_6_STest {

    @Test
    public void testReleaseConfig_nullConfig_throwsIllegalArgumentException() {
        SmallRyeConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        try {
            resolver.releaseConfig(null);
            fail("Expected IllegalArgumentException to be thrown when config is null");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message matches the one defined in ConfigMessages
            assertEquals(ConfigMessages.msgConfigIsNull(), e.getMessage());
        }
    }
}

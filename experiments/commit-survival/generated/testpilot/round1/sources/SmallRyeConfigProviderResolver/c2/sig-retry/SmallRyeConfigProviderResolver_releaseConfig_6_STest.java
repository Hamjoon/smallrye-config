package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_6_STest {

    @Test
    public void testReleaseConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // 1. Verify that passing a null Config throws the expected IllegalArgumentException
        try {
            // Cast null to Config to disambiguate the overloaded releaseConfig methods
            resolver.releaseConfig((Config) null);
            fail("Expected IllegalArgumentException when releasing a null Config");
        } catch (IllegalArgumentException e) {
            assertEquals(ConfigMessages.msg.configIsNull(), e.getMessage());
        }

        // 2. Obtain a Config instance, release it, and ensure a new instance is created afterwards
        Config firstConfig = resolver.getConfig(Thread.currentThread().getContextClassLoader());
        assertNotNull("First Config should not be null", firstConfig);

        // Release the obtained Config
        resolver.releaseConfig(firstConfig);

        // Request a Config again – it should be a different instance
        Config secondConfig = resolver.getConfig(Thread.currentThread().getContextClassLoader());
        assertNotNull("Second Config should not be null", secondConfig);
        assertNotSame("A new Config instance should be created after release", firstConfig, secondConfig);
    }
}

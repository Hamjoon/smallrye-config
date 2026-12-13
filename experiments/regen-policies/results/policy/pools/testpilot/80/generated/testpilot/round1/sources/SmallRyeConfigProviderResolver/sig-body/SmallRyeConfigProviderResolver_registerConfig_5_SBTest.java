package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#registerConfig(Config, ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_registerConfig_5_SBTest {

    @Test
    public void testRegisterConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();

        /* -------------------------------------------------
         * 1. Null config must cause a ConfigMessages.msg.configIsNull()
         * ------------------------------------------------- */
        try {
            resolver.registerConfig(null, cl);
            fail("Expected an exception when config is null");
        } catch (RuntimeException e) {
            // The exact type is defined by ConfigMessages; we compare the message.
            assertEquals(ConfigMessages.msg.configIsNull().getMessage(), e.getMessage());
        }

        /* -------------------------------------------------
         * 2. First registration for a given ClassLoader succeeds
         * ------------------------------------------------- */
        Config firstConfig = Mockito.mock(Config.class);
        // should not throw
        resolver.registerConfig(firstConfig, cl);

        /* -------------------------------------------------
         * 3. Registering a second config for the same ClassLoader must fail
         * ------------------------------------------------- */
        Config secondConfig = Mockito.mock(Config.class);
        try {
            resolver.registerConfig(secondConfig, cl);
            fail("Expected an exception when a config is already registered for the ClassLoader");
        } catch (RuntimeException e) {
            assertEquals(ConfigMessages.msg.configAlreadyRegistered().getMessage(), e.getMessage());
        }
    }
}

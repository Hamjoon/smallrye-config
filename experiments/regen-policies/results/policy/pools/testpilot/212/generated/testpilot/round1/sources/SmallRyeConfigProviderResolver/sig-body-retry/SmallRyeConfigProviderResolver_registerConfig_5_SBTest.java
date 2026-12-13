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

        // --------------------------------------------------------------------
        // 1. Register a non‑null Config – should succeed without exception.
        // --------------------------------------------------------------------
        Config config1 = Mockito.mock(Config.class);
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        resolver.registerConfig(config1, cl); // no exception expected

        // --------------------------------------------------------------------
        // 2. Register a null Config – should throw the "config is null" exception.
        // --------------------------------------------------------------------
        try {
            resolver.registerConfig(null, cl);
            fail("Expected ConfigException for null config");
        } catch (RuntimeException e) {
            // The provider uses ConfigMessages.msg.configIsNull() which returns a ConfigException.
            // We compare the message to be safe regardless of the concrete exception type.
            assertEquals(ConfigMessages.msg.configIsNull().getMessage(), e.getMessage());
        }

        // --------------------------------------------------------------------
        // 3. Register another Config for the same ClassLoader – should throw the
        //    "config already registered" exception.
        // --------------------------------------------------------------------
        Config config2 = Mockito.mock(Config.class);
        try {
            resolver.registerConfig(config2, cl);
            fail("Expected ConfigException for already registered config");
        } catch (RuntimeException e) {
            assertEquals(ConfigMessages.msg.configAlreadyRegistered().getMessage(), e.getMessage());
        }
    }
}

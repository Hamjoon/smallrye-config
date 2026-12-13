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
        Config firstConfig = Mockito.mock(Config.class);
        resolver.registerConfig(firstConfig, null); // default ClassLoader

        // --------------------------------------------------------------------
        // 2. Attempt to register a second Config for the same ClassLoader –
        //    should throw the "already registered" exception.
        // --------------------------------------------------------------------
        Config secondConfig = Mockito.mock(Config.class);
        String alreadyRegisteredMessage = ConfigMessages.msg.configAlreadyRegistered().getMessage();
        try {
            resolver.registerConfig(secondConfig, null);
            fail("Expected exception because a Config is already registered for this ClassLoader");
        } catch (RuntimeException e) {
            // The implementation throws the exact exception returned by ConfigMessages.
            assertEquals(alreadyRegisteredMessage, e.getMessage());
        }

        // --------------------------------------------------------------------
        // 3. Attempt to register a null Config – should throw the "config is null"
        //    exception.
        // --------------------------------------------------------------------
        String configIsNullMessage = ConfigMessages.msg.configIsNull().getMessage();
        try {
            resolver.registerConfig(null, null);
            fail("Expected exception because the supplied Config is null");
        } catch (RuntimeException e) {
            assertEquals(configIsNullMessage, e.getMessage());
        }
    }
}

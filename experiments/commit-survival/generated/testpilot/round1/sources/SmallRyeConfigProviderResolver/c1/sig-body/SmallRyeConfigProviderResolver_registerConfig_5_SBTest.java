package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#registerConfig(Config, ClassLoader)}.
 * The single test method covers:
 * <ul>
 *   <li>Null {@code Config} argument – expects a {@code ConfigMessages.msg.configIsNull()} exception.</li>
 *   <li>Successful registration of a config.</li>
 *   <li>Attempt to register a second config for the same {@code ClassLoader} – expects a {@code ConfigMessages.msg.configAlreadyRegistered()} exception.</li>
 * </ul>
 */
public class SmallRyeConfigProviderResolver_registerConfig_5_SBTest {

    @Test
    public void testRegisterConfig() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // -----------------------------------------------------------------
        // 1. Null Config should cause a ConfigMessages.msg.configIsNull() exception
        // -----------------------------------------------------------------
        try {
            resolver.registerConfig(null, null);
            fail("Expected an exception when registering a null Config");
        } catch (RuntimeException e) {
            // The exact type is provided by ConfigMessages.msg.configIsNull(),
            // but we only need to verify that an exception is thrown.
            assertNotNull("Exception message should not be null", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Successful registration of a Config instance
        // -----------------------------------------------------------------
        Config firstConfig = Mockito.mock(Config.class);
        // No exception should be thrown here
        resolver.registerConfig(firstConfig, null);

        // -----------------------------------------------------------------
        // 3. Registering another Config for the same ClassLoader must fail
        // -----------------------------------------------------------------
        Config secondConfig = Mockito.mock(Config.class);
        try {
            resolver.registerConfig(secondConfig, null);
            fail("Expected an exception when registering a second Config for the same ClassLoader");
        } catch (RuntimeException e) {
            // The exact type is provided by ConfigMessages.msg.configAlreadyRegistered(),
            // but we only need to verify that an exception is thrown.
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}

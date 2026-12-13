package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#registerConfig(Config, ClassLoader)}.
 */
public class SmallRyeConfigProviderResolver_registerConfig_5_STest {

    @Test
    public void testRegisterConfig() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        Config mockConfig = Mockito.mock(Config.class);
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // Act – register a config for the given class loader
        resolver.registerConfig(mockConfig, classLoader);

        // Assert – the same config instance can be retrieved
        Config retrieved = resolver.getConfig(classLoader);
        assertSame("The config returned by getConfig must be the one that was registered", mockConfig, retrieved);

        // Act & Assert – registering a null Config must fail with IllegalArgumentException
        try {
            resolver.registerConfig(null, classLoader);
            fail("registerConfig(null, …) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}

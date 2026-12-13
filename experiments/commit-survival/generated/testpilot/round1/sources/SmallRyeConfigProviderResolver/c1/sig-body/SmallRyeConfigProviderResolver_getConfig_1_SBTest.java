package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBTest {

    @Test
    public void testGetConfig() {
        // Arrange: create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Act: obtain the Config via the no‑arg method and via the ClassLoader overload
        Config configViaNoArg = resolver.getConfig();
        Config configViaClassLoader = resolver.getConfig(Thread.currentThread().getContextClassLoader());

        // Assert: both calls must return the same (non‑null) Config instance
        assertNotNull("Config returned by getConfig() must not be null", configViaNoArg);
        assertSame("getConfig() should delegate to getConfig(ClassLoader) and return the same instance",
                configViaNoArg, configViaClassLoader);
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SUTest {

    @Test
    public void testGetConfig() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader currentCl = Thread.currentThread().getContextClassLoader();

        // Act
        Config configFromCurrent = resolver.getConfig(currentCl);
        Config configFromCurrentAgain = resolver.getConfig(currentCl);
        Config configFromNull = resolver.getConfig(null); // should fall back to the current CL

        // Assert
        assertNotNull("Config returned for the current ClassLoader must not be null", configFromCurrent);
        assertSame("Subsequent calls with the same ClassLoader must return the same Config instance",
                configFromCurrent, configFromCurrentAgain);
        assertNotNull("Config returned for a null ClassLoader must not be null", configFromNull);
        assertSame("A null ClassLoader should resolve to the current ClassLoader and return the same Config",
                configFromCurrent, configFromNull);
    }
}

package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_1_SBUTest {

    @Test
    public void testGetConfig() {
        // Arrange: create a fresh resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Act: obtain the Config twice
        Config first = resolver.getConfig();
        Config second = resolver.getConfig();

        // Assert: the returned Config objects are not null
        assertNotNull("Config should not be null on first call", first);
        assertNotNull("Config should not be null on second call", second);

        // Assert: the resolver returns the same Config instance for the same class loader
        assertSame("Subsequent calls to getConfig() should return the same instance", first, second);

        // Assert: the object is of the expected type
        assertTrue("Returned object should implement Config", first instanceof Config);
    }
}

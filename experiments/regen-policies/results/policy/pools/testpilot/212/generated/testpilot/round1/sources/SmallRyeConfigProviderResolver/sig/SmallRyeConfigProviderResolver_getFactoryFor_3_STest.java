package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getFactoryFor_3_STest {

    @Test
    public void testGetFactoryFor() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        // Act – first call (non‑privileged)
        SmallRyeConfigFactory factory1 = resolver.getFactoryFor(classLoader, false);
        // Assert – factory must be created and not null
        assertNotNull("Factory should not be null on first call", factory1);

        // Act – second call with same arguments (non‑privileged)
        SmallRyeConfigFactory factory2 = resolver.getFactoryFor(classLoader, false);
        // Assert – the resolver should cache the factory per ClassLoader
        assertSame("Factory should be cached and identical on subsequent calls", factory1, factory2);

        // Act – call with privileged flag set to true
        SmallRyeConfigFactory factoryPrivileged = resolver.getFactoryFor(classLoader, true);
        // Assert – privileged and non‑privileged calls should return the same cached instance
        assertSame("Privileged call should return the same cached factory", factory1, factoryPrivileged);
    }
}

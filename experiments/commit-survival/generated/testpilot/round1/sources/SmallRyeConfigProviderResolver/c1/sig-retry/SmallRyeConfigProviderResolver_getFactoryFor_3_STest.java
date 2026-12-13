package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getFactoryFor_3_STest {

    @Test
    public void testGetFactoryFor() {
        // Obtain the resolver instance (the class provides a static accessor)
        ConfigProviderResolver resolver = SmallRyeConfigProviderResolver.instance();

        // Use the current thread's context class loader as the first test class loader
        ClassLoader cl1 = Thread.currentThread().getContextClassLoader();

        // The same loader, same privileged flag → the same factory instance should be returned
        Object factoryA1 = resolver.getFactoryFor(cl1, false);
        Object factoryA2 = resolver.getFactoryFor(cl1, false);
        assertSame("Factory should be cached for the same ClassLoader and privileged flag", factoryA1, factoryA2);

        // The same loader, different privileged flag → the same factory instance should still be returned
        Object factoryA3 = resolver.getFactoryFor(cl1, true);
        assertSame("Factory should be cached irrespective of the privileged flag", factoryA1, factoryA3);

        // A different class loader should yield a different factory instance
        ClassLoader cl2 = new ClassLoader(cl1) { };
        Object factoryB = resolver.getFactoryFor(cl2, false);
        assertNotSame("Different ClassLoaders must produce different factories", factoryA1, factoryB);

        // Verify that the resolver never returns null for a valid class loader
        assertNotNull("Factory must never be null for a valid ClassLoader", factoryA1);
        assertNotNull("Factory must never be null for a different valid ClassLoader", factoryB);
    }
}

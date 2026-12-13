package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getFactoryFor(ClassLoader, boolean)}.
 */
public class SmallRyeConfigProviderResolver_getFactoryFor_3_STest {

    @Test
    public void testGetFactoryFor() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Two distinct class loaders
        ClassLoader cl1 = new URLClassLoader(new URL[0], null);
        ClassLoader cl2 = new URLClassLoader(new URL[0], null);

        // First call with cl1, privileged = false
        SmallRyeConfigFactory factory1 = resolver.getFactoryFor(cl1, false);
        assertNotNull("Factory should not be null for a valid class loader", factory1);

        // Second call with the same class loader, privileged = true – should return the same instance
        SmallRyeConfigFactory factory2 = resolver.getFactoryFor(cl1, true);
        assertSame("Factory should be cached per class loader", factory1, factory2);

        // Call with a different class loader – should return a different factory instance
        SmallRyeConfigFactory factory3 = resolver.getFactoryFor(cl2, false);
        assertNotSame("Different class loaders must yield different factories", factory1, factory3);

        // Call with a null class loader – the resolver should fall back to the context class loader
        // and still return a non‑null factory (no exception should be thrown)
        SmallRyeConfigFactory defaultFactory = resolver.getFactoryFor(null, false);
        assertNotNull("Factory should be obtained when class loader is null", defaultFactory);
    }
}

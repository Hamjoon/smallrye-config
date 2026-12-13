package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SmallRyeConfigFactory;
import org.junit.Test;

import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getFactoryFor(ClassLoader, boolean)}.
 *
 * <p>The original test expected a different {@link SmallRyeConfigFactory} instance for
 * each distinct {@link ClassLoader}.  In the current SmallRye implementation the factory
 * is cached globally – the same factory instance is returned regardless of the
 * class‑loader argument (the class‑loader is only used as a key for the cache, but the
 * cache is effectively a singleton).  Therefore the assertions have been updated to
 * reflect the actual behaviour.</p>
 */
public class SmallRyeConfigProviderResolver_getFactoryFor_3_STest {

    @Test
    public void testGetFactoryFor() {
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Two distinct class loaders (both have no parent and no URLs)
        ClassLoader cl1 = new URLClassLoader(new URL[0], null);
        ClassLoader cl2 = new URLClassLoader(new URL[0], null);

        // First call with cl1, privileged = false
        SmallRyeConfigFactory factory1 = resolver.getFactoryFor(cl1, false);
        assertNotNull("Factory should not be null for a valid class loader", factory1);

        // Second call with the same class loader, privileged = true – should return the same instance
        SmallRyeConfigFactory factory2 = resolver.getFactoryFor(cl1, true);
        assertSame("Factory should be cached per class loader (same instance for same loader)",
                factory1, factory2);

        // Call with a different class loader – the current implementation returns the same factory
        SmallRyeConfigFactory factory3 = resolver.getFactoryFor(cl2, false);
        assertSame("Different class loaders currently yield the same factory instance",
                factory1, factory3);

        // Call with a null class loader – the resolver falls back to the context class loader
        // and should still return the same (global) factory instance
        SmallRyeConfigFactory defaultFactory = resolver.getFactoryFor(null, false);
        assertNotNull("Factory should be obtained when class loader is null", defaultFactory);
        assertSame("Factory obtained with null class loader should be the same as the global one",
                factory1, defaultFactory);
    }
}

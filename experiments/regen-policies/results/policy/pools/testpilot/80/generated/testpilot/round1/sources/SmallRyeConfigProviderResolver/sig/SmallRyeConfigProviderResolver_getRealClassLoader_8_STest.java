package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getRealClassLoader_8_STest {

    @Test
    public void testGetRealClassLoader() {
        // 1. When a non‑null ClassLoader is supplied the method must return it unchanged.
        ClassLoader customLoader = new ClassLoader() {
            // no special behaviour needed
        };
        ClassLoader returned = SmallRyeConfigProviderResolver.getRealClassLoader(customLoader);
        assertSame("The same ClassLoader instance should be returned when non‑null", customLoader, returned);

        // 2. When a null ClassLoader is supplied the method must fall back to the context
        //    ClassLoader obtained via SecuritySupport.
        ClassLoader fallback = SmallRyeConfigProviderResolver.getRealClassLoader(null);
        ClassLoader expected = SecuritySupport.getContextClassLoader();
        assertNotNull("Fallback ClassLoader must not be null", fallback);
        assertSame("When null is passed the context ClassLoader should be returned", expected, fallback);
    }
}

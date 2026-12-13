package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_getNameBuilder_8_SBTest {

    @Test
    public void testGetNameBuilder() throws Exception {
        // ConfigMappingContext does not expose a public no‑arg constructor.
        // Use reflection to invoke the package‑private constructor that the library provides.
        // The constructor signature is:
        // ConfigMappingContext(ConfigMapping configMapping,
        //                       ConfigMapping.NamingStrategy namingStrategy,
        //                       ConfigMappingContext parent,
        //                       ConfigMappingContext root)
        java.lang.reflect.Constructor<ConfigMappingContext> ctor =
                ConfigMappingContext.class.getDeclaredConstructor(
                        ConfigMapping.class,
                        ConfigMapping.NamingStrategy.class,
                        ConfigMappingContext.class,
                        ConfigMappingContext.class);
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance(null, null, null, null);

        // First call – should return a non‑null StringBuilder instance.
        StringBuilder first = context.getNameBuilder();
        assertNotNull("The first StringBuilder must not be null", first);

        // Mutate the builder and verify that subsequent calls return the same instance.
        first.append("hello");
        StringBuilder second = context.getNameBuilder();
        assertSame("Subsequent calls must return the same StringBuilder instance", first, second);
        assertEquals("The content of the builder must reflect the mutation", "hello", second.toString());
    }
}

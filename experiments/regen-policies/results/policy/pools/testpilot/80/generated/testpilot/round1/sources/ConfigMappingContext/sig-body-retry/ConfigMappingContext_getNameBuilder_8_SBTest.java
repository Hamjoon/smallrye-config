package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingContext_getNameBuilder_8_SBTest {

    @Test
    public void testGetNameBuilder() throws Exception {
        /*
         * ConfigMappingContext does not expose a public no‑arg constructor.
         * The exact package‑private constructor signature may vary between
         * SmallRye Config versions, which caused the original test to fail
         * with a NoSuchMethodException.
         *
         * To make the test robust across versions we locate *any* declared
         * constructor, make it accessible and invoke it with a suitable
         * argument array (filled with nulls).  All parameters are reference
         * types, so null is a valid value for each of them.
         */
        Constructor<?>[] ctors = ConfigMappingContext.class.getDeclaredConstructors();
        assertTrue("ConfigMappingContext must have at least one constructor", ctors.length > 0);

        Constructor<?> ctor = ctors[0];               // pick the first (any) constructor
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()]; // all nulls
        ConfigMappingContext context = (ConfigMappingContext) ctor.newInstance(args);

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

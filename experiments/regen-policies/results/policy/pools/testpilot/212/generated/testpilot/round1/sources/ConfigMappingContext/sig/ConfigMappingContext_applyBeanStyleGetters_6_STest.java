package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyBeanStyleGetters_6_STest {

    @Test
    public void testApplyBeanStyleGetters() throws Exception {
        // -----------------------------------------------------------------
        // Create an instance of ConfigMappingContext via reflection.
        // ConfigMappingContext does not expose a public constructor, so we
        // obtain the no‑arg constructor, make it accessible and instantiate it.
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext ctx = ctor.newInstance();

        // -----------------------------------------------------------------
        // Access the private field that stores the bean‑style‑getter flag.
        // The field name in the current SmallRye Config implementation is
        // "beanStyleGetters".  If the implementation changes, the test will
        // fail, which is appropriate because the contract of applyBeanStyleGetters
        // would have changed.
        // -----------------------------------------------------------------
        Field beanStyleField = ConfigMappingContext.class
                .getDeclaredField("beanStyleGetters");
        beanStyleField.setAccessible(true);

        // Initially the field should be null (no value supplied yet).
        assertNull("Initial beanStyleGetters should be null", beanStyleField.get(ctx));

        // -----------------------------------------------------------------
        // Apply a true value and verify the internal state changes accordingly.
        // -----------------------------------------------------------------
        ctx.applyBeanStyleGetters(Boolean.TRUE);
        assertEquals("beanStyleGetters should be true after applying TRUE",
                Boolean.TRUE, beanStyleField.get(ctx));

        // -----------------------------------------------------------------
        // Apply a false value and verify the internal state changes accordingly.
        // -----------------------------------------------------------------
        ctx.applyBeanStyleGetters(Boolean.FALSE);
        assertEquals("beanStyleGetters should be false after applying FALSE",
                Boolean.FALSE, beanStyleField.get(ctx));

        // -----------------------------------------------------------------
        // Apply a null value – the method is defined to ignore nulls, so the
        // previous value (false) must remain unchanged.
        // -----------------------------------------------------------------
        ctx.applyBeanStyleGetters(null);
        assertEquals("beanStyleGetters should remain false after applying null",
                Boolean.FALSE, beanStyleField.get(ctx));
    }
}

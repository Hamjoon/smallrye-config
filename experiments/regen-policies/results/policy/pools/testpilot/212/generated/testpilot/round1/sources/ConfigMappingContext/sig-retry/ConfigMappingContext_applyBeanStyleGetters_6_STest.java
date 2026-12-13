package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyBeanStyleGetters_6_STest {

    @Test
    public void testApplyBeanStyleGetters() throws Exception {
        // -----------------------------------------------------------------
        // Obtain a ConfigMappingContext instance.
        // In recent SmallRye Config releases the class is created via a
        // builder (ConfigMappingContext.builder().build()) rather than a
        // public no‑arg constructor.
        // -----------------------------------------------------------------
        ConfigMappingContext ctx = ConfigMappingContext.builder().build();

        // -----------------------------------------------------------------
        // Access the private field that stores the bean‑style‑getter flag.
        // The field name in the current implementation is "beanStyleGetters".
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

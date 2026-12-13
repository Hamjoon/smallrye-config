package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ConfigMappingContext_applyBeanStyleGetters_6_SBTest {

    @Test
    public void testApplyBeanStyleGetters() throws Exception {
        // Create a fresh context instance
        ConfigMappingContext context = new ConfigMappingContext();

        // Access the private field that stores the beanStyleGetters flag
        Field beanStyleField = ConfigMappingContext.class.getDeclaredField("beanStyleGetters");
        beanStyleField.setAccessible(true);

        // Initially the field should be null (default state)
        assertNull("Initial beanStyleGetters should be null", beanStyleField.get(context));

        // Apply a non‑null value and verify the field is updated
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertEquals("beanStyleGetters should be set to TRUE", Boolean.TRUE, beanStyleField.get(context));

        // Apply a null value and verify the field remains unchanged
        context.applyBeanStyleGetters(null);
        assertEquals("beanStyleGetters should remain TRUE after applying null", Boolean.TRUE, beanStyleField.get(context));

        // Apply FALSE and verify the field updates accordingly
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertEquals("beanStyleGetters should be set to FALSE", Boolean.FALSE, beanStyleField.get(context));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link ConfigMappingContext#applyBeanStyleGetters(Boolean)}.
 *
 * The original test failed because {@link ConfigMappingContext} does not have a no‑arg
 * constructor. The class requires a {@code SmallRyeConfig} and a
 * {@code SmallRyeConfigBuilder.MappingBuilder}. For the purpose of this unit test we
 * can safely pass {@code null} for both arguments – the constructor only stores them
 * and does not touch the {@code beanStyleGetters} field that we are interested in.
 */
public class ConfigMappingContext_applyBeanStyleGetters_6_SBTest {

    @Test
    public void testApplyBeanStyleGetters() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a ConfigMappingContext instance using the required constructor.
        // --------------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(SmallRyeConfig.class,
                                         SmallRyeConfigBuilder.MappingBuilder.class);
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance(null, null);

        // --------------------------------------------------------------------
        // 2. Access the private field that stores the beanStyleGetters flag.
        // --------------------------------------------------------------------
        Field beanStyleField = ConfigMappingContext.class.getDeclaredField("beanStyleGetters");
        beanStyleField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Verify the initial state (should be null).
        // --------------------------------------------------------------------
        assertNull("Initial beanStyleGetters should be null", beanStyleField.get(context));

        // --------------------------------------------------------------------
        // 4. Apply a non‑null value and verify the field is updated.
        // --------------------------------------------------------------------
        context.applyBeanStyleGetters(Boolean.TRUE);
        assertEquals("beanStyleGetters should be set to TRUE", Boolean.TRUE, beanStyleField.get(context));

        // --------------------------------------------------------------------
        // 5. Apply a null value and verify the field remains unchanged.
        // --------------------------------------------------------------------
        context.applyBeanStyleGetters(null);
        assertEquals("beanStyleGetters should remain TRUE after applying null",
                     Boolean.TRUE, beanStyleField.get(context));

        // --------------------------------------------------------------------
        // 6. Apply FALSE and verify the field updates accordingly.
        // --------------------------------------------------------------------
        context.applyBeanStyleGetters(Boolean.FALSE);
        assertEquals("beanStyleGetters should be set to FALSE", Boolean.FALSE, beanStyleField.get(context));
    }
}

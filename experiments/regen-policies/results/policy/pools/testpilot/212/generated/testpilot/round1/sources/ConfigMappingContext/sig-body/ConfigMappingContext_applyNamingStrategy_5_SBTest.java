package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() throws Exception {
        // -----------------------------------------------------------------
        // Create a ConfigMappingContext instance via reflection (any constructor)
        // -----------------------------------------------------------------
        Constructor<?>[] ctors = ConfigMappingContext.class.getDeclaredConstructors();
        assertTrue("ConfigMappingContext must have at least one constructor", ctors.length > 0);
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()]; // all nulls
        ConfigMappingContext context = (ConfigMappingContext) ctor.newInstance(args);

        // -----------------------------------------------------------------
        // Access the private 'namingStrategy' field
        // -----------------------------------------------------------------
        Field namingStrategyField = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        namingStrategyField.setAccessible(true);

        // Initially the field should be null
        assertNull("Initial namingStrategy must be null", namingStrategyField.get(context));

        // -----------------------------------------------------------------
        // 1) Passing null must leave the field unchanged (still null)
        // -----------------------------------------------------------------
        context.applyNamingStrategy(null);
        assertNull("namingStrategy must stay null after applying null", namingStrategyField.get(context));

        // -----------------------------------------------------------------
        // 2) Passing a non‑null NamingStrategy must replace the field value
        // -----------------------------------------------------------------
        ConfigMapping.NamingStrategy dummyStrategy = new ConfigMapping.NamingStrategy() {
            @Override
            public String apply(String name) {
                return "dummy-" + name;
            }
        };
        context.applyNamingStrategy(dummyStrategy);
        assertSame("namingStrategy must be replaced by the supplied instance",
                dummyStrategy, namingStrategyField.get(context));

        // -----------------------------------------------------------------
        // 3) Subsequent null calls must NOT revert the previously set strategy
        // -----------------------------------------------------------------
        context.applyNamingStrategy(null);
        assertSame("namingStrategy must remain the previously set instance after null",
                dummyStrategy, namingStrategyField.get(context));
    }
}

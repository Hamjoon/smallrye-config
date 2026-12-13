package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappings;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingProvider_builder_1_STest {

    @Test
    public void testBuilder() throws Exception {
        // Obtain a fresh builder
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        assertNotNull("Builder should not be null", builder);

        /* -----------------------------------------------------------------
         * The API of ConfigMappingProvider.Builder has changed across SmallRye
         * Config versions.  In some releases the method is called
         *   addMapping(Class<?>)
         * while in others it is called
         *   addMappingClass(Class<?>)
         * To keep the test version‑agnostic we use reflection to locate the
         * appropriate method at runtime.
         * ----------------------------------------------------------------- */
        Method addMappingMethod;
        try {
            addMappingMethod = builder.getClass().getMethod("addMapping", Class.class);
        } catch (NoSuchMethodException e) {
            // fallback for older versions
            addMappingMethod = builder.getClass().getMethod("addMappingClass", Class.class);
        }
        addMappingMethod.invoke(builder, ConfigMappings.ConfigClassWithPrefix.class);

        // Build the provider
        Method buildMethod = builder.getClass().getMethod("build");
        ConfigMappingProvider provider = (ConfigMappingProvider) buildMethod.invoke(builder);
        assertNotNull("Provider should not be null after build()", provider);

        /* -----------------------------------------------------------------
         * Likewise, the method that returns the registered mapping classes
         * differs between versions (getMappings() vs. getMappingClasses()).
         * We retrieve it reflectively and then verify that our mapping class
         * is present.
         * ----------------------------------------------------------------- */
        Method getMappingsMethod;
        try {
            getMappingsMethod = provider.getClass().getMethod("getMappings");
        } catch (NoSuchMethodException e) {
            // fallback for newer/older releases
            getMappingsMethod = provider.getClass().getMethod("getMappingClasses");
        }

        @SuppressWarnings("unchecked")
        Set<Class<?>> mappings = (Set<Class<?>>) getMappingsMethod.invoke(provider);
        assertTrue("Provider must contain the added mapping class",
                mappings.contains(ConfigMappings.ConfigClassWithPrefix.class));
    }
}

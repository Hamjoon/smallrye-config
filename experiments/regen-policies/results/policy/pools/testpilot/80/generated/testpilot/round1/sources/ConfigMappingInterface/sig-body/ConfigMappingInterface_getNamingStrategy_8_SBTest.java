package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_8_SBTest {

    // Dummy interface without @ConfigMapping – should yield the default KEBAB_CASE
    interface NoAnnotation {}

    // Dummy interface with @ConfigMapping specifying SNAKE_CASE
    @ConfigMapping(namingStrategy = ConfigMapping.NamingStrategy.SNAKE_CASE)
    interface WithAnnotation {}

    @Test
    public void testGetNamingStrategy() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify default naming strategy when the interface is NOT annotated
        // --------------------------------------------------------------------
        ConfigMappingInterface defaultInstance = new ConfigMappingInterface() {};
        // The implementation stores the target interface in a private field named
        // "interfaceType".  We set it via reflection.
        Field ifaceField = ConfigMappingInterface.class.getDeclaredField("interfaceType");
        ifaceField.setAccessible(true);
        ifaceField.set(defaultInstance, NoAnnotation.class);

        NamingStrategy defaultStrategy = defaultInstance.getNamingStrategy();
        assertEquals("When no @ConfigMapping is present the default should be KEBAB_CASE",
                NamingStrategy.KEBAB_CASE, defaultStrategy);

        // --------------------------------------------------------------------
        // 2. Verify the naming strategy defined by @ConfigMapping is returned
        // --------------------------------------------------------------------
        ConfigMappingInterface annotatedInstance = new ConfigMappingInterface() {};
        ifaceField.set(annotatedInstance, WithAnnotation.class);

        NamingStrategy annotatedStrategy = annotatedInstance.getNamingStrategy();
        assertEquals("When @ConfigMapping specifies a strategy it must be returned",
                NamingStrategy.SNAKE_CASE, annotatedStrategy);
    }
}

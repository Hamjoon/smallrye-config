package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getNamingStrategy_8_SBTest {

    // Dummy interface without @ConfigMapping – should yield the default KEBAB_CASE
    interface NoAnnotation {}

    // Dummy interface with @ConfigMapping specifying SNAKE_CASE
    @ConfigMapping(namingStrategy = ConfigMapping.NamingStrategy.SNAKE_CASE)
    interface WithAnnotation {}

    /**
     * Helper that creates a {@link ConfigMappingInterface} instance via reflection.
     *
     * @param iface the interface class to be wrapped
     * @return a new {@code ConfigMappingInterface} instance
     */
    private ConfigMappingInterface createInstance(Class<?> iface) throws Exception {
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class,
                        ConfigMappingInterface[].class,
                        ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        // No parent interfaces and no properties are needed for this test
        return ctor.newInstance(iface,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);
    }

    @Test
    public void testGetNamingStrategy() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify default naming strategy when the interface is NOT annotated
        // --------------------------------------------------------------------
        ConfigMappingInterface defaultInstance = createInstance(NoAnnotation.class);
        NamingStrategy defaultStrategy = defaultInstance.getNamingStrategy();
        assertEquals("When no @ConfigMapping is present the default should be KEBAB_CASE",
                NamingStrategy.KEBAB_CASE, defaultStrategy);

        // --------------------------------------------------------------------
        // 2. Verify the naming strategy defined by @ConfigMapping is returned
        // --------------------------------------------------------------------
        ConfigMappingInterface annotatedInstance = createInstance(WithAnnotation.class);
        NamingStrategy annotatedStrategy = annotatedInstance.getNamingStrategy();
        assertEquals("When @ConfigMapping specifies a strategy it must be returned",
                NamingStrategy.SNAKE_CASE, annotatedStrategy);
    }
}

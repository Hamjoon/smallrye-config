package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_9_STest {

    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testGetClassName() throws Exception {
        // Obtain the @ConfigMapping annotation from the dummy interface
        ConfigMapping mappingAnnotation = DummyConfig.class.getAnnotation(ConfigMapping.class);
        assertNotNull("The dummy interface must be annotated with @ConfigMapping", mappingAnnotation);

        // Find a suitable constructor of ConfigMappingInterface.
        // The actual constructor signature in SmallRye Config is:
        //   ConfigMappingInterface(Class<?> configClass,
        //                          ConfigMapping configMapping,
        //                          ConfigMapping.NamingStrategy namingStrategy)
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMapping.class, ConfigMapping.NamingStrategy.class);
        ctor.setAccessible(true);

        // Create an instance using the dummy interface and a concrete naming strategy
        ConfigMappingInterface instance = ctor.newInstance(
                DummyConfig.class,
                mappingAnnotation,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Verify that getClassName() returns the fully‑qualified name of the interface
        String className = instance.getClassName();
        assertNotNull("className must not be null", className);
        assertEquals("The class name should match the interface's fully qualified name",
                DummyConfig.class.getName(), className);
    }
}

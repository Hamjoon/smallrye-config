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

        // Find a constructor that can accept (Class, ConfigMapping, ConfigMapping.NamingStrategy)
        // The actual constructor signature may contain additional parameters (e.g. a provider,
        // a context, etc.). We therefore look for the first constructor whose first three
        // parameters are compatible with the types we have and fill any remaining parameters
        // with null (they are reference types in the current SmallRye Config implementation).
        Constructor<?> suitableCtor = null;
        for (Constructor<?> ctor : ConfigMappingInterface.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 3
                    && params[0].isAssignableFrom(Class.class)
                    && params[1].isAssignableFrom(ConfigMapping.class)
                    && params[2].isAssignableFrom(ConfigMapping.NamingStrategy.class)) {
                suitableCtor = ctor;
                break;
            }
        }
        assertNotNull("No suitable constructor found for ConfigMappingInterface", suitableCtor);
        suitableCtor.setAccessible(true);

        // Prepare arguments: the three required ones plus nulls for any extra parameters.
        Object[] args = new Object[suitableCtor.getParameterCount()];
        args[0] = DummyConfig.class;
        args[1] = mappingAnnotation;
        args[2] = ConfigMapping.NamingStrategy.KEBAB_CASE;
        for (int i = 3; i < args.length; i++) {
            args[i] = null; // extra parameters are reference types, null is acceptable
        }

        // Create an instance using reflection
        ConfigMappingInterface instance = (ConfigMappingInterface) suitableCtor.newInstance(args);

        // Verify that getClassName() returns the fully‑qualified name of the interface
        String className = instance.getClassName();
        assertNotNull("className must not be null", className);
        assertEquals("The class name should match the interface's fully qualified name",
                DummyConfig.class.getName(), className);
    }
}

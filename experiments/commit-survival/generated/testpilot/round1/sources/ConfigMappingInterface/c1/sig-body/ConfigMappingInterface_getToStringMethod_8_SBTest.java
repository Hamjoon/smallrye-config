package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    @Test
    public void testGetToStringMethod() throws Exception {
        // Choose arbitrary but valid enum constants for the constructor arguments
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.values()[0];
        ConfigMappingInterface.ToStringMethod expectedToStringMethod = ConfigMappingInterface.ToStringMethod.values()[0];

        // Find a constructor that can accept the required arguments.
        // The real constructor is package‑private, so we need to make it accessible.
        Constructor<ConfigMappingInterface> ctor = null;
        for (Constructor<?> c : ConfigMappingInterface.class.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length == 4 &&
                Class.class.isAssignableFrom(pt[0]) &&
                ConfigMapping.class.isAssignableFrom(pt[1]) &&
                ConfigMapping.NamingStrategy.class.isAssignableFrom(pt[2]) &&
                ConfigMappingInterface.ToStringMethod.class.isAssignableFrom(pt[3])) {
                //noinspection unchecked
                ctor = (Constructor<ConfigMappingInterface>) c;
                break;
            }
        }
        assertNotNull("Unable to locate suitable ConfigMappingInterface constructor", ctor);
        ctor.setAccessible(true);

        // Create a real instance using the constructor
        ConfigMappingInterface mappingInterface = ctor.newInstance(
                Object.class,                                 // dummy config interface class
                Mockito.mock(ConfigMapping.class),            // mock ConfigMapping annotation
                namingStrategy,                               // naming strategy
                expectedToStringMethod                        // the toString method we want to test
        );

        // Verify that the getter returns the value supplied to the constructor
        ConfigMappingInterface.ToStringMethod actual = mappingInterface.getToStringMethod();
        assertEquals("The getToStringMethod() should return the value supplied to the constructor",
                expectedToStringMethod, actual);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    @Test
    public void testGetToStringMethod() throws Exception {
        // Choose an arbitrary but valid naming strategy for the constructor argument
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.values()[0];

        // We do not need a concrete ToStringMethod instance for this test – passing null is sufficient
        // because the getter should simply return whatever was supplied to the constructor.
        ConfigMappingInterface.ToStringMethod expectedToStringMethod = null;

        // Locate the package‑private constructor of ConfigMappingInterface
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
                expectedToStringMethod                        // the toString method we want to test (null)
        );

        // Verify that the getter returns the value supplied to the constructor
        ConfigMappingInterface.ToStringMethod actual = mappingInterface.getToStringMethod();
        assertEquals("The getToStringMethod() should return the value supplied to the constructor",
                expectedToStringMethod, actual);
    }
}

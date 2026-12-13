package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getSuperTypes_3_SBTest {

    @Test
    public void testGetSuperTypes() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mocks for the dependencies required by the constructor
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = Mockito.mock(ConfigMapping.NamingStrategy.class);
        ConfigMessages configMessages = Mockito.mock(ConfigMessages.class);

        // Mocks for the super‑type interfaces that we expect to be returned
        ConfigMappingInterface super1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface super2 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expectedSuperTypes = new ConfigMappingInterface[] { super1, super2 };

        // Find a constructor that contains a parameter of type ConfigMappingInterface[]
        Constructor<?> ctor = null;
        for (Constructor<?> c : ConfigMappingInterface.class.getDeclaredConstructors()) {
            for (Class<?> p : c.getParameterTypes()) {
                if (p == ConfigMappingInterface[].class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor != null) {
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingInterface constructor", ctor);
        ctor.setAccessible(true);

        // Build the argument list – fill with nulls where we do not know the exact type
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> p = ctor.getParameterTypes()[i];
            if (p == ConfigMapping.class) {
                args[i] = configMapping;
            } else if (p == Class.class) {
                args[i] = ConfigMappingInterface_getSuperTypes_3_SBTest.class; // any class reference
            } else if (p == ConfigMappingInterface[].class) {
                args[i] = expectedSuperTypes;
            } else if (p == ConfigMapping.NamingStrategy.class) {
                args[i] = namingStrategy;
            } else if (p == ConfigMessages.class) {
                args[i] = configMessages;
            } else {
                args[i] = null; // safe default for other parameters
            }
        }

        // Create the instance under test
        ConfigMappingInterface cmi = (ConfigMappingInterface) ctor.newInstance(args);

        // ----- act -----------------------------------------------------------
        ConfigMappingInterface[] actualSuperTypes = cmi.getSuperTypes();

        // ----- assert --------------------------------------------------------
        assertArrayEquals("The returned super‑type array should match the one supplied to the constructor",
                expectedSuperTypes, actualSuperTypes);

        // Additionally verify that the returned array is the exact same instance
        // (the implementation returns the internal array directly)
        assertSame("The returned array should be the same instance stored internally",
                expectedSuperTypes, actualSuperTypes);
    }
}

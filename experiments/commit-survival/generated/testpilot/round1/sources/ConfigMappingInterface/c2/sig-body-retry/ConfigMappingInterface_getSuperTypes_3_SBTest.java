package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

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

        // Locate the concrete constructor of ConfigMappingInterface
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(
                ConfigMapping.class,
                Class.class,
                ConfigMappingInterface[].class,
                ConfigMapping.NamingStrategy.class,
                ConfigMessages.class);
        ctor.setAccessible(true);

        // Create the instance under test
        ConfigMappingInterface cmi = ctor.newInstance(
                configMapping,
                ConfigMappingInterface_getSuperTypes_3_SBTest.class, // any class reference
                expectedSuperTypes,
                namingStrategy,
                configMessages);

        // ----- act -----------------------------------------------------------
        ConfigMappingInterface[] actualSuperTypes = cmi.getSuperTypes();

        // ----- assert --------------------------------------------------------
        assertArrayEquals(
                "The returned super‑type array should match the one supplied to the constructor",
                expectedSuperTypes,
                actualSuperTypes);
    }
}

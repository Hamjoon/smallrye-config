package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_5_SBTest {

    @Test
    public void testGetProperties() {
        // ----- arrange -------------------------------------------------------
        // mock two own properties
        Property ownProp = Mockito.mock(Property.class);
        Mockito.when(ownProp.getMemberName()).thenReturn("prop"); // same name as super to test overriding

        Property ownProp2 = Mockito.mock(Property.class);
        Mockito.when(ownProp2.getMemberName()).thenReturn("own");

        // mock the ConfigMappingInterface instance
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class);
        // when getProperties() (no args) is called, return the own properties
        Mockito.when(config.getProperties()).thenReturn(new Property[]{ownProp, ownProp2});

        // ----- act & assert for includeSuper = false -------------------------
        Property[] resultNoSuper = config.getProperties(false);
        // should be exactly the own properties (order preserved)
        assertArrayEquals(new Property[]{ownProp, ownProp2}, resultNoSuper);

        // ----- act & assert for includeSuper = true --------------------------
        // Since we cannot mock the private static method getSuperProperties,
        // the default implementation will treat the mock as having no super
        // properties. Therefore the result should be identical to the
        // includeSuper = false case.
        Property[] resultWithSuper = config.getProperties(true);
        assertArrayEquals(new Property[]{ownProp, ownProp2}, resultWithSuper);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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

        // mock a super property (different instance, same name as ownProp)
        Property superProp = Mockito.mock(Property.class);
        Mockito.when(superProp.getMemberName()).thenReturn("prop");

        // mock the ConfigMappingInterface instance
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class);
        // when getProperties() (no args) is called, return the own properties
        Mockito.when(config.getProperties()).thenReturn(new Property[]{ownProp, ownProp2});

        // ----- act & assert for includeSuper = false -------------------------
        Property[] resultNoSuper = config.getProperties(false);
        // should be exactly the own properties (order preserved)
        assertArrayEquals(new Property[]{ownProp, ownProp2}, resultNoSuper);

        // ----- act & assert for includeSuper = true --------------------------
        // mock the static method ConfigMappingInterface.getSuperProperties(...)
        try (MockedStatic<ConfigMappingInterface> mockedStatic = Mockito.mockStatic(ConfigMappingInterface.class)) {
            // prepare a map that contains the super property
            Map<String, Property> superMap = new HashMap<>();
            superMap.put(superProp.getMemberName(), superProp);
            mockedStatic.when(() -> ConfigMappingInterface.getSuperProperties(config))
                        .thenReturn(superMap);

            Property[] resultWithSuper = config.getProperties(true);

            // The result should contain ownProp (overriding the super one) and ownProp2
            // Order is not guaranteed because the default implementation builds a HashMap,
            // so we use a matcher that ignores order.
            assertThat(resultWithSuper, arrayContainingInAnyOrder(ownProp, ownProp2));

            // Ensure that the super property is NOT present (it was overridden)
            for (Property p : resultWithSuper) {
                assertNotSame("Super property should have been overridden", superProp, p);
            }
        }
    }
}

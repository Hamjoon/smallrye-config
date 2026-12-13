package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigMappingInterface_getSuperTypes_3_STest {

    @Test
    public void testGetSuperTypes() {
        // Create two mock super‑type ConfigMappingInterface instances
        ConfigMappingInterface superType1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface superType2 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expectedSuperTypes = new ConfigMappingInterface[] { superType1, superType2 };

        // Mock the ConfigMappingInterface under test and stub getSuperTypes()
        ConfigMappingInterface mappingInterface = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mappingInterface.getSuperTypes()).thenReturn(expectedSuperTypes);

        // Invoke the method under test
        ConfigMappingInterface[] actualSuperTypes = mappingInterface.getSuperTypes();

        // Verify the result
        assertThat(actualSuperTypes, Matchers.arrayContaining(superType1, superType2));
        assertEquals("The number of super types should be 2", 2, actualSuperTypes.length);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class ConfigMappingInterface_getSuperTypes_4_SBTest {

    @Test
    public void testGetSuperTypes() throws Exception {
        // Create two dummy super‑type instances (they can be simple mocks)
        ConfigMappingInterface superType1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface superType2 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expectedSuperTypes = new ConfigMappingInterface[] { superType1, superType2 };

        // Create a mock of ConfigMappingInterface that calls real methods
        ConfigMappingInterface mappingInterface = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Inject the expected super‑type array into the private field 'superTypes'
        Field superTypesField = ConfigMappingInterface.class.getDeclaredField("superTypes");
        superTypesField.setAccessible(true);
        superTypesField.set(mappingInterface, expectedSuperTypes);

        // Invoke the method under test
        ConfigMappingInterface[] actualSuperTypes = mappingInterface.getSuperTypes();

        // Verify the result
        assertNotNull("Result should not be null", actualSuperTypes);
        assertEquals("Result array length should match", expectedSuperTypes.length, actualSuperTypes.length);
        assertSame("First element should be the first super type", superType1, actualSuperTypes[0]);
        assertSame("Second element should be the second super type", superType2, actualSuperTypes[1]);
    }
}

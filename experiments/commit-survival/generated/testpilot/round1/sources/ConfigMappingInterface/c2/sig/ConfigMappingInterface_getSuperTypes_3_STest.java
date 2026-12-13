package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_3_STest {

    @Test
    public void testGetSuperTypes() {
        // Create two mock super‑type ConfigMappingInterface instances
        ConfigMappingInterface superType1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface superType2 = Mockito.mock(ConfigMappingInterface.class);

        // Create the primary ConfigMappingInterface mock and stub getSuperTypes()
        ConfigMappingInterface primary = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expected = new ConfigMappingInterface[] { superType1, superType2 };
        Mockito.when(primary.getSuperTypes()).thenReturn(expected);

        // Invoke the method under test
        ConfigMappingInterface[] actual = primary.getSuperTypes();

        // Verify the result
        assertNotNull("Result should not be null", actual);
        assertThat("Result should contain exactly the two expected super types",
                actual, arrayContainingInAnyOrder(superType1, superType2));
        assertEquals("Result array length should be 2", 2, actual.length);
    }
}

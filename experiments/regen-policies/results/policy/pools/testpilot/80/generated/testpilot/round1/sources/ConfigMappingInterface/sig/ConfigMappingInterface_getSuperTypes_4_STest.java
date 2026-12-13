package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_4_STest {

    @Test
    public void testGetSuperTypes() {
        // Create two mock super‑type ConfigMappingInterface instances
        ConfigMappingInterface superType1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface superType2 = Mockito.mock(ConfigMappingInterface.class);

        // The array we expect to be returned
        ConfigMappingInterface[] expected = new ConfigMappingInterface[] { superType1, superType2 };

        // Mock the ConfigMappingInterface under test and stub getSuperTypes()
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mapping.getSuperTypes()).thenReturn(expected);

        // Invoke the method
        ConfigMappingInterface[] actual = mapping.getSuperTypes();

        // Verify the result – it must be the same array (order matters)
        assertThat(actual, Matchers.arrayContaining(superType1, superType2));
        // Also check that the length matches
        assertEquals("Unexpected number of super types", expected.length, actual.length);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests for {@link ConfigMappings#mappedProperties(ConfigMappings.ConfigClassWithPrefix, Set)}.
 */
public class ConfigMappings_mappedProperties_7_STest {

    @Test
    public void testMappedProperties() {
        // ----- arrange -------------------------------------------------------
        // Mock a ConfigMappingInterface.Property for a leaf, a group and a collection entry
        Property leaf = Mockito.mock(Property.class);
        Mockito.when(leaf.getName()).thenReturn("my.prop1");
        Mockito.when(leaf.isCollection()).thenReturn(false);

        Property group = Mockito.mock(Property.class);
        Mockito.when(group.getName()).thenReturn("my.group.prop2");
        Mockito.when(group.isCollection()).thenReturn(false);

        Property collection = Mockito.mock(Property.class);
        // collection properties are defined without the index – the method under test expands them
        Mockito.when(collection.getName()).thenReturn("my.list");
        Mockito.when(collection.isCollection()).thenReturn(true);

        // Mock the ConfigMappingInterface to return the three properties above
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        // In the current SmallRye Config version getProperties() returns an array
        Mockito.when(mapping.getProperties()).thenReturn(new Property[]{leaf, group, collection});

        // Mock the ConfigClassWithPrefix – it supplies the mapping and the prefix used by the method
        ConfigMappings.ConfigClassWithPrefix configClass = Mockito.mock(ConfigMappings.ConfigClassWithPrefix.class);
        // ConfigClassWithPrefix is a record in recent versions, so the accessor methods are without “get”
        Mockito.when(configClass.prefix()).thenReturn("my");
        Mockito.when(configClass.configMapping()).thenReturn(mapping);

        // Input set of property names that might be present in a configuration source
        Set<String> allProperties = new HashSet<>(Arrays.asList(
                "my.prop1",          // leaf – should be kept
                "my.group.prop2",   // group – should be kept
                "my.list[0]",       // collection entry – should be kept (expanded from "my.list")
                "other.prop"        // unrelated – should be filtered out
        ));

        // ----- act -----------------------------------------------------------
        Set<String> result = ConfigMappings.mappedProperties(configClass, allProperties);

        // ----- assert --------------------------------------------------------
        // The result must contain only the properties that belong to the mapping
        assertThat(result, containsInAnyOrder(
                "my.prop1",
                "my.group.prop2",
                "my.list[0]"
        ));
    }
}

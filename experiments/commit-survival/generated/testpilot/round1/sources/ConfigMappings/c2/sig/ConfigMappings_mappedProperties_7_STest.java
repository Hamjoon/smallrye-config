package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;

/**
 * Tests for {@link ConfigMappings#mappedProperties(ConfigClassWithPrefix, Set)}.
 */
public class ConfigMappings_mappedProperties_7_STest {

    @Test
    public void testMappedProperties() {
        // ----- arrange -------------------------------------------------------
        // Mock a Property that represents a leaf named "my.prop"
        Property mockProperty = Mockito.mock(Property.class);
        Mockito.when(mockProperty.getName()).thenReturn("my.prop");

        // Mock the ConfigClass that holds the above property
        ConfigClass mockConfigClass = Mockito.mock(ConfigClass.class);
        Mockito.when(mockConfigClass.getProperties()).thenReturn(Set.of(mockProperty));

        // Mock the ConfigClassWithPrefix with prefix "my.prefix"
        ConfigClassWithPrefix mockClassWithPrefix = Mockito.mock(ConfigClassWithPrefix.class);
        Mockito.when(mockClassWithPrefix.getConfigClass()).thenReturn(mockConfigClass);
        Mockito.when(mockClassWithPrefix.getPrefix()).thenReturn("my.prefix");

        // Input set of property names – only one matches the mapping
        Set<String> input = new HashSet<>(Arrays.asList(
                "my.prefix.my.prop",   // matches
                "my.prefix.unrelated", // same prefix but not a mapped property
                "other.prop"           // completely unrelated
        ));

        // ----- act -----------------------------------------------------------
        Set<String> result = ConfigMappings.mappedProperties(mockClassWithPrefix, input);

        // ----- assert --------------------------------------------------------
        // Only the exact mapped property should be present in the result
        assertThat(result, containsInAnyOrder("my.prefix.my.prop"));
        // Ensure that no extra properties are returned
        assertThat(result.size(), org.hamcrest.Matchers.is(1));
    }
}

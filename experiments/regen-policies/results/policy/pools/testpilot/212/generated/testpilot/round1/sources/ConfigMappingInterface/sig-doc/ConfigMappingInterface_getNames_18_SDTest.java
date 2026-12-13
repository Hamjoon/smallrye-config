package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_18_SDTest {

    @Test
    public void testGetNames() {
        // ----- a dummy configuration class used as the declaring class for the properties -----
        class DummyConfig {}

        // ----- mock the ConfigMappingInterface -------------------------------------------------
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);

        // ----- mock two Property instances (root and nested) ----------------------------------
        ConfigMappingInterface.Property rootProp = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property nestedProp = Mockito.mock(ConfigMappingInterface.Property.class);

        // ----- stub the root property ---------------------------------------------------------
        Mockito.when(rootProp.getPath()).thenReturn("");
        Mockito.when(rootProp.getName()).thenReturn("rootProp");
        Mockito.when(rootProp.getDeclaringClass()).thenReturn(DummyConfig.class);

        // ----- stub the nested property --------------------------------------------------------
        Mockito.when(nestedProp.getPath()).thenReturn("nested");
        Mockito.when(nestedProp.getName()).thenReturn("nestedProp");
        Mockito.when(nestedProp.getDeclaringClass()).thenReturn(DummyConfig.class);

        // ----- assemble the property set -------------------------------------------------------
        Set<ConfigMappingInterface.Property> properties = new HashSet<>();
        properties.add(rootProp);
        properties.add(nestedProp);
        Mockito.when(configMapping.getProperties()).thenReturn(properties);

        // ----- invoke the method under test ----------------------------------------------------
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(configMapping);

        // ----- verify the overall structure ---------------------------------------------------
        assertNotNull("Result map must not be null", names);
        assertEquals("There should be exactly one declaring class entry", 1, names.size());

        Map<String, Set<String>> byPath = names.get(DummyConfig.class.getName());
        assertNotNull("Inner map for DummyConfig must exist", byPath);
        assertEquals("Two distinct paths (root and nested) are expected", 2, byPath.size());

        // ----- verify root path ---------------------------------------------------------------
        Set<String> rootNames = byPath.get("");
        assertNotNull("Root path set must exist", rootNames);
        assertThat(rootNames, Matchers.containsInAnyOrder("rootProp"));

        // ----- verify nested path --------------------------------------------------------------
        Set<String> nestedNames = byPath.get("nested");
        assertNotNull("Nested path set must exist", nestedNames);
        assertThat(nestedNames, Matchers.containsInAnyOrder("nestedProp"));
    }
}

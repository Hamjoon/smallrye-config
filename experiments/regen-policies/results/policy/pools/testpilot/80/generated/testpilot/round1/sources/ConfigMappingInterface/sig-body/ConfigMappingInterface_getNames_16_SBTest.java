package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_16_SBTest {

    @Test
    public void testGetNames() {
        // ----- Build a synthetic properties structure expected by getNames -----
        // Create dummy Property instances (their content is irrelevant for this test)
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);

        // Map of property name -> Property for a single group
        Map<String, ConfigMappingInterface.Property> groupProperties = new HashMap<>();
        groupProperties.put("propA", propA);
        groupProperties.put("propB", propB);

        // Map of group name -> (property name -> Property)
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("group1", groupProperties);

        // Outer map: Config interface class -> groups map
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        class DummyConfig {}                     // a placeholder config‑mapping interface class
        properties.put(DummyConfig.class, groups);

        // ----- Mock the static getProperties method used inside getNames -----
        try (MockedStatic<ConfigMappingInterface> mocked = Mockito.mockStatic(ConfigMappingInterface.class)) {
            // When getProperties is called with any ConfigMappingInterface, return our synthetic map
            mocked.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                  .thenReturn(properties);

            // ----- Invoke the method under test -----
            ConfigMappingInterface dummyMapping = Mockito.mock(ConfigMappingInterface.class);
            Map<String, Map<String, Set<String>>> result = ConfigMappingInterface.getNames(dummyMapping);

            // ----- Verify the result structure -----
            assertNotNull("Result must not be null", result);
            assertEquals("Exactly one config class should be present", 1, result.size());

            String expectedClassName = DummyConfig.class.getName();
            assertTrue("Result should contain the dummy config class name", result.containsKey(expectedClassName));

            Map<String, Set<String>> resultGroups = result.get(expectedClassName);
            assertNotNull("Groups map must not be null", resultGroups);
            assertEquals("Exactly one group should be present", 1, resultGroups.size());
            assertTrue("Group 'group1' must be present", resultGroups.containsKey("group1"));

            Set<String> propNames = resultGroups.get("group1");
            assertThat("Property names must match the supplied ones",
                    propNames, Matchers.containsInAnyOrder("propA", "propB"));
        }
    }
}

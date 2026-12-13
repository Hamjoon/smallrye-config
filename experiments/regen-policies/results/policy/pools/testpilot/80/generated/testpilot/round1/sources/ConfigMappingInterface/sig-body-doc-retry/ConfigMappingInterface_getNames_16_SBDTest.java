package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Property; // <-- removed, not needed
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_16_SBDTest {

    // a dummy class to act as the mapping root
    private static class MyConfig {}

    @Test
    public void testGetNames() {
        // -----------------------------------------------------------------
        // Build a synthetic properties structure that the static helper
        // method {@code ConfigMappingInterface.getProperties(...)} will return.
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property rootProp = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property groupProp1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property groupProp2 = Mockito.mock(ConfigMappingInterface.Property.class);

        // group map: path -> (property name -> Property)
        Map<String, Map<String, ConfigMappingInterface.Property>> pathMap = new HashMap<>();

        // root (empty) path
        Map<String, ConfigMappingInterface.Property> rootPath = new HashMap<>();
        rootPath.put("rootProp", rootProp);
        pathMap.put("", rootPath);

        // a named group
        Map<String, ConfigMappingInterface.Property> groupPath = new HashMap<>();
        groupPath.put("propA", groupProp1);
        groupPath.put("propB", groupProp2);
        pathMap.put("group1", groupPath);

        // outer map: declaring class -> path map
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(MyConfig.class, pathMap);

        // -----------------------------------------------------------------
        // Mock the static method getProperties to return our synthetic map.
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingInterface> mocked = Mockito.mockStatic(ConfigMappingInterface.class)) {
            mocked.when(() -> ConfigMappingInterface.getProperties(Mockito.any()))
                  .thenReturn(properties);

            // The ConfigMappingInterface instance itself is irrelevant for the
            // static method, but we need to pass something.
            ConfigMappingInterface dummyMapping = Mockito.mock(ConfigMappingInterface.class);

            // -----------------------------------------------------------------
            // Invoke the method under test.
            // -----------------------------------------------------------------
            Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(dummyMapping);

            // -----------------------------------------------------------------
            // Verify the resulting structure.
            // -----------------------------------------------------------------
            // There should be exactly one top‑level entry (the MyConfig class).
            assertEquals(1, names.size());

            Map<String, Set<String>> groups = names.get(MyConfig.class.getName());
            assertNotNull("Groups map for MyConfig must not be null", groups);
            // Two groups: the empty root and "group1".
            assertEquals(2, groups.size());

            // Verify root group (empty string) contains only "rootProp".
            Set<String> rootNames = groups.get("");
            assertNotNull("Root group must be present", rootNames);
            assertThat(rootNames, Matchers.contains("rootProp"));

            // Verify "group1" contains "propA" and "propB".
            Set<String> groupNames = groups.get("group1");
            assertNotNull("\"group1\" group must be present", groupNames);
            assertThat(groupNames, Matchers.containsInAnyOrder("propA", "propB"));
        }
    }
}

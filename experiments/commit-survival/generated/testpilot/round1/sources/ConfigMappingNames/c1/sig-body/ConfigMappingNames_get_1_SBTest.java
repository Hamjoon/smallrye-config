package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create the class under test
        ConfigMappingNames mappingNames = new ConfigMappingNames();

        // Prepare a mock PropertyName instance
        ConfigMappingNames.PropertyName mockPropertyName = Mockito.mock(ConfigMappingNames.PropertyName.class);

        // Build the internal structure: Map<String, Map<String, Set<PropertyName>>>
        Set<ConfigMappingNames.PropertyName> propertySet = new HashSet<>();
        propertySet.add(mockPropertyName);

        Map<String, Set<ConfigMappingNames.PropertyName>> innerMap = new HashMap<>();
        innerMap.put("myName", propertySet);

        Map<String, Map<String, Set<ConfigMappingNames.PropertyName>>> outerMap = new HashMap<>();
        outerMap.put("myMapping", innerMap);

        // Inject the map into the private field 'names' via reflection
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(mappingNames, outerMap);

        // Invoke the method under test
        Set<ConfigMappingNames.PropertyName> result = mappingNames.get("myMapping", "myName");

        // Verify the result
        assertNotNull("Resulting set should not be null", result);
        assertThat("Result should contain the mocked PropertyName", result, Matchers.hasItem(mockPropertyName));
        assertEquals("Result set size should be 1", 1, result.size());
    }
}

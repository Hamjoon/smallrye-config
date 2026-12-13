package io.smallrye.config;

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
        // ConfigMappingNames expects a map in its constructor; we can pass an empty one
        ConfigMappingNames mappingNames = new ConfigMappingNames(new HashMap<>());

        // Build the internal structure: Map<String, Map<String, Set<String>>>
        Set<String> propertySet = new HashSet<>();
        propertySet.add("myValue");

        Map<String, Set<String>> innerMap = new HashMap<>();
        innerMap.put("myName", propertySet);

        Map<String, Map<String, Set<String>>> outerMap = new HashMap<>();
        outerMap.put("myMapping", innerMap);

        // Inject the map into the private field 'names' via reflection
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(mappingNames, outerMap);

        // Invoke the method under test
        Set<String> result = mappingNames.get("myMapping", "myName");

        // Verify the result
        assertNotNull("Resulting set should not be null", result);
        assertThat("Result should contain the expected value", result, Matchers.hasItem("myValue"));
        assertEquals("Result set size should be 1", 1, result.size());
    }
}

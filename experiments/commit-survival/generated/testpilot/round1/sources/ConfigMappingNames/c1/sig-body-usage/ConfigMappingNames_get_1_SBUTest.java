package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create the object under test
        ConfigMappingNames mappingNames = new ConfigMappingNames();

        // Build the internal structure that {@code get} will read.
        // The field name in the current SmallRye Config implementation is "names".
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);

        // outer map: mapping -> (name -> set of PropertyName)
        Map<String, Map<String, Set<ConfigMappingNames.PropertyName>>> outer = new HashMap<>();

        // inner map for a concrete mapping
        Map<String, Set<ConfigMappingNames.PropertyName>> inner = new HashMap<>();

        // Create a mock PropertyName instance (the actual content is irrelevant for this test)
        ConfigMappingNames.PropertyName mockProp = Mockito.mock(ConfigMappingNames.PropertyName.class);
        Set<ConfigMappingNames.PropertyName> propSet = new HashSet<>();
        propSet.add(mockProp);

        // Populate the inner map
        inner.put("myName", propSet);
        // Populate the outer map
        outer.put("myMapping", inner);

        // Inject the prepared map into the ConfigMappingNames instance
        namesField.set(mappingNames, outer);

        // ---- Positive case: existing mapping and name ----
        Set<ConfigMappingNames.PropertyName> result = mappingNames.get("myMapping", "myName");
        assertNotNull("Result should not be null for existing mapping/name", result);
        assertEquals("Result set should contain exactly one element", 1, result.size());
        assertTrue("Result set should contain the mock PropertyName", result.contains(mockProp));

        // ---- Negative case: unknown mapping ----
        assertNull("Result should be null for unknown mapping",
                mappingNames.get("unknownMapping", "myName"));

        // ---- Negative case: known mapping but unknown name ----
        assertNull("Result should be null for unknown name within a known mapping",
                mappingNames.get("myMapping", "unknownName"));
    }
}

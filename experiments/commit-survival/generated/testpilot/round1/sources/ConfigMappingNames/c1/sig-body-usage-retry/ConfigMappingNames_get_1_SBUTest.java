package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SBUTest {

    @Test
    public void testGet() {
        // Build the internal structure that {@code get} will read.
        // The constructor of ConfigMappingNames expects a map of:
        //   mapping name -> (property name -> set of property values)
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();

        // inner map for a concrete mapping
        Map<String, Set<String>> inner = new HashMap<>();

        // a simple property value (the actual content is irrelevant for this test)
        Set<String> propSet = new HashSet<>();
        propSet.add("myPropValue");

        // Populate the inner map
        inner.put("myName", propSet);
        // Populate the outer map
        outer.put("myMapping", inner);

        // Create the object under test using the prepared map
        ConfigMappingNames mappingNames = new ConfigMappingNames(outer);

        // ---- Positive case: existing mapping and name ----
        Set<String> result = mappingNames.get("myMapping", "myName");
        assertNotNull("Result should not be null for existing mapping/name", result);
        assertEquals("Result set should contain exactly one element", 1, result.size());
        assertTrue("Result set should contain the expected property value", result.contains("myPropValue"));

        // ---- Negative case: unknown mapping ----
        assertNull("Result should be null for unknown mapping",
                mappingNames.get("unknownMapping", "myName"));

        // ---- Negative case: known mapping but unknown name ----
        assertNull("Result should be null for unknown name within a known mapping",
                mappingNames.get("myMapping", "unknownName"));
    }
}

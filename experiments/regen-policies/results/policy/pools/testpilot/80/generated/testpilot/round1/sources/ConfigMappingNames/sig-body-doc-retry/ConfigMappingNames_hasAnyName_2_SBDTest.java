package io.smallrye.config;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNames_hasAnyName_2_SBDTest {

    @Test
    public void testHasAnyName() {
        // ----- Arrange -------------------------------------------------------
        // Mapping class name used by ConfigMappingNames
        String mappingClass = "com.example.MyMapping";

        // Root path and relative path that will be passed to hasAnyName
        String rootPath = "my.root";
        String path = "my.root.sub";

        // Runtime configuration names that the method will examine
        List<String> runtimeNames = Arrays.asList(
                "my.root.sub.prop",   // should match
                "my.root.other"       // should not match
        );

        // Build the internal structure expected by ConfigMappingNames
        // inner map: mapping name (after rootPath) -> set of property names (after mapping name)
        Map<String, Set<String>> innerMap = new HashMap<>();
        innerMap.put("sub", Collections.singleton("prop"));

        // outer map: mapping class name -> inner map
        Map<String, Map<String, Set<String>>> outerMap = new HashMap<>();
        outerMap.put(mappingClass, innerMap);

        // Create a ConfigMappingNames instance using the constructor that accepts the map
        ConfigMappingNames configMappingNames = new ConfigMappingNames(outerMap);

        // ----- Act -----------------------------------------------------------
        boolean resultMatch = configMappingNames.hasAnyName(mappingClass, rootPath, path, runtimeNames);
        boolean resultNoMatch = configMappingNames.hasAnyName(mappingClass, rootPath, path,
                Collections.singletonList("my.root.sub.unrelated"));

        // ----- Assert --------------------------------------------------------
        assertTrue("Expected true when a runtime name matches the mapping", resultMatch);
        assertFalse("Expected false when no runtime name matches the mapping", resultNoMatch);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNames_hasAnyName_2_SBDTest {

    @Test
    public void testHasAnyName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mapping class name used by ConfigMappingNames
        String mappingClass = "com.example.MyMapping";

        // Root path and relative path that will be passed to hasAnyName
        String rootPath = "my.root";
        String path = "my.root.sub";

        // Runtime configuration names that the method will examine
        List<String> runtimeNames = Arrays.asList(
                "my.root.sub.prop",   // should match
                "my.root.other"      // should not match
        );

        // Build the internal structure expected by ConfigMappingNames
        // mappingName = the part of the path after the rootPath (i.e. "sub")
        PropertyName mappingName = PropertyName.name("sub");
        // propertyName = the part after the rootPath for the matching runtime name (i.e. "prop")
        PropertyName propertyName = PropertyName.name("prop");

        // Map<PropertyName, List<PropertyName>> for the given mapping class
        Map<PropertyName, List<PropertyName>> innerMap = new HashMap<>();
        innerMap.put(mappingName, Collections.singletonList(propertyName));

        // Outer map: mapping class name -> inner map
        Map<String, Map<PropertyName, List<PropertyName>>> outerMap = new HashMap<>();
        outerMap.put(mappingClass, innerMap);

        // Create a ConfigMappingNames instance and inject the prepared map via reflection
        ConfigMappingNames configMappingNames = new ConfigMappingNames();
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(configMappingNames, outerMap);

        // ----- Act -----------------------------------------------------------
        boolean resultMatch = configMappingNames.hasAnyName(mappingClass, rootPath, path, runtimeNames);
        boolean resultNoMatch = configMappingNames.hasAnyName(mappingClass, rootPath, path,
                Collections.singletonList("my.root.sub.unrelated"));

        // ----- Assert --------------------------------------------------------
        assertTrue("Expected true when a runtime name matches the mapping", resultMatch);
        assertFalse("Expected false when no runtime name matches the mapping", resultNoMatch);
    }
}

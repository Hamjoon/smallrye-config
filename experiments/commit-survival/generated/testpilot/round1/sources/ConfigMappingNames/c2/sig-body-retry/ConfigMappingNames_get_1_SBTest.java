package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SBTest {

    @Test
    public void testGet() {
        // ------------------------------------------------------------
        // Arrange – build the internal map that the constructor expects:
        // Map< mapping , Map< name , Set<String> >>
        // ------------------------------------------------------------
        Set<String> propertyNames = new HashSet<>();
        propertyNames.add("myProp");                     // the raw property name as a String

        Map<String, Set<String>> nameMap = new HashMap<>();
        nameMap.put("myName", propertyNames);             // associate the name with the set

        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        names.put("myMapping", nameMap);                  // associate the mapping with the name‑map

        // ------------------------------------------------------------
        // Act – create the ConfigMappingNames instance using the map
        // ------------------------------------------------------------
        ConfigMappingNames configMappingNames = new ConfigMappingNames(names);
        Set<PropertyName> result = configMappingNames.get("myMapping", "myName");

        // ------------------------------------------------------------
        // Assert – the result should contain a PropertyName wrapping "myProp"
        // ------------------------------------------------------------
        assertNotNull("Resulting set should not be null", result);
        assertThat(result, hasSize(1));
        PropertyName expected = PropertyName.of("myProp");
        assertThat(result, contains(expected));
        assertThat(result, hasItem(expected));
    }
}

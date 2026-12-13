package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a ConfigMappingNames instance
        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        // Prepare a mock PropertyName
        PropertyName mockPropertyName = Mockito.mock(PropertyName.class);

        // Build the internal structure: Map<mapping, Map<name, Set<PropertyName>>>
        Set<PropertyName> propertySet = new HashSet<>();
        propertySet.add(mockPropertyName);

        Map<String, Set<PropertyName>> nameMap = new HashMap<>();
        nameMap.put("myName", propertySet);

        Map<String, Map<String, Set<PropertyName>>> names = new HashMap<>();
        names.put("myMapping", nameMap);

        // Use reflection to inject the prepared map into the private 'names' field
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(configMappingNames, names);

        // Act: invoke the method under test
        Set<PropertyName> result = configMappingNames.get("myMapping", "myName");

        // Assert: the result should be the same set we put in
        assertNotNull("Resulting set should not be null", result);
        assertThat(result, is(propertySet));
        assertThat(result, hasItem(mockPropertyName));
        assertEquals(1, result.size());
    }
}

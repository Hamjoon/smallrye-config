package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingNames#getNames()}.
 */
public class ConfigMappingNames_getNames_1_SBTest {

    @Test
    public void testGetNames() throws Exception {
        // Build the expected structure:
        // {
        //   "myMapping" : {
        //       PropertyName("my.prop") : [ PropertyName("my.prop.sub1"), PropertyName("my.prop.sub2") ]
        //   }
        // }
        PropertyName key = new PropertyName("my.prop");
        List<PropertyName> values = Arrays.asList(
                new PropertyName("my.prop.sub1"),
                new PropertyName("my.prop.sub2")
        );

        Map<PropertyName, List<PropertyName>> expectedInner = new HashMap<>();
        expectedInner.put(key, values);

        Map<String, Map<PropertyName, List<PropertyName>>> expected = new HashMap<>();
        expected.put("myMapping", expectedInner);

        // Build the internal representation required by the constructor:
        // Map<String, Map<String, Set<String>>>
        Set<String> valueSet = new HashSet<>(Arrays.asList("my.prop.sub1", "my.prop.sub2"));
        Map<String, Set<String>> internalInner = new HashMap<>();
        internalInner.put("my.prop", valueSet);

        Map<String, Map<String, Set<String>>> internal = new HashMap<>();
        internal.put("myMapping", internalInner);

        // Create an instance of ConfigMappingNames using the public constructor.
        ConfigMappingNames configMappingNames = new ConfigMappingNames(internal);

        // Invoke the method under test.
        Map<String, Map<PropertyName, List<PropertyName>>> actual = configMappingNames.getNames();

        // Verify that the returned map has the expected content.
        assertEquals("The outer map should contain exactly one entry", 1, actual.size());
        assertTrue("The outer map should contain the key 'myMapping'", actual.containsKey("myMapping"));

        Map<PropertyName, List<PropertyName>> innerActual = actual.get("myMapping");
        assertEquals("The inner map should contain exactly one entry", 1, innerActual.size());
        assertTrue("The inner map should contain the expected PropertyName key", innerActual.containsKey(key));
        assertEquals("The list of PropertyName values should match", values, innerActual.get(key));

        // Additionally verify that the returned map is the same instance that the class holds internally.
        // (This is optional but kept from the original test intent.)
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> internalField = (Map<String, Map<String, Set<String>>>) namesField.get(configMappingNames);
        assertSame("Internal representation should be the same instance we passed to the constructor", internal, internalField);
    }
}

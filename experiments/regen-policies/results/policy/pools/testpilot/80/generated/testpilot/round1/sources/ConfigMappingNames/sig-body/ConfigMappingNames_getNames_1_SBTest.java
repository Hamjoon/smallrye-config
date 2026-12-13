package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        PropertyName key = PropertyName.of("my.prop");
        List<PropertyName> values = Arrays.asList(
                PropertyName.of("my.prop.sub1"),
                PropertyName.of("my.prop.sub2")
        );

        Map<PropertyName, List<PropertyName>> innerMap = new HashMap<>();
        innerMap.put(key, values);

        Map<String, Map<PropertyName, List<PropertyName>>> expected = new HashMap<>();
        expected.put("myMapping", innerMap);

        // Create an instance of ConfigMappingNames.
        // The class does not expose a public constructor that accepts the map,
        // so we instantiate it via the default constructor (if present) and
        // inject the map via reflection.
        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        // Inject the 'names' field using reflection.
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(configMappingNames, expected);

        // Invoke the method under test.
        Map<String, Map<PropertyName, List<PropertyName>>> actual = configMappingNames.getNames();

        // Verify that the returned map is exactly the one we injected.
        assertSame("The returned map should be the same instance that was injected", expected, actual);

        // Additionally verify the content for safety.
        assertEquals("The outer map should contain exactly one entry", 1, actual.size());
        assertTrue("The outer map should contain the key 'myMapping'", actual.containsKey("myMapping"));
        Map<PropertyName, List<PropertyName>> innerActual = actual.get("myMapping");
        assertEquals("The inner map should contain exactly one entry", 1, innerActual.size());
        assertTrue("The inner map should contain the expected PropertyName key", innerActual.containsKey(key));
        assertEquals("The list of PropertyName values should match", values, innerActual.get(key));
    }
}

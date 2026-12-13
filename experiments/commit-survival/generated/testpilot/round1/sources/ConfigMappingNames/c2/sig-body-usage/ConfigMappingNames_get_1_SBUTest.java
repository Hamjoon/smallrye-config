package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link ConfigMappingNames#get(String, String)} method.
 */
public class ConfigMappingNames_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a mock PropertyName and the nested map structure that
        //    ConfigMappingNames expects internally:
        //    Map<String, Map<String, Set<PropertyName>>>
        // -----------------------------------------------------------------
        PropertyName mockProp = Mockito.mock(PropertyName.class);
        Set<PropertyName> propSet = new HashSet<>();
        propSet.add(mockProp);

        Map<String, Set<PropertyName>> inner = new HashMap<>();
        inner.put("myName", propSet);

        Map<String, Map<String, Set<PropertyName>>> names = new HashMap<>();
        names.put("myMapping", inner);

        // -----------------------------------------------------------------
        // 2. Create a ConfigMappingNames instance using the default constructor.
        //    The class does not expose a public API to inject the map, so we
        //    use reflection to set the private field named "names".
        // -----------------------------------------------------------------
        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        // The field is called "names" in the source snippet.
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);
        namesField.set(configMappingNames, names);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        Set<PropertyName> result = configMappingNames.get("myMapping", "myName");

        // -----------------------------------------------------------------
        // 4. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("Result should not be null for existing mapping/name", result);
        assertThat("Result should contain exactly the mock PropertyName",
                result, Matchers.containsInAnyOrder(mockProp));

        // -----------------------------------------------------------------
        // 5. Additional sanity checks: non‑existing mapping or name should
        //    return null (as per the implementation shown in the comment).
        // -----------------------------------------------------------------
        assertNull("Result should be null when mapping does not exist",
                configMappingNames.get("unknownMapping", "myName"));
        assertNull("Result should be null when name does not exist within a valid mapping",
                configMappingNames.get("myMapping", "unknownName"));
    }
}

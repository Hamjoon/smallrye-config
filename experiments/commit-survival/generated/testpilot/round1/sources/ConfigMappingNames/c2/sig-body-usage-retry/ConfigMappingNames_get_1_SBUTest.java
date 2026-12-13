package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
        // 1. Prepare the nested map structure that ConfigMappingNames expects
        //    internally: Map<String, Map<String, Set<String>>>
        // -----------------------------------------------------------------
        Set<String> propSet = new HashSet<>();
        propSet.add("myProp");

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("myName", propSet);

        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        names.put("myMapping", inner);

        // -----------------------------------------------------------------
        // 2. Create a ConfigMappingNames instance using the constructor that
        //    accepts the map.  The class does not expose a public no‑arg
        //    constructor, so we use the available one.
        // -----------------------------------------------------------------
        ConfigMappingNames configMappingNames = new ConfigMappingNames(names);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        Set<String> result = configMappingNames.get("myMapping", "myName");

        // -----------------------------------------------------------------
        // 4. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("Result should not be null for existing mapping/name", result);
        assertThat("Result should contain exactly the expected property name",
                result, Matchers.containsInAnyOrder("myProp"));

        // -----------------------------------------------------------------
        // 5. Additional sanity checks: non‑existing mapping or name should
        //    return null (as per the implementation contract).
        // -----------------------------------------------------------------
        assertNull("Result should be null when mapping does not exist",
                configMappingNames.get("unknownMapping", "myName"));
        assertNull("Result should be null when name does not exist within a valid mapping",
                configMappingNames.get("myMapping", "unknownName"));
    }
}

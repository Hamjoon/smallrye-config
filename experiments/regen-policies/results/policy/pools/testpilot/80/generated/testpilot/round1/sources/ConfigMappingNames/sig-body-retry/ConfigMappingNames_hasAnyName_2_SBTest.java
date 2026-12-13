package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNames_hasAnyName_2_SBTest {

    @Test
    public void testHasAnyName() throws Exception {
        // ------------------------------------------------------------
        // Prepare a ConfigMappingNames instance with a custom internal map
        // ------------------------------------------------------------
        // The public constructor expects a Map<String,Map<String,Set<String>>>
        // We can safely pass an empty map because we will replace the internal
        // representation via reflection.
        Map<String, Map<String, Set<String>>> dummy = new HashMap<>();
        ConfigMappingNames cfg = new ConfigMappingNames(dummy);

        // The private field "names" has type:
        // Map<String, Map<PropertyName, List<PropertyName>>>
        Field namesField = ConfigMappingNames.class.getDeclaredField("names");
        namesField.setAccessible(true);

        // Build the structure expected by the method
        // mapping = "myMapping"
        // rootPath = "root"
        // path = "root.sub"
        // names iterable contains "root.sub.prop"
        Map<String, Map<PropertyName, List<PropertyName>>> outer = new HashMap<>();

        // inner map: key = PropertyName for the part after rootPath in the path ("sub")
        PropertyName key = new PropertyName("sub");
        List<PropertyName> values = new ArrayList<>();
        // value = PropertyName for the part after rootPath in the candidate name ("sub.prop")
        values.add(new PropertyName("sub.prop"));

        Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
        inner.put(key, values);
        outer.put("myMapping", inner);

        // inject the map
        namesField.set(cfg, outer);

        // ------------------------------------------------------------
        // Positive case – the name matches the mapping
        // ------------------------------------------------------------
        List<String> candidateNames = Arrays.asList("root.sub.prop", "unrelated");
        boolean positive = cfg.hasAnyName("myMapping", "root", "root.sub", candidateNames);
        assertTrue("Expected hasAnyName to return true when a matching name is present", positive);

        // ------------------------------------------------------------
        // Negative case – no matching name
        // ------------------------------------------------------------
        List<String> nonMatching = Collections.singletonList("root.other.prop");
        boolean negative = cfg.hasAnyName("myMapping", "root", "root.sub", nonMatching);
        assertFalse("Expected hasAnyName to return false when no matching name is present", negative);

        // ------------------------------------------------------------
        // Edge case – rootPath is empty (simple case)
        // ------------------------------------------------------------
        // Re‑use the same internal map but call with empty rootPath.
        // In this situation the method should delegate to the simple case logic.
        boolean simpleCase = cfg.hasAnyName("myMapping", "", "sub", Collections.singletonList("sub.prop"));
        assertTrue("Expected simple case (empty rootPath) to succeed", simpleCase);
    }
}

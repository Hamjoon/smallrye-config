package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to build the nested map structure required by {@link ConfigMappingNames}.
     */
    private static Map<String, Map<String, Set<String>>> createMapping(
            String mapping,
            String name,
            String... values) {

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(name, new HashSet<>(Arrays.asList(values)));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(mapping, inner);
        return outer;
    }

    @Test
    public void testGetReturnsExactNames() {
        Map<String, Map<String, Set<String>>> data = createMapping(
                "myMapping",
                "prop",
                "value1", "value2");

        ConfigMappingNames cn = new ConfigMappingNames(data);
        Set<PropertyName> result = cn.get("myMapping", "prop");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(new PropertyName("value1")));
        assertTrue(result.contains(new PropertyName("value2")));
    }

    @Test
    public void testWildcardMappingIsUsedWhenExactMissing() {
        // Build a mapping that only contains a wildcard entry
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("prop.*", new HashSet<>(Collections.singletonList("wildValue")));
        data.put("wildMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);
        Set<PropertyName> result = cn.get("wildMapping", "prop.*");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(new PropertyName("wildValue")));
    }

    @Test
    public void testExactOverridesWildcard() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();

        // Both exact and wildcard keys for the same logical name
        inner.put("prop", new HashSet<>(Collections.singletonList("exactValue")));
        inner.put("prop.*", new HashSet<>(Collections.singletonList("wildValue")));

        data.put("mixMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);
        Set<PropertyName> result = cn.get("mixMapping", "prop");

        // Should retrieve the exact mapping, not the wildcard one
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(new PropertyName("exactValue")));
        assertFalse(result.contains(new PropertyName("wildValue")));
    }

    @Test(expected = NullPointerException.class)
    public void testGetWithUnknownMappingThrowsNPE() {
        Map<String, Map<String, Set<String>>> data = createMapping(
                "knownMapping",
                "someProp",
                "val");

        ConfigMappingNames cn = new ConfigMappingNames(data);
        // This should attempt to call .get on a null Names instance and therefore throw NPE
        cn.get("unknownMapping", "anyName");
    }

    @Test
    public void testGetWithUnknownNameReturnsNull() {
        Map<String, Map<String, Set<String>>> data = createMapping(
                "myMapping",
                "knownProp",
                "val");

        ConfigMappingNames cn = new ConfigMappingNames(data);
        Set<PropertyName> result = cn.get("myMapping", "unknownProp");
        assertNull(result);
    }

    @Test
    public void testEmptyConfiguration() {
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());

        // Any attempt to retrieve a mapping should result in NPE because the outer map is empty
        try {
            cn.get("anyMapping", "anyName");
            fail("Expected NullPointerException due to missing mapping");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testMultipleMappingsAndNames() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();

        // First mapping
        Map<String, Set<String>> firstInner = new HashMap<>();
        firstInner.put("first.prop", new HashSet<>(Arrays.asList("v1", "v2")));
        data.put("firstMapping", firstInner);

        // Second mapping with wildcard
        Map<String, Set<String>> secondInner = new HashMap<>();
        secondInner.put("second.*", new HashSet<>(Collections.singletonList("wild")));
        secondInner.put("second.exact", new HashSet<>(Collections.singletonList("exact")));
        data.put("secondMapping", secondInner);

        ConfigMappingNames cn = new ConfigMappingNames(data);

        // Verify first mapping
        Set<PropertyName> firstResult = cn.get("firstMapping", "first.prop");
        assertNotNull(firstResult);
        assertEquals(2, firstResult.size());
        assertTrue(firstResult.contains(new PropertyName("v1")));
        assertTrue(firstResult.contains(new PropertyName("v2")));

        // Verify second mapping exact
        Set<PropertyName> exactResult = cn.get("secondMapping", "second.exact");
        assertNotNull(exactResult);
        assertEquals(1, exactResult.size());
        assertTrue(exactResult.contains(new PropertyName("exact")));

        // Verify second mapping wildcard
        Set<PropertyName> wildcardResult = cn.get("secondMapping", "second.*");
        assertNotNull(wildcardResult);
        assertEquals(1, wildcardResult.size());
        assertTrue(wildcardResult.contains(new PropertyName("wild")));
    }
}

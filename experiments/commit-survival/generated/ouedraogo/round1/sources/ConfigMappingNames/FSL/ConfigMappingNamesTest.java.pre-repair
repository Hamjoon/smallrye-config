package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to build the nested map structure required by {@link ConfigMappingNames} constructor.
     */
    private static Map<String, Map<String, Set<String>>> buildMapping(
            String mappingName,
            String propertyName,
            String... values) {

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(propertyName, new HashSet<>(Arrays.asList(values)));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(mappingName, inner);
        return outer;
    }

    @Test
    public void testExactMappingRetrieval() {
        // mapping "myMapping" -> property "prop1" -> values {"val1","val2"}
        Map<String, Map<String, Set<String>>> source = buildMapping(
                "myMapping",
                "prop1",
                "val1", "val2");

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        Set<PropertyName> result = cfg.get("myMapping", "prop1");
        assertNotNull("Result set must not be null", result);
        assertEquals("Result set size", 2, result.size());

        // Verify that the set contains the expected PropertyName objects
        assertTrue(result.contains(new PropertyName("val1")));
        assertTrue(result.contains(new PropertyName("val2")));
    }

    @Test
    public void testWildcardMappingRetrieval() {
        // mapping "wildMapping" -> wildcard property "*foo*" -> values {"wild1"}
        Map<String, Map<String, Set<String>>> source = buildMapping(
                "wildMapping",
                "*foo*",
                "wild1");

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        // Request the exact wildcard key – should be resolved via the 'anys' map
        Set<PropertyName> result = cfg.get("wildMapping", "*foo*");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(new PropertyName("wild1")));
    }

    @Test
    public void testExactOverridesWildcard() {
        // Same mapping contains both an exact key and a wildcard key with the same name
        Map<String, Map<String, Set<String>>> source = new HashMap<>();

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("common", new HashSet<>(Collections.singletonList("exactValue")));
        inner.put("*common", new HashSet<>(Collections.singletonList("wildValue")));
        source.put("mixedMapping", inner);

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        // The exact entry should be returned, not the wildcard one
        Set<PropertyName> exact = cfg.get("mixedMapping", "common");
        assertNotNull(exact);
        assertEquals(1, exact.size());
        assertTrue(exact.contains(new PropertyName("exactValue")));

        // The wildcard entry is only reachable via its exact wildcard key
        Set<PropertyName> wildcard = cfg.get("mixedMapping", "*common");
        assertNotNull(wildcard);
        assertEquals(1, wildcard.size());
        assertTrue(wildcard.contains(new PropertyName("wildValue")));
    }

    @Test
    public void testMissingPropertyReturnsNull() {
        Map<String, Map<String, Set<String>>> source = buildMapping(
                "someMapping",
                "present",
                "value");

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        // Property name "absent" does not exist – should return null
        assertNull("Missing property should yield null", cfg.get("someMapping", "absent"));
    }

    @Test(expected = NullPointerException.class)
    public void testMissingMappingThrowsNPE() {
        Map<String, Map<String, Set<String>>> source = buildMapping(
                "existingMapping",
                "prop",
                "val");

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        // Accessing a mapping that was never added should cause a NPE (as per current implementation)
        cfg.get("nonExistingMapping", "any");
    }

    @Test
    public void testEmptyConfiguration() {
        // Empty outer map – construction should succeed
        ConfigMappingNames cfg = new ConfigMappingNames(Collections.emptyMap());

        // Any get operation will throw NPE because there is no mapping entry
        try {
            cfg.get("whatever", "whatever");
            fail("Expected NullPointerException for empty configuration");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMultipleValuesPerProperty() {
        // mapping with a property that maps to several values
        Map<String, Map<String, Set<String>>> source = new HashMap<>();

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("multi", new HashSet<>(Arrays.asList("one", "two", "three")));
        source.put("multiMapping", inner);

        ConfigMappingNames cfg = new ConfigMappingNames(source);

        Set<PropertyName> result = cfg.get("multiMapping", "multi");
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(new PropertyName("one")));
        assertTrue(result.contains(new PropertyName("two")));
        assertTrue(result.contains(new PropertyName("three")));
    }

    @Test
    public void testPropertyNameEqualityAndHashCode() {
        // Ensure that PropertyName objects created in different places compare equal
        PropertyName pn1 = new PropertyName("test");
        PropertyName pn2 = new PropertyName("test");
        PropertyName pn3 = new PropertyName("different");

        assertEquals(pn1, pn2);
        assertEquals(pn1.hashCode(), pn2.hashCode());
        assertNotEquals(pn1, pn3);
    }
}

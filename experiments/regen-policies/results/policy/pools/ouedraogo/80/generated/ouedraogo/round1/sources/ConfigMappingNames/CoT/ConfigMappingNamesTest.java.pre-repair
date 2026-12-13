package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConfigMappingNamesTest {

    /* -------------------------------------------------------------
     * Helper methods to build the complex input structure required
     * by ConfigMappingNames.
     * ------------------------------------------------------------- */
    private static Map<String, Map<String, Set<String>>> mapOf(
            String mappingClass,
            String key,
            String... values) {

        Map<String, Set<String>> inner = new HashMap<>();
        Set<String> set = new HashSet<>(Arrays.asList(values));
        inner.put(key, set);

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(mappingClass, inner);
        return outer;
    }

    private static Map<String, Map<String, Set<String>>> mapOfTwoKeys(
            String mappingClass,
            String key1, String... values1,
            String key2, String... values2) {

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(key1, new HashSet<>(Arrays.asList(values1)));
        inner.put(key2, new HashSet<>(Arrays.asList(values2)));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(mappingClass, inner);
        return outer;
    }

    /* -------------------------------------------------------------
     * 1. Tests for the public getter
     * ------------------------------------------------------------- */
    @Test
    public void getNamesShouldReturnMapBuiltFromConstructor() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "foo", "bar", "baz");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        Map<String, Map<PropertyName, List<PropertyName>>> names = cmn.getNames();
        assertNotNull(names);
        assertTrue(names.containsKey("my.Mapping"));

        Map<PropertyName, List<PropertyName>> inner = names.get("my.Mapping");
        PropertyName fooKey = PropertyName.name("foo");
        assertTrue(inner.containsKey(fooKey));

        List<PropertyName> values = inner.get(fooKey);
        assertEquals(2, values.size());
        assertTrue(values.contains(PropertyName.name("bar")));
        assertTrue(values.contains(PropertyName.name("baz")));
    }

    @Test
    public void getNamesWithEmptyInputReturnsEmptyMap() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());
        assertTrue(cmn.getNames().isEmpty());
    }

    /* -------------------------------------------------------------
     * 2. Basic behaviour of hasAnyName (rootPath == null / empty)
     * ------------------------------------------------------------- */
    @Test
    public void hasAnyNameRootPathNullDelegatesToInnerMapAndFindsMatch() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "path", "value");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        boolean result = cmn.hasAnyName("my.Mapping", null, "path", Arrays.asList("path.value"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameRootPathEmptyDelegatesToInnerMapAndReturnsFalseWhenNoMatch() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "path", "value");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        boolean result = cmn.hasAnyName("my.Mapping", "", "path", Arrays.asList("other.value"));
        assertFalse(result);
    }

    /* -------------------------------------------------------------
     * 3. Edge cases with a non‑null rootPath
     * ------------------------------------------------------------- */
    @Test
    public void hasAnyNameRootPathDoesNotMatchPathReturnsFalse() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "sub", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // rootPath = "root", path = "different"
        boolean result = cmn.hasAnyName("my.Mapping", "root", "different", Arrays.asList("different.val"));
        assertFalse(result);
    }

    @Test
    public void hasAnyNamePathEqualsRootPathMatchesEmptyMappingName() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // path == rootPath -> mappingName = PropertyName.name("")
        boolean result = cmn.hasAnyName("my.Mapping", "root", "root", Arrays.asList("root.val"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNamePathLongerWithDotSeparatorMatchesSuffixAfterDot() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "sub", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // rootPath = "root", path = "root.sub"
        boolean result = cmn.hasAnyName("my.Mapping", "root", "root.sub", Arrays.asList("root.sub.val"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNamePathLongerWithBracketSeparatorMatchesSuffixAfterBracket() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "[0]", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // rootPath = "root", path = "root[0]"
        boolean result = cmn.hasAnyName("my.Mapping", "root", "root[0]", Arrays.asList("root[0].val"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameMappingNameNotPresentReturnsFalse() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "present", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // request a mapping name that was never added
        boolean result = cmn.hasAnyName("my.Mapping", "root", "root.missing", Arrays.asList("root.missing.val"));
        assertFalse(result);
    }

    @Test
    public void hasAnyNameWithEmptyNamesIterableReturnsFalse() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "path", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        boolean result = cmn.hasAnyName("my.Mapping", null, "path", Collections.emptyList());
        assertFalse(result);
    }

    /* -------------------------------------------------------------
     * 4. Tests for the inner‑map overload
     * ------------------------------------------------------------- */
    @Test
    public void innerMapHasAnyNameReturnsTrueWhenMatchFound() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "prefix", "suffix");
        ConfigMappingNames cmn = new ConfigMappingNames(src);
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("my.Mapping");

        boolean result = cmn.hasAnyName(inner, "prefix", Arrays.asList("prefix.suffix"));
        assertTrue(result);
    }

    @Test
    public void innerMapHasAnyNameReturnsFalseWhenNoMatchingPrefix() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "prefix", "suffix");
        ConfigMappingNames cmn = new ConfigMappingNames(src);
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("my.Mapping");

        boolean result = cmn.hasAnyName(inner, "other", Arrays.asList("other.value"));
        assertFalse(result);
    }

    @Test
    public void innerMapHasAnyNameReturnsFalseWhenListIsEmpty() {
        // Build a map where the list for the key is empty
        Map<String, Set<String>> innerRaw = new HashMap<>();
        innerRaw.put("empty", Collections.emptySet());

        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("my.Mapping", innerRaw);

        ConfigMappingNames cmn = new ConfigMappingNames(src);
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("my.Mapping");

        boolean result = cmn.hasAnyName(inner, "empty", Arrays.asList("empty.something"));
        assertFalse(result);
    }

    /* -------------------------------------------------------------
     * 5. Star‑key specific handling
     * ------------------------------------------------------------- */
    @Test
    public void constructorKeepsStarKeyEntry() {
        // The key "*", which contains a star, should be stored and later retrievable.
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "*", "any");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("my.Mapping");
        PropertyName starKey = PropertyName.name("*");
        assertTrue("Star key must be present", inner.containsKey(starKey));
        assertEquals(1, inner.get(starKey).size());
        assertEquals(PropertyName.name("any"), inner.get(starKey).get(0));
    }

    @Test
    public void hasAnyNameWithStarKeyWorksLikeRegularKey() {
        Map<String, Map<String, Set<String>>> src = mapOf("my.Mapping", "*", "value");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        // Using rootPath = "" (so the overload with rootPath is exercised)
        boolean result = cmn.hasAnyName("my.Mapping", null, "*", Arrays.asList("*value"));
        // The runtime name "*value" starts with "*" and the inner list contains PropertyName("value")
        // after the star is stripped by the algorithm, so it should be true.
        assertTrue(result);
    }

    /* -------------------------------------------------------------
     * 6. Missing mapping (outer key) handling
     * ------------------------------------------------------------- */
    @Test
    public void hasAnyNameWithMissingOuterMappingReturnsFalse() {
        Map<String, Map<String, Set<String>>> src = mapOf("existing.Mapping", "key", "val");
        ConfigMappingNames cmn = new ConfigMappingNames(src);

        boolean result = cmn.hasAnyName("non.existing.Mapping", null, "key", Arrays.asList("key.val"));
        assertFalse(result);
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to build a ConfigMappingNames instance from a raw map.
     */
    private ConfigMappingNames buildConfigMappingNames(Map<String, Map<String, Set<String>>> raw) {
        return new ConfigMappingNames(raw);
    }

    @Test
    public void testGetNamesBasicTransformation() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", new HashSet<>(Arrays.asList("value1", "value2")));
        inner.put("star.*", new HashSet<>(Collections.singletonList("any")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("my.mapping", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);
        Map<String, Map<PropertyName, List<PropertyName>>> names = cn.getNames();

        assertNotNull(names);
        assertTrue(names.containsKey("my.mapping"));
        Map<PropertyName, List<PropertyName>> mapping = names.get("my.mapping");
        // check normal key
        PropertyName normalKey = PropertyName.name("my.prop");
        assertTrue(mapping.containsKey(normalKey));
        List<PropertyName> normalVals = mapping.get(normalKey);
        assertEquals(2, normalVals.size());
        assertTrue(normalVals.contains(PropertyName.name("value1")));
        assertTrue(normalVals.contains(PropertyName.name("value2")));

        // check star key – it should be present and contain the single value
        PropertyName starKey = PropertyName.name("star.*");
        assertTrue(mapping.containsKey(starKey));
        List<PropertyName> starVals = mapping.get(starKey);
        assertEquals(1, starVals.size());
        assertEquals(PropertyName.name("any"), starVals.get(0));
    }

    /* ----------------------------------------------------------------------
     * Tests for the inner overload: hasAnyName(Map<PropertyName,…>,String,Iterable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyNameInnerSimpleMatch() {
        // Build the inner map manually
        Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
        PropertyName key = PropertyName.name("my.path");
        inner.put(key, Arrays.asList(PropertyName.name("value1"), PropertyName.name("value2")));

        ConfigMappingNames cn = buildConfigMappingNames(Collections.emptyMap()); // dummy, we call the inner method directly

        boolean result = cn.hasAnyName(inner, "my.path", Arrays.asList("my.path.value1", "other"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameInnerNoMatchBecausePathMissing() {
        Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
        inner.put(PropertyName.name("my.path"), Collections.singletonList(PropertyName.name("value")));

        ConfigMappingNames cn = buildConfigMappingNames(Collections.emptyMap());

        // path does not exist in the map
        boolean result = cn.hasAnyName(inner, "unknown.path", Collections.singletonList("unknown.path.value"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameInnerEmptyList() {
        Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
        inner.put(PropertyName.name("my.path"), Collections.emptyList());

        ConfigMappingNames cn = buildConfigMappingNames(Collections.emptyMap());

        boolean result = cn.hasAnyName(inner, "my.path", Collections.singletonList("my.path.value"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameInnerNameDoesNotStartWithPath() {
        Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
        inner.put(PropertyName.name("my.path"), Collections.singletonList(PropertyName.name("value")));

        ConfigMappingNames cn = buildConfigMappingNames(Collections.emptyMap());

        // name does not start with the supplied path – should be ignored
        boolean result = cn.hasAnyName(inner, "my.path", Collections.singletonList("other.value"));
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for the full overload: hasAnyName(String,String,String,Iterable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyNameFullMatchWithoutRootPath() {
        // Build raw map where mapping "A" has a property name "sub.prop"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", new HashSet<>(Collections.singleton("value")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("A", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // rootPath is null → delegate to inner overload
        boolean result = cn.hasAnyName("A", null, "sub.prop", Collections.singletonList("sub.prop.value"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameFullMatchWithRootPathExact() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", new HashSet<>(Collections.singleton("value")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("B", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // rootPath equals path → mappingName is empty PropertyName
        boolean result = cn.hasAnyName("B", "root", "root", Collections.singletonList("root.value"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameFullMatchWithRootPathAndDotSeparator() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("child.prop", new HashSet<>(Collections.singleton("val")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("C", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // path = "root.child.prop", rootPath = "root"
        boolean result = cn.hasAnyName("C", "root", "root.child.prop", Collections.singletonList("root.child.prop.val"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameFullMatchWithRootPathAndBracketSeparator() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("[0].prop", new HashSet<>(Collections.singleton("v")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("D", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // path = "root[0].prop", rootPath = "root"
        boolean result = cn.hasAnyName("D", "root", "root[0].prop", Collections.singletonList("root[0].prop.v"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameFullNoMatchBecausePathDoesNotStartWithRootPath() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("something", new HashSet<>(Collections.singleton("val")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("E", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // path does not start with rootPath → false
        boolean result = cn.hasAnyName("E", "root", "other.path", Collections.singletonList("other.path.val"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameFullNoMatchBecauseNextCharAfterRootPathIsInvalid() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("invalid", new HashSet<>(Collections.singleton("val")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("F", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // rootPath = "root", path = "rootX.something" → character after rootPath is 'X' (invalid)
        boolean result = cn.hasAnyName("F", "root", "rootX.something", Collections.singletonList("rootX.something.val"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameFullMappingNotPresent() {
        ConfigMappingNames cn = buildConfigMappingNames(Collections.emptyMap());

        boolean result = cn.hasAnyName("nonexistent", "root", "root.path", Collections.singletonList("root.path.val"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameFullStarKeyPriority() {
        // Build a map that contains a star key and a normal key
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("*", new HashSet<>(Collections.singleton("anyValue")));
        inner.put("specific", new HashSet<>(Collections.singleton("specValue")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("G", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // The star key should be found when we look for the empty path (rootPath == path)
        boolean starMatch = cn.hasAnyName("G", "root", "root", Collections.singletonList("root.anyValue"));
        assertTrue(starMatch);

        // Normal key still works
        boolean specificMatch = cn.hasAnyName("G", "root", "root.specific", Collections.singletonList("root.specific.specValue"));
        assertTrue(specificMatch);
    }

    @Test
    public void testHasAnyNameFullNameStartsWithPathButNotInMapping() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("present", new HashSet<>(Collections.singleton("value")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("H", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // Runtime name starts with the path but the derived PropertyName is missing in the mapping list
        boolean result = cn.hasAnyName("H", null, "present", Collections.singletonList("present.notInMapping"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameFullNameDoesNotStartWithPath() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("path", new HashSet<>(Collections.singleton("value")));

        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        raw.put("I", inner);

        ConfigMappingNames cn = buildConfigMappingNames(raw);

        // Runtime name does not start with the supplied path – should be ignored → false
        boolean result = cn.hasAnyName("I", null, "path", Collections.singletonList("other.path.value"));
        assertFalse(result);
    }
}

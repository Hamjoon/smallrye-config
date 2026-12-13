package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingNamesTest {

    /* ----------------------------------------------------------------------
     * Helper methods to build the input structure used by many tests
     * ---------------------------------------------------------------------- */
    private static Map<String, Map<String, Set<String>>> buildSimpleInput() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();

        // mapping class name -> (property name -> set of mapped names)
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo", new HashSet<>(Arrays.asList("foo", "foo.bar")));
        inner.put("bar", new HashSet<>(Collections.singletonList("bar")));
        outer.put("my.Mapping", inner);

        return outer;
    }

    private static ConfigMappingNames createFromSimpleInput() {
        return new ConfigMappingNames(buildSimpleInput());
    }

    /* ----------------------------------------------------------------------
     * 1.  Test the constructor and getNames()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetNames() {
        ConfigMappingNames cn = createFromSimpleInput();

        Map<String, Map<PropertyName, List<PropertyName>>> names = cn.getNames();

        // Outer map must contain the mapping class name
        assertThat(names.keySet(), contains("my.Mapping"));

        Map<PropertyName, List<PropertyName>> inner = names.get("my.Mapping");
        assertNotNull(inner);

        // Verify that the keys are PropertyName objects with the correct string values
        PropertyName fooKey = PropertyName.name("foo");
        PropertyName barKey = PropertyName.name("bar");
        assertTrue(inner.containsKey(fooKey));
        assertTrue(inner.containsKey(barKey));

        // Verify list contents (order is insertion order)
        List<PropertyName> fooList = inner.get(fooKey);
        assertThat(fooList, contains(PropertyName.name("foo"), PropertyName.name("foo.bar")));

        List<PropertyName> barList = inner.get(barKey);
        assertThat(barList, contains(PropertyName.name("bar")));
    }

    /* ----------------------------------------------------------------------
     * 2.  hasAnyName(String, String, String, Iterable) – basic negative cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_NoMappingFound() {
        ConfigMappingNames cn = createFromSimpleInput();
        boolean result = cn.hasAnyName("non.Existent", null, "any", Arrays.asList("any"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_RootPathNullOrEmpty() {
        ConfigMappingNames cn = createFromSimpleInput();

        // rootPath == null – should delegate to the simple overload
        boolean resultNull = cn.hasAnyName("my.Mapping", null, "foo", Arrays.asList("foo"));
        assertTrue(resultNull);

        // rootPath == "" – same behaviour
        boolean resultEmpty = cn.hasAnyName("my.Mapping", "", "foo", Arrays.asList("foo"));
        assertTrue(resultEmpty);
    }

    @Test
    public void testHasAnyName_RootPathDoesNotMatch() {
        ConfigMappingNames cn = createFromSimpleInput();

        // rootPath is different from the beginning of path → false
        boolean result = cn.hasAnyName("my.Mapping", "differentRoot", "differentRoot.foo", Arrays.asList("differentRoot.foo"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_PathNotStartingWithRootPathSeparator() {
        ConfigMappingNames cn = createFromSimpleInput();

        // rootPath matches but next char after rootPath is not '.' or '['
        boolean result = cn.hasAnyName("my.Mapping", "foo", "foobar", Arrays.asList("foobar"));
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 3.  hasAnyName – path equals rootPath
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_PathEqualsRootPath_MatchFound() {
        ConfigMappingNames cn = createFromSimpleInput();

        // rootPath == path, mapping name key is "" (empty PropertyName)
        boolean result = cn.hasAnyName("my.Mapping", "foo", "foo", Arrays.asList("foo"));
        // In our simple input there is no entry for the empty key, so false
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 4.  hasAnyName – path with '.' separator after rootPath
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_WithDotSeparator_Matching() {
        ConfigMappingNames cn = createFromSimpleInput();

        // rootPath = "my", path = "my.foo"
        boolean result = cn.hasAnyName("my.Mapping", "my", "my.foo", Arrays.asList("my.foo"));
        // Mapping key after rootPath is "foo" → should match
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_WithDotSeparator_NoMatching() {
        ConfigMappingNames cn = createFromSimpleInput();

        boolean result = cn.hasAnyName("my.Mapping", "my", "my.unknown", Arrays.asList("my.unknown"));
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 5.  hasAnyName – path with '[' separator (collection syntax)
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_WithBracketSeparator_Matching() {
        ConfigMappingNames cn = createFromSimpleInput();

        // Simulate a collection element: rootPath = "list", path = "list[0].foo"
        boolean result = cn.hasAnyName("my.Mapping",
                "list", "list[0].foo",
                Arrays.asList("list[0].foo"));
        // No mapping for "list[0].foo" exists in our simple input → false
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 6.  hasAnyName – inner overload (Map, String, Iterable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_InnerMethod_Matching() {
        ConfigMappingNames cn = createFromSimpleInput();

        // Access the internal map directly (same package)
        Map<PropertyName, List<PropertyName>> inner = cn.getNames().get("my.Mapping");
        assertNotNull(inner);

        boolean result = cn.hasAnyName(inner, "foo", Arrays.asList("foo", "foo.bar"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_InnerMethod_NoMatch() {
        ConfigMappingNames cn = createFromSimpleInput();

        Map<PropertyName, List<PropertyName>> inner = cn.getNames().get("my.Mapping");
        assertNotNull(inner);

        boolean result = cn.hasAnyName(inner, "nonexistent", Arrays.asList("nonexistent"));
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 7.  Edge case – empty inner structures
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_EmptyMappings() {
        // Build a ConfigMappingNames with an empty outer map
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());

        boolean result = cn.hasAnyName("any", null, "any", Arrays.asList("any"));
        assertFalse(result);
    }

    /* ----------------------------------------------------------------------
     * 8.  Edge case – null element inside the iterable of names
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testHasAnyName_NullElementInNamesThrowsNPE() {
        ConfigMappingNames cn = createFromSimpleInput();

        // The iterable contains a null; the implementation will call name.startsWith(...)
        // which throws NPE.
        cn.hasAnyName("my.Mapping", null, "foo", Arrays.asList("foo", null));
    }

    /* ----------------------------------------------------------------------
     * 9.  Verify star‑key priority does not break lookup
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructor_StarKeyPriority() {
        // Build input where a key contains '*'
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("*", new HashSet<>(Collections.singletonList("any"));
        outer.put("star.Mapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(outer);
        Map<PropertyName, List<PropertyName>> map = cn.getNames().get("star.Mapping");
        assertNotNull(map);

        // The star key should be present and its list contain the mapped value
        PropertyName starKey = PropertyName.name("*");
        assertTrue(map.containsKey(starKey));
        assertThat(map.get(starKey), contains(PropertyName.name("any")));
    }

    /* ----------------------------------------------------------------------
     * 10.  Comprehensive scenario mixing rootPath, path, and multiple runtime names
     * ---------------------------------------------------------------------- */
    @Test
    public void testHasAnyName_ComplexScenario() {
        // Build a richer input
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();

        Map<String, Set<String>> inner = new HashMap<>();
        // key "servers" maps to two server names
        inner.put("servers", new HashSet<>(Arrays.asList("servers[0].host", "servers[1].host")));
        outer.put("my.Complex", inner);

        ConfigMappingNames cn = new ConfigMappingNames(outer);

        // rootPath = "my", path = "my.servers[0].host"
        Iterable<String> runtimeNames = Arrays.asList(
                "my.servers[0].host",
                "my.servers[1].host",
                "my.other"
        );

        boolean result = cn.hasAnyName("my.Complex", "my", "my.servers[0].host", runtimeNames);
        assertTrue(result);

        // Change runtime names to a non‑matching one
        boolean result2 = cn.hasAnyName("my.Complex", "my", "my.servers[0].host", Collections.singletonList("my.unrelated"));
        assertFalse(result2);
    }
}

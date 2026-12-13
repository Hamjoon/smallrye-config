package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to create a ConfigMappingNames instance from a simple literal description.
     * The structure is:
     *   mappingClassName -> (propertyKey -> set of propertyValues)
     */
    private ConfigMappingNames createConfigMappingNames(Map<String, Map<String, Set<String>>> data) {
        return new ConfigMappingNames(data);
    }

    @Test
    public void testConstructorAndGetNames_simpleStructure() {
        // mapping class "MyConfig" with one key "my.prop" containing two values
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", new HashSet<>(Arrays.asList("my.prop.one", "my.prop.two")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("MyConfig", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);
        Map<String, Map<PropertyName, List<PropertyName>>> names = cmn.getNames();

        // Verify outer key
        assertTrue(names.containsKey("MyConfig"));
        Map<PropertyName, List<PropertyName>> innerMap = names.get("MyConfig");

        // Verify inner key conversion to PropertyName
        PropertyName key = PropertyName.name("my.prop");
        assertTrue(innerMap.containsKey(key));

        // Verify values are stored as PropertyName list preserving all entries
        List<PropertyName> values = innerMap.get(key);
        assertEquals(2, values.size());
        assertTrue(values.contains(PropertyName.name("my.prop.one")));
        assertTrue(values.contains(PropertyName.name("my.prop.two")));
    }

    @Test
    public void testConstructor_starKeyPriority() {
        // Two keys: normal "a.b" and wildcard "a.*"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("a.b", new HashSet<>(Collections.singletonList("a.b.value")));
        inner.put("a.*", new HashSet<>(Collections.singletonList("a.*.value")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("WildcardConfig", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);
        Map<PropertyName, List<PropertyName>> map = cmn.getNames().get("WildcardConfig");

        // Both keys must be present and contain their respective values
        PropertyName normalKey = PropertyName.name("a.b");
        PropertyName starKey = PropertyName.name("a.*");

        assertNotNull(map.get(normalKey));
        assertNotNull(map.get(starKey));

        assertEquals(Collections.singletonList(PropertyName.name("a.b.value")), map.get(normalKey));
        assertEquals(Collections.singletonList(PropertyName.name("a.*.value")), map.get(starKey));
    }

    @Test
    public void testHasAnyName_rootPathEmpty_delegatesToSimpleMethod_true() {
        // Build mapping: class "Simple", path "foo.bar" -> values ["foo.bar.one", "foo.bar.two"]
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo.bar", new HashSet<>(Arrays.asList("foo.bar.one", "foo.bar.two")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Simple", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // Names iterable contains a matching runtime name
        List<String> runtimeNames = Arrays.asList("foo.bar.one", "unrelated");

        // rootPath is empty, path is "foo.bar"
        boolean result = cmn.hasAnyName("Simple", "", "foo.bar", runtimeNames);
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_rootPathEmpty_delegatesToSimpleMethod_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo.bar", new HashSet<>(Collections.singleton("foo.bar.one")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Simple", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        List<String> runtimeNames = Collections.singletonList("different.name");

        boolean result = cmn.hasAnyName("Simple", null, "foo.bar", runtimeNames);
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_withRootPath_pathEqualsRootPath_true() {
        // Mapping for class "Rooted" with empty key (i.e., root) containing value "value"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", new HashSet<>(Collections.singleton("value")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Rooted", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // rootPath = "root", path = "root" (same length)
        List<String> runtimeNames = Collections.singletonList("root.value");
        boolean result = cmn.hasAnyName("Rooted", "root", "root", runtimeNames);
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_withRootPath_pathStartsWithRootAndDot_true() {
        // Mapping: key "sub.prop" -> values ["sub.prop.one"]
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", new HashSet<>(Collections.singleton("sub.prop.one")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Rooted", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // rootPath = "root", path = "root.sub.prop"
        List<String> runtimeNames = Collections.singletonList("root.sub.prop.one");
        boolean result = cmn.hasAnyName("Rooted", "root", "root.sub.prop", runtimeNames);
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_withRootPath_pathStartsWithRootAndBracket_true() {
        // Mapping: key "list[0]" -> values ["list[0].value"]
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("list[0]", new HashSet<>(Collections.singleton("list[0].value")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Rooted", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // rootPath = "root", path = "root.list[0]"
        List<String> runtimeNames = Collections.singletonList("root.list[0].value");
        boolean result = cmn.hasAnyName("Rooted", "root", "root.list[0]", runtimeNames);
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_withRootPath_pathDoesNotMatchRoot_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("any", new HashSet<>(Collections.singleton("any.value")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Rooted", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // rootPath = "root", path = "different.path"
        List<String> runtimeNames = Collections.singletonList("different.path.value");
        boolean result = cmn.hasAnyName("Rooted", "root", "different.path", runtimeNames);
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_withRootPath_noMatchingMappingNames_false() {
        // Mapping key "exists" but we will query a different key
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("exists", new HashSet<>(Collections.singleton("exists.value")));

        Map<String, Map<String, Set<String>>> root = new HashMap<>();
        root.put("Rooted", inner);

        ConfigMappingNames cmn = createConfigMappingNames(root);

        // rootPath = "root", path = "root.missing"
        List<String> runtimeNames = Collections.singletonList("root.missing.value");
        boolean result = cmn.hasAnyName("Rooted", "root", "root.missing", runtimeNames);
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_overload_true() {
        // Directly test the protected overload with a prepared mappings map
        PropertyName key = PropertyName.name("alpha.beta");
        List<PropertyName> values = new ArrayList<>();
        values.add(PropertyName.name("alpha.beta.one"));
        values.add(PropertyName.name("alpha.beta.two"));

        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(key, values);

        List<String> runtimeNames = Arrays.asList("alpha.beta.one", "other.name");
        ConfigMappingNames cmn = createConfigMappingNames(Collections.emptyMap()); // dummy, we only need the method

        boolean result = cmn.hasAnyName(mappings, "alpha.beta", runtimeNames);
        assertTrue(result);
    }

    @Test
    public void testHasAnyName_overload_false_noPrefix() {
        PropertyName key = PropertyName.name("alpha.beta");
        List<PropertyName> values = Collections.singletonList(PropertyName.name("alpha.beta.one"));

        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(key, values);

        List<String> runtimeNames = Collections.singletonList("different.prefix");
        ConfigMappingNames cmn = createConfigMappingNames(Collections.emptyMap());

        boolean result = cmn.hasAnyName(mappings, "alpha.beta", runtimeNames);
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_overload_false_emptyMappingList() {
        PropertyName key = PropertyName.name("empty");
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(key, new ArrayList<>()); // empty list

        List<String> runtimeNames = Collections.singletonList("empty.value");
        ConfigMappingNames cmn = createConfigMappingNames(Collections.emptyMap());

        boolean result = cmn.hasAnyName(mappings, "empty", runtimeNames);
        assertFalse(result);
    }

    @Test
    public void testHasAnyName_missingClass_returnsFalse() {
        // No mapping for class "Missing"
        ConfigMappingNames cmn = createConfigMappingNames(Collections.emptyMap());
        List<String> runtimeNames = Collections.singletonList("any.name");
        boolean result = cmn.hasAnyName("Missing", "root", "root.path", runtimeNames);
        assertFalse(result);
    }
}

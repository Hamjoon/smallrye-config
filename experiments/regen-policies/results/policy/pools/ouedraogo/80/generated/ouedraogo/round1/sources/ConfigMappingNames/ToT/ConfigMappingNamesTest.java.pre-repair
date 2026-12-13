package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper method to build the raw map structure required by the {@link ConfigMappingNames} constructor.
     */
    private static Map<String, Map<String, Set<String>>> rawMap(Object... entries) {
        // entries must be a flat list: mappingClass, key, value1, value2, ..., key, value...
        Map<String, Map<String, Set<String>>> result = new HashMap<>();
        int i = 0;
        while (i < entries.length) {
            String mappingClass = (String) entries[i++];
            Map<String, Set<String>> inner = new HashMap<>();
            while (i < entries.length && entries[i] instanceof String && !(entries[i + 1] instanceof Set)) {
                String key = (String) entries[i++];
                @SuppressWarnings("unchecked")
                Set<String> values = (Set<String>) entries[i++];
                inner.put(key, values);
            }
            result.put(mappingClass, inner);
        }
        return result;
    }

    @Test
    public void constructorTransformsRawMapCorrectly() {
        // raw input: mapping class "my.Mapping", key "foo" -> {"a","b"}, key "bar" -> {"c"}
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo", new HashSet<>(Arrays.asList("a", "b")));
        inner.put("bar", new HashSet<>(Collections.singletonList("c")));
        raw.put("my.Mapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(raw);
        Map<String, Map<PropertyName, List<PropertyName>>> transformed = cn.getNames();

        assertTrue(transformed.containsKey("my.Mapping"));
        Map<PropertyName, List<PropertyName>> map = transformed.get("my.Mapping");

        // verify that the key "foo" has two PropertyNames "a" and "b"
        PropertyName fooKey = PropertyName.name("foo");
        assertTrue(map.containsKey(fooKey));
        List<PropertyName> fooValues = map.get(fooKey);
        assertEquals(2, fooValues.size());
        assertTrue(fooValues.contains(PropertyName.name("a")));
        assertTrue(fooValues.contains(PropertyName.name("b")));

        // verify that the key "bar" has one PropertyName "c"
        PropertyName barKey = PropertyName.name("bar");
        assertTrue(map.containsKey(barKey));
        List<PropertyName> barValues = map.get(barKey);
        assertEquals(1, barValues.size());
        assertTrue(barValues.contains(PropertyName.name("c")));
    }

    @Test
    public void hasAnyNameSimpleCase_NoRootPath_MatchFound() {
        // Build a mapping where path "my.path" maps to property names "prop1" and "prop2"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.path", new HashSet<>(Arrays.asList("prop1", "prop2")));
        raw.put("TestMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(raw);

        // Runtime config names contain a matching entry
        List<String> runtimeNames = Arrays.asList("my.path.prop1", "other.name");

        assertTrue(cn.hasAnyName("TestMapping", null, "my.path", runtimeNames));
    }

    @Test
    public void hasAnyNameSimpleCase_NoRootPath_NoMatch() {
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.path", new HashSet<>(Collections.singleton("prop1")));
        raw.put("TestMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        List<String> runtimeNames = Collections.singletonList("my.path.other");

        assertFalse(cn.hasAnyName("TestMapping", "", "my.path", runtimeNames));
    }

    @Test
    public void hasAnyNameWithRootPath_ExactRootMatch() {
        // rootPath = "root", path = "root"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // empty string after rootPath corresponds to name("")
        inner.put("", new HashSet<>(Collections.singleton("value")));
        raw.put("RootMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        List<String> runtimeNames = Collections.singletonList("root"); // matches the empty mapping name

        assertTrue(cn.hasAnyName("RootMapping", "root", "root", runtimeNames));
    }

    @Test
    public void hasAnyNameWithRootPath_DotSeparator() {
        // rootPath = "root", path = "root.sub"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub", new HashSet<>(Collections.singleton("prop")));
        raw.put("RootMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        List<String> runtimeNames = Collections.singletonList("root.sub.prop");

        assertTrue(cn.hasAnyName("RootMapping", "root", "root.sub", runtimeNames));
    }

    @Test
    public void hasAnyNameWithRootPath_CollectionBracket() {
        // rootPath = "root", path = "root[0]"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("[0]", new HashSet<>(Collections.singleton("elem")));
        raw.put("RootMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        List<String> runtimeNames = Collections.singletonList("root[0].elem");

        assertTrue(cn.hasAnyName("RootMapping", "root", "root[0]", runtimeNames));
    }

    @Test
    public void hasAnyNameWithRootPath_MismatchRootPath() {
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub", new HashSet<>(Collections.singleton("prop")));
        raw.put("RootMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        // path does not start with rootPath -> should be false
        assertFalse(cn.hasAnyName("RootMapping", "differentRoot", "differentRoot.sub", Collections.singletonList("differentRoot.sub.prop")));
    }

    @Test
    public void hasAnyNameWhenMappingDoesNotExist_ReturnsFalse() {
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());
        assertFalse(cn.hasAnyName("NonExisting", null, "any.path", Collections.singletonList("any.path.prop")));
    }

    @Test
    public void hasAnyNameWhenMappingNameListMissing_ReturnsFalse() {
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("present", new HashSet<>(Collections.singleton("value")));
        raw.put("TestMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        // Query a different path that exists in the map but has no associated property names
        assertFalse(cn.hasAnyName("TestMapping", null, "absent", Collections.singletonList("absent.something")));
    }

    @Test
    public void internalHasAnyNameMethod_MatchFound() {
        // Directly test the overloaded method that receives the already‑converted map.
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("path", new HashSet<>(Collections.singleton("prop")));
        raw.put("MyMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        Map<PropertyName, List<PropertyName>> mappings = cn.getNames().get("MyMapping");
        assertNotNull(mappings);

        // Should find a match for "path.prop"
        assertTrue(cn.hasAnyName(mappings, "path", Collections.singletonList("path.prop")));
    }

    @Test
    public void internalHasAnyNameMethod_NoMatch() {
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("path", new HashSet<>(Collections.singleton("prop")));
        raw.put("MyMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        Map<PropertyName, List<PropertyName>> mappings = cn.getNames().get("MyMapping");
        assertNotNull(mappings);

        // Runtime name does not start with the searched path
        assertFalse(cn.hasAnyName(mappings, "path", Collections.singletonList("other.path.prop")));
    }

    @Test
    public void constructorHandlesStarKeyPriority() {
        // The star key should be stored like any other key; the implementation moves it to the end
        // of the map iteration, but because we use a HashMap the order is not observable.
        // The test ensures that the star key is present and its values are correctly recorded.
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("*", new HashSet<>(Collections.singleton("any")));
        raw.put("StarMapping", inner);
        ConfigMappingNames cn = new ConfigMappingNames(raw);

        Map<PropertyName, List<PropertyName>> map = cn.getNames().get("StarMapping");
        assertNotNull(map);
        PropertyName starKey = PropertyName.name("*");
        assertTrue(map.containsKey(starKey));
        List<PropertyName> values = map.get(starKey);
        assertEquals(1, values.size());
        assertEquals(PropertyName.name("any"), values.get(0));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to build the input structure required by {@link ConfigMappingNames}'s constructor.
     */
    private static Map<String, Map<String, Set<String>>> buildInput() {
        Map<String, Map<String, Set<String>>> input = new HashMap<>();

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo", new HashSet<>(Arrays.asList("bar", "baz")));
        inner.put("*star", new HashSet<>(Collections.singletonList("starVal")));
        input.put("my.Mapping", inner);

        return input;
    }

    @Test
    public void constructorShouldConvertStringMapsToPropertyNameStructures() {
        Map<String, Map<String, Set<String>>> source = buildInput();

        ConfigMappingNames cn = new ConfigMappingNames(source);
        Map<String, Map<PropertyName, List<PropertyName>>> names = cn.getNames();

        // top‑level key present
        assertTrue(names.containsKey("my.Mapping"));
        Map<PropertyName, List<PropertyName>> inner = names.get("my.Mapping");

        // regular key "foo"
        PropertyName fooKey = PropertyName.name("foo");
        assertTrue(inner.containsKey(fooKey));
        List<PropertyName> fooValues = inner.get(fooKey);
        assertThat(fooValues, containsInAnyOrder(PropertyName.name("bar"), PropertyName.name("baz")));

        // star key "*star" must also be present
        PropertyName starKey = PropertyName.name("*star");
        assertTrue(inner.containsKey(starKey));
        List<PropertyName> starValues = inner.get(starKey);
        assertThat(starValues, contains(PropertyName.name("starVal")));
    }

    @Test
    public void getNamesReturnsLiveReference() {
        Map<String, Map<String, Set<String>>> source = buildInput();
        ConfigMappingNames cn = new ConfigMappingNames(source);
        Map<String, Map<PropertyName, List<PropertyName>>> names = cn.getNames();

        // modify the returned map and verify the original object reflects the change
        names.put("new.Mapping", new HashMap<>());
        assertTrue(cn.getNames().containsKey("new.Mapping"));
    }

    // ----------------------------------------------------------------------
    // Tests for hasAnyName(String, String, String, Iterable<String>)
    // ----------------------------------------------------------------------

    @Test
    public void hasAnyNameSimpleCaseMatches() {
        // rootPath == null triggers the simple overload
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("config", new HashSet<>(Collections.singletonList("value")));
        source.put("A", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        boolean result = cn.hasAnyName("A", null, "config", Collections.singletonList("config.value"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameSimpleCaseNoMatch() {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("config", new HashSet<>(Collections.singletonList("value")));
        source.put("A", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        boolean result = cn.hasAnyName("A", "", "config", Collections.singletonList("other.value"));
        assertFalse(result);
    }

    @Test
    public void hasAnyNameRootPathDoesNotMatchReturnsFalse() {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("path", new HashSet<>(Collections.singletonList("value")));
        source.put("B", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        // rootPath is "root" but path starts with "different"
        boolean result = cn.hasAnyName("B", "root", "different", Collections.singletonList("different.value"));
        assertFalse(result);
    }

    @Test
    public void hasAnyNameRootPathMatchesEmptyRemainingPath() {
        // mapping contains an entry for the empty property name
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", new HashSet<>(Collections.singletonList("leaf")));
        source.put("C", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        // rootPath equals path, so we look for an empty PropertyName key
        boolean result = cn.hasAnyName("C", "root", "root", Collections.singletonList("root.leaf"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameRootPathMatchesWithDotSeparator() {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub", new HashSet<>(Collections.singletonList("value")));
        source.put("D", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        // rootPath = "root", path = "root.sub"
        boolean result = cn.hasAnyName("D", "root", "root.sub", Collections.singletonList("root.sub.value"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameRootPathMatchesWithBracketSeparator() {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("[0]", new HashSet<>(Collections.singletonList("value")));
        source.put("E", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        // rootPath = "root", path = "root[0]"
        boolean result = cn.hasAnyName("E", "root", "root[0]", Collections.singletonList("root[0].value"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameWhenMappingNamesListIsMissingReturnsFalse() {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // No entry for "missing"
        inner.put("present", new HashSet<>(Collections.singletonList("value")));
        source.put("F", inner);
        ConfigMappingNames cn = new ConfigMappingNames(source);

        boolean result = cn.hasAnyName("F", "root", "root.missing", Collections.singletonList("root.missing.value"));
        assertFalse(result);
    }

    // ----------------------------------------------------------------------
    // Tests for hasAnyName(Map<PropertyName, List<PropertyName>>, String, Iterable<String>)
    // ----------------------------------------------------------------------

    @Test
    public void hasAnyNameSimpleOverloadMatches() {
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(PropertyName.name("path"), Arrays.asList(PropertyName.name("value1"), PropertyName.name("value2")));

        boolean result = new ConfigMappingNames(Collections.emptyMap())
                .hasAnyName(mappings, "path", Arrays.asList("path.value2", "other"));
        assertTrue(result);
    }

    @Test
    public void hasAnyNameSimpleOverloadNoMatchWhenListEmpty() {
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(PropertyName.name("path"), Collections.emptyList());

        boolean result = new ConfigMappingNames(Collections.emptyMap())
                .hasAnyName(mappings, "path", Collections.singletonList("path.something"));
        assertFalse(result);
    }

    @Test
    public void hasAnyNameSimpleOverloadNoMatchWhenKeyMissing() {
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        // key "different" only
        mappings.put(PropertyName.name("different"), Collections.singletonList(PropertyName.name("value")));

        boolean result = new ConfigMappingNames(Collections.emptyMap())
                .hasAnyName(mappings, "path", Collections.singletonList("path.value"));
        assertFalse(result);
    }
}

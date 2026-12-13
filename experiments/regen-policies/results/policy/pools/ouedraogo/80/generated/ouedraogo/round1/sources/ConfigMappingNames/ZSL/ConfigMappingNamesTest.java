package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Helper to create a ConfigMappingNames instance with a single mapping.
     *
     * @param mappingClass   the class name used as the outer map key
     * @param key            the property name key (relative to the mapping)
     * @param values         the set of runtime configuration names associated with the key
     * @return a new ConfigMappingNames instance
     */
    private ConfigMappingNames createMapping(String mappingClass, String key, Set<String> values) {
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(key, values);
        source.put(mappingClass, inner);
        return new ConfigMappingNames(source);
    }

    @Test
    public void testConstructorBuildsCorrectInternalStructure() {
        ConfigMappingNames cmn = createMapping("MyMapping", "my.prop", new HashSet<>(Arrays.asList("my.prop", "my.prop.sub")));

        Map<String, Map<PropertyName, List<PropertyName>>> internal = cmn.getNames();
        assertNotNull(internal);
        assertTrue(internal.containsKey("MyMapping"));

        Map<PropertyName, List<PropertyName>> innerMap = internal.get("MyMapping");
        assertNotNull(innerMap);
        PropertyName key = PropertyName.name("my.prop");
        assertTrue(innerMap.containsKey(key));

        List<PropertyName> values = innerMap.get(key);
        assertEquals(2, values.size());
        assertTrue(values.contains(PropertyName.name("my.prop")));
        assertTrue(values.contains(PropertyName.name("my.prop.sub")));
    }

    @Test
    public void testHasAnyNameSimpleCasePositive() {
        ConfigMappingNames cmn = createMapping("TestMapping", "foo", new HashSet<>(Arrays.asList("foo", "foo.bar")));

        // No rootPath, simple call
        boolean result = cmn.hasAnyName("TestMapping", null, "foo", Arrays.asList("foo.bar", "other"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameSimpleCaseNegative() {
        ConfigMappingNames cmn = createMapping("TestMapping", "foo", new HashSet<>(Collections.singletonList("foo")));

        boolean result = cmn.hasAnyName("TestMapping", "", "foo", Collections.singletonList("different"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWithRootPathMatchingPathAndNames() {
        // rootPath = "root", path = "root.foo"
        ConfigMappingNames cmn = createMapping("RootMapping",
                "foo", // key relative to the mapping (after root)
                new HashSet<>(Arrays.asList("root.foo", "root.foo.bar")));

        boolean result = cmn.hasAnyName("RootMapping",
                "root",          // rootPath
                "root.foo",      // path
                Arrays.asList("root.foo.bar", "root.other"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameWithRootPathPathEqualsRootPath() {
        // Mapping contains an empty key ("") to represent names directly under the root
        Map<String, Map<String, Set<String>>> source = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // Empty key maps to runtime names "root.prop"
        inner.put("", new HashSet<>(Collections.singletonList("root.prop")));
        source.put("EmptyKeyMapping", inner);
        ConfigMappingNames cmn = new ConfigMappingNames(source);

        // path equals rootPath, therefore mappingName will be name("")
        boolean result = cmn.hasAnyName("EmptyKeyMapping",
                "root",          // rootPath
                "root",          // path equal to rootPath
                Collections.singletonList("root.prop"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameRootPathMismatchReturnsFalse() {
        ConfigMappingNames cmn = createMapping("MismatchMapping", "foo", new HashSet<>(Collections.singletonList("foo")));

        // path does not start with the given rootPath
        boolean result = cmn.hasAnyName("MismatchMapping",
                "differentRoot",
                "differentRoot.foo",
                Collections.singletonList("differentRoot.foo"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameRootPathSeparatorCheckFails() {
        ConfigMappingNames cmn = createMapping("SepMapping", "foo", new HashSet<>(Collections.singletonList("foo")));

        // After rootPath, next character is neither '.' nor '['
        boolean result = cmn.hasAnyName("SepMapping",
                "root",
                "rootXfoo", // does not have '.' or '[' after rootPath length
                Collections.singletonList("rootXfoo"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWithBracketSeparator() {
        // Path uses a collection index after rootPath
        ConfigMappingNames cmn = createMapping("BracketMapping",
                "[0].name", // key after rootPath includes bracket
                new HashSet<>(Collections.singletonList("root[0].name")));

        boolean result = cmn.hasAnyName("BracketMapping",
                "root",
                "root[0].name",
                Collections.singletonList("root[0].name"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameOverloadWithMapPositive() {
        ConfigMappingNames cmn = createMapping("MapMapping", "alpha", new HashSet<>(Collections.singletonList("alpha")));

        Map<PropertyName, List<PropertyName>> innerMap = cmn.getNames().get("MapMapping");
        boolean result = cmn.hasAnyName(innerMap, "alpha", Collections.singletonList("alpha"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameOverloadWithMapNegative() {
        ConfigMappingNames cmn = createMapping("MapMapping", "beta", new HashSet<>(Collections.singletonList("beta")));

        Map<PropertyName, List<PropertyName>> innerMap = cmn.getNames().get("MapMapping");
        boolean result = cmn.hasAnyName(innerMap, "beta", Collections.singletonList("different"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWhenMappingNotPresent() {
        ConfigMappingNames cmn = createMapping("ExistingMapping", "some", new HashSet<>(Collections.singletonList("some")));

        // The mapping name "MissingMapping" does not exist
        boolean result = cmn.hasAnyName("MissingMapping", null, "some", Collections.singletonList("some"));
        assertFalse(result);
    }

    @Test
    public void testStarKeyPriorityDoesNotAffectLookup() {
        // Provide a key that contains a star; the constructor moves it but lookup should still work.
        ConfigMappingNames cmn = createMapping("StarMapping", "*", new HashSet<>(Collections.singletonList("*")));

        // The star key should be stored and retrievable
        Map<PropertyName, List<PropertyName>> innerMap = cmn.getNames().get("StarMapping");
        assertNotNull(innerMap);
        assertTrue(innerMap.containsKey(PropertyName.name("*")));
        assertTrue(innerMap.get(PropertyName.name("*")).contains(PropertyName.name("*")));

        // hasAnyName should find the star name when searched directly
        boolean result = cmn.hasAnyName("StarMapping", null, "*", Collections.singletonList("*"));
        assertTrue(result);
    }
}

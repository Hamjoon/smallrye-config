package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingNamesTest {

    /* -------------------------------------------------
     *  Helper methods to build the constructor input
     * ------------------------------------------------- */

    private ConfigMappingNames createEmptyConfigMappingNames() {
        return new ConfigMappingNames(Collections.emptyMap());
    }

    private ConfigMappingNames createSimpleConfigMappingNames() {
        // {"MyClass" -> {"my.prop" -> {"my.prop.value1","my.prop.value2"}}}
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        Set<String> values = new HashSet<>(Arrays.asList("my.prop.value1", "my.prop.value2"));
        inner.put("my.prop", values);
        raw.put("MyClass", inner);
        return new ConfigMappingNames(raw);
    }

    private ConfigMappingNames createStarKeyConfigMappingNames() {
        // {"StarClass" -> {"*": {"star.val1","star.val2"}, "regular": {"regular.val"}}}
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("*", new HashSet<>(Arrays.asList("star.val1", "star.val2")));
        inner.put("regular", new HashSet<>(Collections.singletonList("regular.val")));
        raw.put("StarClass", inner);
        return new ConfigMappingNames(raw);
    }

    /* -------------------------------------------------
     *  1. Public method signatures
     * ------------------------------------------------- */

    // public Map<String, Map<PropertyName, List<PropertyName>>> getNames()
    // package‑private boolean hasAnyName(String mapping, String rootPath,
    //                                   String path, Iterable<String> names)
    // package‑private boolean hasAnyName(Map<PropertyName, List<PropertyName>> mappings,
    //                                   String path, Iterable<String> names)

    /* -------------------------------------------------
     *  2. Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testGetNamesReturnsInternalMap() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        Map<String, Map<PropertyName, List<PropertyName>>> names = cmn.getNames();

        assertThat(names.keySet(), contains("MyClass"));
        Map<PropertyName, List<PropertyName>> inner = names.get("MyClass");
        assertNotNull(inner);

        PropertyName key = PropertyName.name("my.prop");
        assertTrue(inner.containsKey(key));
        List<PropertyName> values = inner.get(key);
        assertThat(values, containsInAnyOrder(PropertyName.name("my.prop.value1"),
                                              PropertyName.name("my.prop.value2")));
    }

    @Test
    public void testHasAnyNameSimpleNoRootPath() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();

        // rootPath == null triggers the overload that works directly with the inner map
        boolean result = cmn.hasAnyName("MyClass", null, "my.prop", Arrays.asList("my.prop.value1"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameSimpleNoMatch() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();

        boolean result = cmn.hasAnyName("MyClass", null, "my.prop", Arrays.asList("other.prop"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWithRootPathMatch() {
        // Build a mapping where the relative part after rootPath is "sub"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub", new HashSet<>(Collections.singleton("sub")));
        raw.put("TestClass", inner);
        ConfigMappingNames cmn = new ConfigMappingNames(raw);

        // rootPath = "root", full path = "root.sub"
        boolean result = cmn.hasAnyName("TestClass", "root", "root.sub",
                Arrays.asList("root.sub"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameRootPathMismatch() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();

        // rootPath does not match the beginning of path -> should be false
        boolean result = cmn.hasAnyName("MyClass", "differentRoot", "differentRoot.sub",
                Arrays.asList("differentRoot.sub"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWithBracketSeparator() {
        // Mapping that uses a collection style name: "list[0]"
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("list[0]", new HashSet<>(Collections.singleton("list[0]")));
        raw.put("BracketClass", inner);
        ConfigMappingNames cmn = new ConfigMappingNames(raw);

        // rootPath = "root", path = "root.list[0]"
        boolean result = cmn.hasAnyName("BracketClass", "root", "root.list[0]",
                Arrays.asList("root.list[0]"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameDirectMapOverloadTrue() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("MyClass");

        boolean result = cmn.hasAnyName(inner, "my.prop",
                Arrays.asList("my.prop.value1", "some.other"));
        assertTrue(result);
    }

    @Test
    public void testHasAnyNameDirectMapOverloadFalse() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("MyClass");

        boolean result = cmn.hasAnyName(inner, "my.prop",
                Arrays.asList("unrelated"));
        assertFalse(result);
    }

    /* -------------------------------------------------
     *  3. Edge case / exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorWithEmptyInput() {
        ConfigMappingNames cmn = createEmptyConfigMappingNames();
        assertTrue(cmn.getNames().isEmpty());
    }

    @Test
    public void testStarKeyIsHandledWithoutException() {
        ConfigMappingNames cmn = createStarKeyConfigMappingNames();
        Map<String, Map<PropertyName, List<PropertyName>>> names = cmn.getNames();

        // Verify both keys are present
        Map<PropertyName, List<PropertyName>> inner = names.get("StarClass");
        assertNotNull(inner);
        assertTrue(inner.containsKey(PropertyName.name("*")));
        assertTrue(inner.containsKey(PropertyName.name("regular")));

        // Verify values are correctly stored
        List<PropertyName> starValues = inner.get(PropertyName.name("*"));
        assertThat(starValues, containsInAnyOrder(PropertyName.name("star.val1"),
                                                 PropertyName.name("star.val2")));
    }

    @Test
    public void testHasAnyNameWhenMappingNotPresentReturnsFalse() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        boolean result = cmn.hasAnyName("NonExistingClass", null, "any.path",
                Arrays.asList("any.path"));
        assertFalse(result);
    }

    @Test
    public void testHasAnyNameWithEmptyNamesIterableReturnsFalse() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        boolean result = cmn.hasAnyName("MyClass", null, "my.prop",
                Collections.emptyList());
        assertFalse(result);
    }

    @Test(expected = NullPointerException.class)
    public void testHasAnyNameNullNamesIterableThrowsNPE() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        // Pass null for the iterable; the method will attempt to iterate and throw NPE
        cmn.hasAnyName("MyClass", null, "my.prop", null);
    }

    @Test(expected = NullPointerException.class)
    public void testHasAnyNameDirectMapNullNamesThrowsNPE() {
        ConfigMappingNames cmn = createSimpleConfigMappingNames();
        Map<PropertyName, List<PropertyName>> inner = cmn.getNames().get("MyClass");
        cmn.hasAnyName(inner, "my.prop", null);
    }

    @Test
    public void testHasAnyNameWhenPathEqualsRootPathAndEmptyMappingName() {
        // Build a mapping where the key is the empty string (i.e., PropertyName.name(""))
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", new HashSet<>(Collections.singleton("")));
        raw.put("EmptyKeyClass", inner);
        ConfigMappingNames cmn = new ConfigMappingNames(raw);

        // rootPath = "root", path = "root"
        boolean result = cmn.hasAnyName("EmptyKeyClass", "root", "root",
                Arrays.asList("root"));
        assertTrue(result);
    }
}

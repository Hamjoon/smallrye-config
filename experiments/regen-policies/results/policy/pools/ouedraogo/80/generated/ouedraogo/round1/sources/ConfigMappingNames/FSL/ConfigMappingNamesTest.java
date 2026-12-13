package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /** Helper to build the input structure required by the constructor. */
    private static Map<String, Map<String, Set<String>>> mapOf(String mappingClass,
                                                               String propertyKey,
                                                               String... values) {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put(propertyKey, new HashSet<>(Arrays.asList(values)));
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put(mappingClass, inner);
        return outer;
    }

    /** Simple scenario where rootPath is null – the overload that works on the inner map is exercised. */
    @Test
    public void testHasAnyNameRootPathNull_Match() {
        // Build a mapping: class "A", property "foo" → values "foo.bar", "foo.baz"
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("A", Collections.singletonMap("foo", new HashSet<>(Arrays.asList("foo.bar", "foo.baz"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        // Runtime configuration names that contain the prefix "foo."
        List<String> runtime = Arrays.asList("foo.bar", "other");

        // Should find a match because "foo.bar" is present for the property "foo"
        assertTrue(cn.hasAnyName("A", null, "foo", runtime));
    }

    @Test
    public void testHasAnyNameRootPathNull_NoMatch() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("B", Collections.singletonMap("alpha", new HashSet<>(Collections.singletonList("alpha.one"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        List<String> runtime = Collections.singletonList("beta.two");

        // No property named "beta" → should be false
        assertFalse(cn.hasAnyName("B", null, "beta", runtime));
    }

    /** Verify that when the mapping for the supplied path does not exist the method returns false. */
    @Test
    public void testHasAnyNameRootPathNull_MissingPath() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("C", Collections.singletonMap("exists", new HashSet<>(Collections.singletonList("exists.val"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        List<String> runtime = Collections.singletonList("exists.val");

        // Asking for a different path ("missing") → false
        assertFalse(cn.hasAnyName("C", null, "missing", runtime));
    }

    /** When rootPath is empty the logic falls back to the same branch as a null rootPath. */
    @Test
    public void testHasAnyNameEmptyRootPath() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("D", Collections.singletonMap("p", new HashSet<>(Collections.singletonList("p.val"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        List<String> runtime = Collections.singletonList("p.val");

        assertTrue(cn.hasAnyName("D", "", "p", runtime));
    }

    /** Path exactly equals rootPath – the internal lookup must use an empty PropertyName as key. */
    @Test
    public void testHasAnyNameRootPathExactMatch() {
        // Mapping for the empty relative path ("")
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // The key "" (empty) maps to a value "rootOnly"
        inner.put("", new HashSet<>(Collections.singletonList("rootOnly")));
        src.put("RootMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(src);

        // Runtime config name that starts with the rootPath "app"
        List<String> runtime = Collections.singletonList("app.rootOnly");

        // rootPath = "app", path = "app" (exact match)
        assertTrue(cn.hasAnyName("RootMapping", "app", "app", runtime));
    }

    /** Path is a sub‑path of rootPath separated by a dot. */
    @Test
    public void testHasAnyNameRootPathWithDotSeparator() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // Property "sub" → value "sub.value"
        inner.put("sub", new HashSet<>(Collections.singletonList("sub.value")));
        src.put("DotMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(src);

        // Runtime name "app.sub.value" should match
        List<String> runtime = Collections.singletonList("app.sub.value");

        assertTrue(cn.hasAnyName("DotMapping", "app", "app.sub", runtime));
    }

    /** Path is a sub‑path of rootPath separated by a '[' (collection index). */
    @Test
    public void testHasAnyNameRootPathWithBracketSeparator() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // Property "list[0]" → value "list[0].item"
        inner.put("list[0]", new HashSet<>(Collections.singletonList("list[0].item")));
        src.put("BracketMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(src);

        // Runtime name "cfg.list[0].item"
        List<String> runtime = Collections.singletonList("cfg.list[0].item");

        assertTrue(cn.hasAnyName("BracketMapping", "cfg", "cfg.list[0]", runtime));
    }

    /** Path does not start with the supplied rootPath – should immediately return false. */
    @Test
    public void testHasAnyNameRootPathMismatch() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("X", Collections.singletonMap("any", new HashSet<>(Collections.singletonList("any.val"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        List<String> runtime = Collections.singletonList("other.any.val");

        // rootPath = "root", path = "different" → false
        assertFalse(cn.hasAnyName("X", "root", "different", runtime));
    }

    /** After rootPath the next character is neither '.' nor '[' – method must return false. */
    @Test
    public void testHasAnyNameRootPathInvalidSeparator() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("Y", Collections.singletonMap("z", new HashSet<>(Collections.singletonList("z.val"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        List<String> runtime = Collections.singletonList("rootz.val");

        // rootPath = "root", path = "rootz" (next char after rootPath is 'z')
        assertFalse(cn.hasAnyName("Y", "root", "rootz", runtime));
    }

    /** Verify that a star‑containing key is stored correctly and can be matched. */
    @Test
    public void testStarKeyPriority() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // The key "*wild" should be treated specially
        inner.put("*wild", new HashSet<>(Arrays.asList("a", "b")));
        src.put("StarMapping", inner);

        ConfigMappingNames cn = new ConfigMappingNames(src);

        // The internal map must contain a PropertyName whose name contains '*'
        PropertyName starKey = PropertyName.name("*wild");
        assertTrue(cn.getNames().get("StarMapping").containsKey(starKey));

        // Runtime name that matches the prefix "prefix." and contains the value "a"
        List<String> runtime = Collections.singletonList("prefix.a");

        // Use rootPath = "prefix", path = "prefix.*wild"
        assertTrue(cn.hasAnyName("StarMapping", "prefix", "prefix.*wild", runtime));
    }

    /** Ensure that getNames returns an unmodifiable snapshot of the internal structure (no modification needed, just sanity check). */
    @Test
    public void testGetNamesStructure() {
        Map<String, Map<String, Set<String>>> src = new HashMap<>();
        src.put("Z", Collections.singletonMap("k", new HashSet<>(Collections.singletonList("k.val"))));

        ConfigMappingNames cn = new ConfigMappingNames(src);

        Map<String, Map<PropertyName, List<PropertyName>>> names = cn.getNames();

        assertNotNull(names);
        assertTrue(names.containsKey("Z"));
        Map<PropertyName, List<PropertyName>> inner = names.get("Z");
        assertNotNull(inner);
        PropertyName key = PropertyName.name("k");
        assertTrue(inner.containsKey(key));
        List<PropertyName> values = inner.get(key);
        assertEquals(1, values.size());
        assertEquals(PropertyName.name("k.val"), values.get(0));
    }

    /** Edge case: the mapping class does not exist – should return false without throwing. */
    @Test
    public void testHasAnyNameUnknownMapping() {
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());

        List<String> runtime = Collections.singletonList("any.name");

        assertFalse(cn.hasAnyName("NonExisting", null, "any", runtime));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConfigMappingNamesTest {

    /** 
     * List of public methods (including constructors) in {@link ConfigMappingNames}:
     * <ul>
     *   <li>public ConfigMappingNames(Map&lt;String, Map&lt;String, Set&lt;String&gt;&gt;&gt; names)</li>
     *   <li>Set&lt;PropertyName&gt; get(String mapping, String name)</li>
     * </ul>
     */

    /** 
     * Basic test: the constructor correctly builds the internal structure and {@code get}
     * returns the expected {@link PropertyName} set for an exact (non‑wildcard) mapping.
     */
    @Test
    public void testConstructorAndExactGet() {
        // Prepare nested map: mapping -> (property -> set of values)
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", new HashSet<>(Arrays.asList("value.one", "value.two")));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("myMapping", inner);

        ConfigMappingNames config = new ConfigMappingNames(outer);

        Set<PropertyName> result = config.get("myMapping", "my.prop");
        assertNotNull("Result should not be null for existing mapping/name", result);
        assertThat(result, containsInAnyOrder(
                new PropertyName("value.one"),
                new PropertyName("value.two")
        ));
    }

    /**
     * Test that a wildcard key (containing '*') is stored in the {@code anys} map
     * and can be retrieved via {@code get}.
     */
    @Test
    public void testWildcardMappingRetrieval() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.*.prop", new HashSet<>(Collections.singletonList("wild.value")));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("wildMapping", inner);

        ConfigMappingNames config = new ConfigMappingNames(outer);

        Set<PropertyName> result = config.get("wildMapping", "my.*.prop");
        assertNotNull(result);
        assertThat(result, contains(new PropertyName("wild.value")));
    }

    /**
     * When the requested property name is not present in either the exact or the wildcard
     * map, {@code get} should return {@code null}.
     */
    @Test
    public void testGetReturnsNullWhenNoMatch() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("existent.prop", new HashSet<>(Collections.singletonList("some.value")));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("someMapping", inner);

        ConfigMappingNames config = new ConfigMappingNames(outer);

        // Name not present at all
        assertNull("Should return null for unknown property name", config.get("someMapping", "unknown.prop"));
    }

    /**
     * If the outer mapping key does not exist, a {@link NullPointerException}
     * is thrown because the internal map returns {@code null} and we immediately
     * invoke {@code .get(name)} on it.
     */
    @Test(expected = NullPointerException.class)
    public void testGetThrowsNPEWhenMappingMissing() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("any.prop", new HashSet<>(Collections.singletonList("val")));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("presentMapping", inner);

        ConfigMappingNames config = new ConfigMappingNames(outer);

        // "absentMapping" is not present – should NPE
        config.get("absentMapping", "any.prop");
    }

    /**
     * Passing {@code null} to the constructor must result in a
     * {@link NullPointerException} (the constructor copies the map without a null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsNPEOnNullArgument() {
        new ConfigMappingNames(null);
    }

    /**
     * An empty outer map should be handled gracefully – any call to {@code get}
     * will result in a {@link NullPointerException} because the mapping key cannot be found.
     */
    @Test(expected = NullPointerException.class)
    public void testEmptyOuterMapBehaviour() {
        ConfigMappingNames config = new ConfigMappingNames(Collections.emptyMap());
        config.get("anyMapping", "any.name");
    }

    /**
     * Verify that an empty inner map (no property names) results in the outer mapping
     * being present but {@code get} returning {@code null} for any property name.
     */
    @Test
    public void testEmptyInnerMapReturnsNullForAnyName() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("emptyInner", Collections.emptyMap());

        ConfigMappingNames config = new ConfigMappingNames(outer);
        // No inner entries, therefore result must be null
        assertNull(config.get("emptyInner", "whatever"));
    }

    /**
     * Ensure that the conversion from {@code Set<String>} to {@code Set<PropertyName>}
     * preserves all elements and uses {@link PropertyName#equals(Object)} correctly.
     */
    @Test
    public void testToMappingNameSetConversion() throws Exception {
        // Access the private static method via reflection
        java.lang.reflect.Method method = ConfigMappingNames.Names.class
                .getDeclaredMethod("toMappingNameSet", Set.class);
        method.setAccessible(true);

        Set<String> strings = new HashSet<>(Arrays.asList("a", "b", "c"));
        @SuppressWarnings("unchecked")
        Set<PropertyName> propertyNames = (Set<PropertyName>) method.invoke(null, strings);

        assertEquals("Converted set size must match input size", strings.size(), propertyNames.size());
        for (String s : strings) {
            assertTrue("Converted set must contain PropertyName for '" + s + "'",
                    propertyNames.contains(new PropertyName(s)));
        }
    }

    /**
     * Verify that when both exact and wildcard entries exist for the same mapping,
     * the exact entry takes precedence (the {@code names} map is consulted before {@code anys}).
     */
    @Test
    public void testExactPrecedenceOverWildcard() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("exact.prop", new HashSet<>(Collections.singletonList("exact.value")));
        inner.put("wild.*.prop", new HashSet<>(Collections.singletonList("wild.value")));

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("mixedMapping", inner);

        ConfigMappingNames config = new ConfigMappingNames(outer);

        // Exact match should return the exact set, not the wildcard one
        Set<PropertyName> result = config.get("mixedMapping", "exact.prop");
        assertNotNull(result);
        assertThat(result, contains(new PropertyName("exact.value")));

        // Wildcard match should return its own set
        Set<PropertyName> wildResult = config.get("mixedMapping", "wild.*.prop");
        assertNotNull(wildResult);
        assertThat(wildResult, contains(new PropertyName("wild.value")));
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /**
     * Verify that the constructor correctly copies the supplied map and that
     * {@link ConfigMappingNames#get(String, String)} returns the expected
     * {@link PropertyName} sets for both exact and wildcard entries.
     */
    @Test
    public void testGetExactAndWildcard() {
        // Build the inner map for a single mapping named "myMapping"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("foo", new HashSet<>(Arrays.asList("a", "b")));          // exact key
        inner.put("bar*", new HashSet<>(Collections.singletonList("c"))); // wildcard key

        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("myMapping", inner);

        ConfigMappingNames configNames = new ConfigMappingNames(outer);

        // ---- exact key -------------------------------------------------
        Set<PropertyName> fooResult = configNames.get("myMapping", "foo");
        assertNotNull("Result for exact key 'foo' must not be null", fooResult);
        assertEquals("Exact key should contain exactly 2 elements", 2, fooResult.size());
        assertTrue(fooResult.contains(new PropertyName("a")));
        assertTrue(fooResult.contains(new PropertyName("b")));

        // ---- wildcard key (key contains '*') ---------------------------
        Set<PropertyName> wildcardResult = configNames.get("myMapping", "bar*");
        assertNotNull("Result for wildcard key 'bar*' must not be null", wildcardResult);
        assertEquals("Wildcard key should contain exactly 1 element", 1, wildcardResult.size());
        assertTrue(wildcardResult.contains(new PropertyName("c")));
    }

    /**
     * The {@code Names} implementation does **not** perform pattern matching;
     * it only stores the key string as‑is. Therefore a request must use the
     * exact wildcard key to retrieve the associated set.
     */
    @Test
    public void testWildcardKeyExactMatchOnly() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("prefix*", new HashSet<>(Collections.singletonList("value")));

        Map<String, Map<String, Set<String>>> outer = Collections.singletonMap("map1", inner);
        ConfigMappingNames configNames = new ConfigMappingNames(outer);

        // Exact wildcard key – should succeed
        Set<PropertyName> exact = configNames.get("map1", "prefix*");
        assertNotNull(exact);
        assertEquals(1, exact.size());
        assertTrue(exact.contains(new PropertyName("value")));

        // Similar but not identical – should return null (no match)
        Set<PropertyName> notMatched = configNames.get("map1", "prefix");
        assertNull("Non‑exact wildcard key must return null", notMatched);
    }

    /**
     * Ensure that an unknown mapping name triggers a {@link NullPointerException}
     * (the current implementation does not guard against this case).
     */
    @Test(expected = NullPointerException.class)
    public void testUnknownMappingThrowsNPE() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        ConfigMappingNames configNames = new ConfigMappingNames(outer);

        // No mapping named "doesNotExist" – should throw NPE
        configNames.get("doesNotExist", "any");
    }

    /**
     * The constructor must create a defensive copy of the supplied map.
     * Mutating the original map after construction must not affect the
     * behaviour of the {@code ConfigMappingNames} instance.
     */
    @Test
    public void testOriginalMapIsolation() {
        // Original mutable structures
        Map<String, Set<String>> mutableInner = new HashMap<>();
        mutableInner.put("key", new HashSet<>(Collections.singletonList("original")));

        Map<String, Map<String, Set<String>>> mutableOuter = new HashMap<>();
        mutableOuter.put("isolated", mutableInner);

        ConfigMappingNames configNames = new ConfigMappingNames(mutableOuter);

        // Change the original maps *after* construction
        mutableInner.put("newKey", new HashSet<>(Collections.singletonList("newValue")));
        mutableOuter.put("newMapping", Collections.singletonMap("ignored", Collections.emptySet()));

        // The ConfigMappingNames instance must still see only the original data
        Set<PropertyName> result = configNames.get("isolated", "key");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(new PropertyName("original")));

        // The newly added inner entry must not be visible
        assertNull("Added inner entry should not be visible", configNames.get("isolated", "newKey"));
    }

    /**
     * Directly test the private static helper {@code toMappingNameSet}
     * via the public behaviour of {@code Names#get}. The helper converts
     * a {@code Set<String>} into a {@code Set<PropertyName>} preserving
     * all elements.
     */
    @Test
    public void testToMappingNameSetEffect() {
        Set<String> stringSet = new HashSet<>(Arrays.asList("one", "two", "three"));
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("numbers", stringSet);

        Map<String, Map<String, Set<String>>> outer = Collections.singletonMap("numbersMap", inner);
        ConfigMappingNames configNames = new ConfigMappingNames(outer);

        Set<PropertyName> result = configNames.get("numbersMap", "numbers");
        assertNotNull(result);
        assertEquals(stringSet.size(), result.size());

        // Verify each original string is represented by an equal PropertyName
        for (String s : stringSet) {
            assertTrue("Result must contain PropertyName for '" + s + "'",
                    result.contains(new PropertyName(s)));
        }
    }
}

package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNamesTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private static Set<PropertyName> toPropertyNameSet(String... names) {
        Set<PropertyName> set = new HashSet<>();
        for (String n : names) {
            set.add(new PropertyName(n));
        }
        return set;
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor – basic happy‑path test
     * ---------------------------------------------------------------------- */
    @Test
    public void constructorAndBasicGet() {
        // Build input: mapping "myMap" -> name "simple" -> values {"one","two"}
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("simple", new HashSet<>(Arrays.asList("one", "two")));
        data.put("myMap", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);

        Set<PropertyName> expected = toPropertyNameSet("one", "two");
        Set<PropertyName> actual = cn.get("myMap", "simple");

        assertEquals("Returned set should match expected PropertyNames", expected, actual);
    }

    /* ----------------------------------------------------------------------
     * 2. Wildcard handling – entry containing '*'
     * ---------------------------------------------------------------------- */
    @Test
    public void wildcardKeyIsReturnedCorrectly() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        // key contains '*', therefore must be stored in the 'anys' map
        inner.put("wild.*", new HashSet<>(Collections.singletonList("wildValue")));
        data.put("wildMap", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);

        Set<PropertyName> expected = toPropertyNameSet("wildValue");
        Set<PropertyName> actual = cn.get("wildMap", "wild.*");

        assertEquals("Wildcard entry should be resolved to its PropertyName set", expected, actual);
    }

    /* ----------------------------------------------------------------------
     * 3. Unknown name returns null (no exception)
     * ---------------------------------------------------------------------- */
    @Test
    public void getReturnsNullWhenNameIsMissing() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("present", Collections.singleton("value"));
        data.put("map", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);

        assertNull("Lookup of an unknown name must return null", cn.get("map", "absent"));
    }

    /* ----------------------------------------------------------------------
     * 4. Unknown mapping leads to NPE (the implementation dereferences the map)
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getWithUnknownMappingThrowsNPE() {
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());
        cn.get("noMapping", "any");
    }

    /* ----------------------------------------------------------------------
     * 5. Constructor rejects null argument
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullMap() {
        new ConfigMappingNames(null);
    }

    /* ----------------------------------------------------------------------
     * 6. Empty outer map – construction succeeds but any get() call fails with NPE
     * ---------------------------------------------------------------------- */
    @Test
    public void emptyOuterMapConstruction() {
        ConfigMappingNames cn = new ConfigMappingNames(Collections.emptyMap());
        try {
            cn.get("whatever", "whatever");
            fail("Expected NullPointerException because mapping does not exist");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /* ----------------------------------------------------------------------
     * 7. Duplicate values are deduplicated by the Set conversion
     * ---------------------------------------------------------------------- */
    @Test
    public void duplicateValuesAreDeduplicated() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();

        // Provide a Set with duplicate strings (HashSet removes duplicates automatically)
        Set<String> duplicateValues = new HashSet<>(Arrays.asList("dup", "dup", "unique"));
        inner.put("dupKey", duplicateValues);
        data.put("dupMap", inner);

        ConfigMappingNames cn = new ConfigMappingNames(data);
        Set<PropertyName> result = cn.get("dupMap", "dupKey");

        Set<PropertyName> expected = toPropertyNameSet("dup", "unique");
        assertEquals("Duplicate strings should be collapsed into a Set of PropertyNames", expected, result);
    }

    /* ----------------------------------------------------------------------
     * 8. Null inner collection (set) should cause NPE at construction time
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void nullInnerSetThrowsNPE() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("key", null); // illegal – will be dereferenced in toMappingNameSet
        data.put("map", inner);

        new ConfigMappingNames(data);
    }

    /* ----------------------------------------------------------------------
     * 9. Null string inside a collection should cause NPE when PropertyName is built
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void nullStringInsideSetThrowsNPE() {
        Map<String, Map<String, Set<String>>> data = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        Set<String> values = new HashSet<>(Arrays.asList("valid", null));
        inner.put("key", values);
        data.put("map", inner);

        new ConfigMappingNames(data);
    }
}

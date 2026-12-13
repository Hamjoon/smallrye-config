package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    /* -------------------------------------------------------------
     *  Constructor & basic getters tests
     * ------------------------------------------------------------- */

    @Test
    public void constructorShouldPopulateExactPropertiesAndDetectProfiledNames() {
        Map<String, String> input = new HashMap<>();
        input.put("simple.prop", "value1");
        input.put("%profiled.prop", "value2");   // starts with '%' → profiled name
        input.put("", "emptyKey");              // empty key (edge case)

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // exact properties are stored in the internal map
        assertEquals("value1", source.getValue("simple.prop"));
        // empty key works as a normal property
        assertEquals("emptyKey", source.getValue(""));
        // because a profiled name exists, hasProfiledName is true → value can be retrieved
        assertEquals("value2", source.getValue("%profiled.prop"));
        // property names set must contain only the exact (non‑wildcard) keys
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("simple.prop"));
        assertTrue(names.contains(""));
        assertTrue(names.contains("%profiled.prop"));
        assertEquals(3, names.size());
    }

    @Test
    public void constructorShouldSeparateWildcardProperties() {
        Map<String, String> input = new HashMap<>();
        input.put("wild.*.prop", "wildValue");
        input.put("normal.prop", "normalValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // exact lookup works for the normal property
        assertEquals("normalValue", source.getValue("normal.prop"));

        // wildcard entry is stored in the wildcard map; a direct lookup with the same pattern works
        assertEquals("wildValue", source.getValue("wild.*.prop"));

        // a concrete property that would match the pattern does NOT resolve automatically
        // (the class does not perform pattern expansion – it only stores the pattern as a key)
        assertNull(source.getValue("wild.something.prop"));
    }

    @Test
    public void getValueShouldReturnNullForProfiledNamesWhenNoProfiledPropertyExists() {
        Map<String, String> input = Collections.singletonMap("regular.prop", "regularValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // No profiled property exists → hasProfiledName == false
        // Therefore any request that starts with '%' must return null
        assertNull(source.getValue("%any.profiled"));
        // Non‑profiled name works as usual
        assertEquals("regularValue", source.getValue("regular.prop"));
    }

    /* -------------------------------------------------------------
     *  addDefault tests
     * ------------------------------------------------------------- */

    @Test
    public void addDefaultShouldAddExactPropertyOnlyIfAbsent() {
        Map<String, String> base = new HashMap<>();
        base.put("existing", "baseValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(base);

        // attempt to add a new property – should be added
        source.addDefault("new.prop", "newValue");
        assertEquals("newValue", source.getValue("new.prop"));

        // attempt to add a property that already exists – must NOT override
        source.addDefault("existing", "overrideValue");
        assertEquals("baseValue", source.getValue("existing"));
    }

    @Test
    public void addDefaultShouldAddWildcardOnlyIfAbsent() {
        Map<String, String> base = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(base);

        source.addDefault("wild.*.key", "first");
        assertEquals("first", source.getValue("wild.*.key"));

        // second insertion with same pattern must be ignored
        source.addDefault("wild.*.key", "second");
        assertEquals("first", source.getValue("wild.*.key"));
    }

    /* -------------------------------------------------------------
     *  addDefaults tests
     * ------------------------------------------------------------- */

    @Test
    public void addDefaultsShouldAddAllEntriesRespectingExistingValues() {
        Map<String, String> initial = new HashMap<>();
        initial.put("a", "A0");
        initial.put("b.*", "Bwild0");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initial);

        Map<String, String> toAdd = new HashMap<>();
        toAdd.put("a", "A1");          // should NOT override existing
        toAdd.put("c", "C1");          // new exact property
        toAdd.put("b.*", "Bwild1");    // wildcard – should NOT override
        toAdd.put("d.*", "Dwild1");    // new wildcard

        source.addDefaults(toAdd);

        // existing values stay unchanged
        assertEquals("A0", source.getValue("a"));
        assertEquals("Bwild0", source.getValue("b.*"));
        // newly added exact property
        assertEquals("C1", source.getValue("c"));
        // newly added wildcard property
        assertEquals("Dwild1", source.getValue("d.*"));
    }

    /* -------------------------------------------------------------
     *  Edge cases
     * ------------------------------------------------------------- */

    @Test
    public void constructorHandlesEmptyInputMapGracefully() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // No properties → getPropertyNames returns empty set
        assertTrue(source.getPropertyNames().isEmpty());

        // Any lookup must return null
        assertNull(source.getValue("anything"));
        assertNull(source.getValue(""));
    }

    @Test
    public void getValueWithEmptyStringKeyWorksCorrectly() {
        Map<String, String> input = new HashMap<>();
        input.put("", "emptyValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // empty string is a valid key for exact properties
        assertEquals("emptyValue", source.getValue(""));
        // property name set contains the empty string
        assertTrue(source.getPropertyNames().contains(""));
    }

    @Test
    public void propertyNamesSetReflectsOnlyExactPropertiesNotWildcards() {
        Map<String, String> input = new HashMap<>();
        input.put("exact.one", "1");
        input.put("wild.*.two", "2");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("exact.one"));
        assertFalse(names.contains("wild.*.two"));
        assertEquals(1, names.size());
    }
}

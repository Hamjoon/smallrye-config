package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    /**
     * Verify that the constructor correctly separates normal properties,
     * wildcard properties and detects the presence of a profiled name.
     */
    @Test
    public void testConstructorSeparatesPropertiesAndDetectsProfiledName() {
        Map<String, String> input = new HashMap<>();
        input.put("simple.prop", "simpleValue");
        input.put("wild.*.prop", "wildValue");
        input.put("%profiled.prop", "profiledValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // normal properties should be accessible via getValue directly
        assertEquals("simpleValue", source.getValue("simple.prop"));
        // wildcard property should be resolved using a concrete name that matches the pattern
        assertEquals("wildValue", source.getValue("wild.test.prop"));
        // profiled property is present and should be returned (hasProfiledName == true)
        assertEquals("profiledValue", source.getValue("%profiled.prop"));

        // getPropertyNames should contain only the non‑wildcard keys (including the profiled one)
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("simple.prop"));
        assertTrue(names.contains("%profiled.prop"));
        assertFalse(names.contains("wild.*.prop")); // wildcard entries are not part of the key set
    }

    /**
     * When no profiled property name exists, any request for a profiled name must return null.
     */
    @Test
    public void testGetValueReturnsNullForProfiledWhenNoProfiledNameInSource() {
        Map<String, String> input = new HashMap<>();
        input.put("regular.prop", "value");
        // note: no key starting with '%'
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // existing normal property works
        assertEquals("value", source.getValue("regular.prop"));
        // profiled name should be ignored because the source does not contain any profiled names
        assertNull(source.getValue("%any.profiled"));
    }

    /**
     * Ensure that addDefault does not overwrite an existing entry and correctly stores wildcards.
     */
    @Test
    public void testAddDefaultDoesNotOverwriteAndHandlesWildcards() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // add a normal property
        source.addDefault("key.one", "first");
        // attempt to add the same key with a different value – should be ignored
        source.addDefault("key.one", "second");
        assertEquals("first", source.getValue("key.one"));

        // add a wildcard property
        source.addDefault("wild.*.key", "wildFirst");
        // second attempt with a different value – should be ignored
        source.addDefault("wild.*.key", "wildSecond");
        assertEquals("wildFirst", source.getValue("wild.something.key"));
    }

    /**
     * Verify that addDefaults iterates over the supplied map and respects the same rules as addDefault.
     */
    @Test
    public void testAddDefaultsIteratesCorrectly() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        Map<String, String> toAdd = new HashMap<>();
        toAdd.put("a", "A");
        toAdd.put("b", "B");
        toAdd.put("wild.*.c", "C");

        source.addDefaults(toAdd);

        // check normal properties
        assertEquals("A", source.getValue("a"));
        assertEquals("B", source.getValue("b"));
        // check wildcard resolution
        assertEquals("C", source.getValue("wild.X.c"));

        // now try to add again with different values – they must NOT be overwritten
        Map<String, String> secondRound = new HashMap<>();
        secondRound.put("a", "AA");
        secondRound.put("wild.*.c", "CC");
        source.addDefaults(secondRound);

        assertEquals("A", source.getValue("a"));
        assertEquals("C", source.getValue("wild.Y.c"));
    }

    /**
     * Confirm that getPropertyNames returns only the set of non‑wildcard property names.
     */
    @Test
    public void testGetPropertyNamesExcludesWildcards() {
        Map<String, String> input = new HashMap<>();
        input.put("normal.one", "1");
        input.put("normal.two", "2");
        input.put("wild.*.prop", "wild");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);
        Set<String> names = source.getPropertyNames();

        assertEquals(2, names.size());
        assertTrue(names.contains("normal.one"));
        assertTrue(names.contains("normal.two"));
        assertFalse(names.contains("wild.*.prop"));
    }

    /**
     * Edge case: an empty property name (""), which should be stored as a normal property
     * and be retrievable, while still correctly handling the profiling flag.
     */
    @Test
    public void testEmptyPropertyNameHandling() {
        Map<String, String> input = new HashMap<>();
        input.put("", "emptyValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // Empty name is a normal property – should be returned
        assertEquals("emptyValue", source.getValue(""));
        // Since there is no profiled name, a profiled request still returns null
        assertNull(source.getValue("%something"));
    }

    /**
     * Verify that the ordinal and name passed to the super‑constructor are set correctly.
     * This indirectly tests the constructor that accepts custom name and ordinal.
     */
    @Test
    public void testCustomNameAndOrdinalConstructor() {
        Map<String, String> input = new HashMap<>();
        input.put("prop", "val");
        String customName = "MyCustomSource";
        int customOrdinal = 12345;

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input, customName, customOrdinal);

        // The AbstractConfigSource fields are accessible through its public methods (getName/getOrdinal)
        assertEquals(customName, source.getName());
        assertEquals(customOrdinal, source.getOrdinal());
    }
}

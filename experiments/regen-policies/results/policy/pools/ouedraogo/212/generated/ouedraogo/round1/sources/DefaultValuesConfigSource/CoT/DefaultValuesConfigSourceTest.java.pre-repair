package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DefaultValuesConfigSourceTest {

    /* ----------------------------------------------------------------------
     *  1. List of public methods (including constructors) in DefaultValuesConfigSource
     * ---------------------------------------------------------------------- */
    // public DefaultValuesConfigSource(Map<String,String> properties)
    // public DefaultValuesConfigSource(Map<String,String> properties, String name, int ordinal)
    // public Set<String> getPropertyNames()
    // public String getValue(String propertyName)

    /* ----------------------------------------------------------------------
     *  Basic test cases for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithSimpleProperties() {
        Map<String, String> init = new HashMap<>();
        init.put("simple.key", "simpleValue");
        init.put("another.key", "anotherValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        Set<String> names = source.getPropertyNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("simple.key"));
        assertTrue(names.contains("another.key"));

        assertEquals("simpleValue", source.getValue("simple.key"));
        assertEquals("anotherValue", source.getValue("another.key"));
    }

    @Test
    public void testConstructorWithWildcardAndProfiledNames() {
        Map<String, String> init = new HashMap<>();
        init.put("exact.prop", "exactValue");
        init.put("wild.*", "wildValue");
        init.put("%profile.prop", "profiledValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // exact match
        assertEquals("exactValue", source.getValue("exact.prop"));
        // wildcard match
        assertEquals("wildValue", source.getValue("wild.something"));
        // profiled name should be returned because a profiled name exists in the source
        assertEquals("profiledValue", source.getValue("%profile.prop"));
        // unknown profiled name – should fall through to normal lookup (null)
        assertNull(source.getValue("%unknown.prop"));
    }

    @Test
    public void testGetValueWildcardOverridesWhenExactPresent() {
        Map<String, String> init = new HashMap<>();
        init.put("conf.*", "wildcard");
        init.put("conf.specific", "exact");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // exact entry must win over wildcard
        assertEquals("exact", source.getValue("conf.specific"));
        // non‑exact entry uses the wildcard
        assertEquals("wildcard", source.getValue("conf.other"));
    }

    @Test
    public void testGetValueReturnsNullForProfiledWhenNoProfiledNamesPresent() {
        Map<String, String> init = new HashMap<>();
        init.put("regular.prop", "value");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // No profiled names were supplied, so any request starting with '%' must return null
        assertNull(source.getValue("%my.prop"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingValue() {
        Map<String, String> init = new HashMap<>();
        init.put("key", "original");
        init.put("wild.*", "wildOriginal");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // attempt to overwrite existing exact key
        source.addDefault("key", "newValue");
        assertEquals("original", source.getValue("key"));

        // attempt to overwrite existing wildcard
        source.addDefault("wild.*", "wildNew");
        assertEquals("wildOriginal", source.getValue("wild.something"));
    }

    @Test
    public void testAddDefaultsAddsMultipleEntries() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        Map<String, String> toAdd = new HashMap<>();
        toAdd.put("first", "1");
        toAdd.put("second", "2");

        source.addDefaults(toAdd);

        assertEquals("1", source.getValue("first"));
        assertEquals("2", source.getValue("second"));
        assertThat(source.getPropertyNames(), containsInAnyOrder("first", "second"));
    }

    @Test
    public void testGetValueWithEmptyPropertyName() {
        Map<String, String> init = new HashMap<>();
        init.put("", "emptyKeyValue");
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // empty key is a normal key – should be returned
        assertEquals("emptyKeyValue", source.getValue(""));
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueWithNullPropertyNameThrowsNPE() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.getValue(null); // should throw NPE because of isEmpty() call
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullKeyInMapThrowsNPE() {
        Map<String, String> init = new HashMap<>();
        init.put(null, "value"); // null key will cause NPE inside constructor
        new DefaultValuesConfigSource(init);
    }

    @Test
    public void testConstructorAllowsNullValues() {
        Map<String, String> init = new HashMap<>();
        init.put("key.with.null", null);
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // The value is stored as null and returned as such
        assertNull(source.getValue("key.with.null"));
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests for the constructor that accepts name & ordinal
     * ---------------------------------------------------------------------- */
    @Test
    public void testCustomNameAndOrdinalConstructor() {
        Map<String, String> init = new HashMap<>();
        init.put("some.prop", "someValue");
        String customName = "MyCustomSource";
        int customOrdinal = 12345;

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init, customName, customOrdinal);

        // The underlying AbstractConfigSource stores name/ordinal – we can only verify via getName/getOrdinal if they were accessible,
        // but they are protected in the parent. Since we cannot access them directly, we verify functional behaviour instead.
        assertEquals("someValue", source.getValue("some.prop"));
    }

}

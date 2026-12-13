package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DefaultValuesConfigSourceTest {

    @Test
    public void testConstructorPopulatesPropertiesAndWildcards() {
        Map<String, String> input = new HashMap<>();
        input.put("simple.key", "simpleValue");
        input.put("wild.*", "wildValue");
        input.put("override", "first");
        // duplicate key to verify putIfAbsent semantics
        input.put("override", "second");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // Exact property should be available
        assertEquals("simpleValue", source.getValue("simple.key"));
        // Wildcard should be used when exact match is missing
        assertEquals("wildValue", source.getValue("wild.some.suffix"));
        // Exact property should win over wildcard (even though there is no wildcard for this key)
        assertEquals("second", source.getValue("override"));
        // Property names set should contain only non‑wildcard keys
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("simple.key"));
        assertTrue(names.contains("override"));
        assertFalse(names.contains("wild.*"));
        // Unknown key returns null
        assertNull(source.getValue("non.existent"));
    }

    @Test
    public void testAddDefaultNonWildcard() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        source.addDefault("my.prop", "myValue");

        assertEquals("myValue", source.getValue("my.prop"));
        assertTrue(source.getPropertyNames().contains("my.prop"));
    }

    @Test
    public void testAddDefaultWildcard() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        source.addDefault("prefix.*", "wildcardValue");

        // Exact match does not exist, wildcard should be applied
        assertEquals("wildcardValue", source.getValue("prefix.suffix"));
        // The wildcard pattern itself is not part of the property names set
        assertFalse(source.getPropertyNames().contains("prefix.*"));
        // A non‑matching key should return null
        assertNull(source.getValue("other.prefix"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExisting() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        source.addDefault("dup.key", "firstValue");
        // Attempt to add the same key with a different value; should be ignored
        source.addDefault("dup.key", "secondValue");

        assertEquals("firstValue", source.getValue("dup.key"));
    }

    @Test
    public void testAddDefaultsBatchProcessing() {
        Map<String, String> batch = new HashMap<>();
        batch.put("a", "A");
        batch.put("b.*", "BWildcard");
        batch.put("c", "C");
        batch.put("c", "COverride"); // duplicate to test putIfAbsent

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());
        source.addDefaults(batch);

        // Verify normal properties
        assertEquals("A", source.getValue("a"));
        assertEquals("C", source.getValue("c"));
        // Verify wildcard handling
        assertEquals("BWildcard", source.getValue("b.anything"));
        // Verify property names set contains only the non‑wildcard keys
        Set<String> names = source.getPropertyNames();
        assertTrue(names.contains("a"));
        assertTrue(names.contains("c"));
        assertFalse(names.contains("b.*"));
    }

    @Test
    public void testExactMatchTakesPrecedenceOverWildcard() {
        Map<String, String> map = new HashMap<>();
        map.put("conf.*", "wildcard");
        map.put("conf.specific", "exact");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(map);

        // Exact key should be returned, not the wildcard value
        assertEquals("exact", source.getValue("conf.specific"));
        // Other keys should fall back to wildcard
        assertEquals("wildcard", source.getValue("conf.other"));
    }
}

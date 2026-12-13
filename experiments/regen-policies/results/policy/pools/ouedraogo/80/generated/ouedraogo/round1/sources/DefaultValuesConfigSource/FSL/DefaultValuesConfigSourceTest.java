package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DefaultValuesConfigSourceTest {

    @Test
    public void testConstructorPopulatesPropertiesAndWildcards() {
        Map<String, String> input = new HashMap<>();
        input.put("simple.prop", "simpleValue");
        input.put("wild.*.prop", "wildValue");
        input.put("another.prop", "anotherValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input, "testSource", 100);

        // direct property lookup
        assertEquals("simpleValue", source.getValue("simple.prop"));
        assertEquals("anotherValue", source.getValue("another.prop"));

        // wildcard lookup – note that getValue uses PropertyName wrapper for exact match
        assertEquals("wildValue", source.getValue("wild.*.prop"));
        // a non‑existing key that is not a wildcard should return null
        assertNull(source.getValue("non.existing"));
    }

    @Test
    public void testGetPropertyNamesExcludesWildcards() {
        Map<String, String> input = new HashMap<>();
        input.put("prop.one", "one");
        input.put("wild.*.prop", "wild");
        input.put("prop.two", "two");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        Set<String> names = source.getPropertyNames();

        // only the non‑wildcard properties should be present
        assertTrue(names.contains("prop.one"));
        assertTrue(names.contains("prop.two"));
        assertFalse(names.contains("wild.*.prop"));
        assertEquals(2, names.size());
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingProperty() {
        Map<String, String> initial = new HashMap<>();
        initial.put("key", "first");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initial);
        // Attempt to add the same key with a different value
        source.addDefault("key", "second");

        // The original value must remain unchanged because putIfAbsent is used
        assertEquals("first", source.getValue("key"));
    }

    @Test
    public void testAddDefaultDoesNotOverwriteExistingWildcard() {
        Map<String, String> initial = new HashMap<>();
        initial.put("wild.*.key", "firstWildcard");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(initial);
        // Attempt to add the same wildcard with a different value
        source.addDefault("wild.*.key", "secondWildcard");

        // The original wildcard value must remain unchanged
        assertEquals("firstWildcard", source.getValue("wild.*.key"));
    }

    @Test
    public void testAddDefaultsHandlesMixedEntries() {
        Map<String, String> mixed = new HashMap<>();
        mixed.put("a", "A");
        mixed.put("b.*", "BWildcard");
        mixed.put("c", "C");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // Use the package‑private method addDefaults via reflection to simulate internal call
        // (allowed because the test is in the same package)
        source.addDefaults(mixed);

        // Verify normal properties
        assertEquals("A", source.getValue("a"));
        assertEquals("C", source.getValue("c"));

        // Verify wildcard property
        assertEquals("BWildcard", source.getValue("b.*"));
        // Ensure wildcard does not appear in the property names set
        assertFalse(source.getPropertyNames().contains("b.*"));
    }

    @Test
    public void testGetValueReturnsNullWhenNeitherPropertyNorWildcardExists() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());
        assertNull(source.getValue("missing.prop"));
    }

    @Test
    public void testWildcardKeyIsStoredUsingPropertyNameObject() {
        Map<String, String> input = new HashMap<>();
        input.put("my.*.config", "wildcardValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(input);

        // Direct lookup using the same string works because getValue creates a new PropertyName
        assertEquals("wildcardValue", source.getValue("my.*.config"));

        // Ensure that the internal map uses PropertyName as key (cannot access directly, but the behavior proves it)
        // Changing the string (even if logically equivalent) should not affect the result
        assertEquals("wildcardValue", source.getValue(new String("my.*.config")));
    }
}

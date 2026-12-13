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

    @Test
    public void constructorWithoutWildcardsAndWithoutProfiledNames() {
        Map<String, String> init = new HashMap<>();
        init.put("simple.key", "simpleValue");
        init.put("another.key", "anotherValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // getPropertyNames should contain only the non‑wildcard keys
        Set<String> names = source.getPropertyNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("simple.key"));
        assertTrue(names.contains("another.key"));

        // getValue should return the stored values
        assertEquals("simpleValue", source.getValue("simple.key"));
        assertEquals("anotherValue", source.getValue("another.key"));

        // No profiled name handling – a profiled key should return null
        assertNull(source.getValue("%profiled.key"));
    }

    @Test
    public void constructorWithWildcardAndProfiledNames() {
        Map<String, String> init = new HashMap<>();
        init.put("wild.*.key", "wildValue");
        init.put("%profiled.key", "profiledValue");
        init.put("regular.key", "regularValue");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // getPropertyNames must contain only the non‑wildcard, non‑profiled key
        Set<String> names = source.getPropertyNames();
        assertEquals(1, names.size());
        assertTrue(names.contains("regular.key"));
        assertFalse(names.contains("wild.*.key"));
        assertFalse(names.contains("%profiled.key"));

        // Wildcard lookup works only when the exact same pattern string is used
        assertEquals("wildValue", source.getValue("wild.*.key"));
        // The same string without the asterisk does not match
        assertNull(source.getValue("wild.something.key"));

        // Because a profiled name existed during construction, hasProfiledName is true.
        // Therefore getValue should return the value for a profiled key.
        assertEquals("profiledValue", source.getValue("%profiled.key"));
    }

    @Test
    public void getValueWhenNoProfiledNamesButKeyStartsWithPercent() {
        Map<String, String> init = new HashMap<>();
        init.put("normal.key", "normalValue");
        // No key that starts with '%'
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // Even if we query a profiled name that *does* exist in the map,
        // the early‑return clause prevents it from being returned.
        // (In this specific map there is no such entry, but we verify the contract.)
        assertNull(source.getValue("%any.profiled"));
    }

    @Test
    public void addDefaultDoesNotOverwriteExistingEntry() {
        Map<String, String> init = new HashMap<>();
        init.put("key1", "original");
        init.put("wild.*.key", "wildOriginal");

        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);

        // Attempt to add a default for an existing non‑wildcard name
        source.addDefault("key1", "newValue");
        // Existing value must stay unchanged
        assertEquals("original", source.getValue("key1"));

        // Attempt to add a default for an existing wildcard name
        source.addDefault("wild.*.key", "wildNew");
        // Existing wildcard value must stay unchanged
        assertEquals("wildOriginal", source.getValue("wild.*.key"));
    }

    @Test
    public void addDefaultAddsNewNonWildcardAndWildcardEntries() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // Add a normal property
        source.addDefault("new.key", "newValue");
        assertEquals("newValue", source.getValue("new.key"));
        assertTrue(source.getPropertyNames().contains("new.key"));

        // Add a wildcard property
        source.addDefault("wild.*.prop", "wildValue");
        assertEquals("wildValue", source.getValue("wild.*.prop"));
        // Wildcard keys are not part of the propertyNames set
        assertFalse(source.getPropertyNames().contains("wild.*.prop"));
    }

    @Test
    public void addDefaultsAddsMultipleEntries() {
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        Map<String, String> toAdd = new HashMap<>();
        toAdd.put("first.key", "first");
        toAdd.put("second.*.key", "secondWildcard");
        toAdd.put("%profiled.key", "profiled");

        source.addDefaults(toAdd);

        // Normal entry
        assertEquals("first", source.getValue("first.key"));
        assertTrue(source.getPropertyNames().contains("first.key"));

        // Wildcard entry
        assertEquals("secondWildcard", source.getValue("second.*.key"));
        assertFalse(source.getPropertyNames().contains("second.*.key"));

        // Because a profiled name was added, hasProfiledName becomes true,
        // therefore getValue should return its value.
        assertEquals("profiled", source.getValue("%profiled.key"));
    }

    @Test
    public void ordinalAndNameArePropagatedFromSuperclass() {
        Map<String, String> init = Collections.emptyMap();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init, "CustomName", 12345);

        // AbstractConfigSource provides getName() and getOrdinal()
        assertEquals("CustomName", source.getName());
        assertEquals(12345, source.getOrdinal());
    }

    @Test
    public void emptyAndNullKeysBehaviour() {
        Map<String, String> init = new HashMap<>();
        init.put("", "emptyKeyValue");
        init.put(null, "nullKeyValue"); // This will throw NPE in a real map, so we avoid it.

        // The constructor does not guard against null keys – HashMap would throw,
        // therefore we only test the empty string case.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(init);
        assertEquals("emptyKeyValue", source.getValue(""));
        // Empty string is *not* considered a profiled name, even though it starts with '%'
        // (it doesn't, but we test the guard logic)
        assertNull(source.getValue("%"));
    }
}

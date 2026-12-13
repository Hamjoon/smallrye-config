package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;

import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

public class EnvConfigSourceTest {

    /**
     * Helper that creates an {@link EnvConfigSource} with the supplied map.
     */
    private EnvConfigSource createSource(Map<String, String> map) {
        // use the public constructor that receives the map and an ordinal (the ordinal value is ignored
        // because the map may contain its own CONFIG_ORDINAL_KEY)
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testOrdinalIsTakenFromProperties() {
        Map<String, String> props = new HashMap<>();
        props.put("config_ordinal", "500");               // lower‑case key
        EnvConfigSource source = createSource(props);
        assertEquals("Ordinal should be read from config_ordinal key", 500, source.getOrdinal());

        // also test the upper‑case key – it must override the default ordinal as well
        props.clear();
        props.put("CONFIG_ORDINAL", "600");               // upper‑case key
        source = createSource(props);
        assertEquals("Ordinal should be read from CONFIG_ORDINAL key", 600, source.getOrdinal());
    }

    @Test
    public void testGetPropertiesAndPropertyNames() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "plain");
        env.put("my.var", "dotted");
        EnvConfigSource source = createSource(env);

        Map<String, String> properties = source.getProperties();
        assertEquals("plain", properties.get("MY_VAR"));
        assertEquals("dotted", properties.get("my.var"));

        Set<String> names = source.getPropertyNames();
        // original keys
        assertTrue(names.contains("MY_VAR"));
        assertTrue(names.contains("my.var"));
        // the lower‑case dotted version that is added by EnvVars
        assertTrue(names.contains("my_var"));
        assertTrue(names.contains("my.var"));
    }

    @Test
    public void testGetValueWithVariousNamingConventions() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "underscore");
        env.put("FOO.BAR", "dot");
        env.put("FOO-BAR", "dash");
        EnvConfigSource source = createSource(env);

        // exact key
        assertEquals("underscore", source.getValue("FOO_BAR"));
        // dotted form – should resolve to the same logical name
        assertEquals("dot", source.getValue("FOO.BAR"));
        // dash form – also resolves
        assertEquals("dash", source.getValue("FOO-BAR"));
        // lower‑case dotted form – case‑insensitive matching
        assertEquals("dot", source.getValue("foo.bar"));
        // mixed case with underscores
        assertEquals("underscore", source.getValue("Foo_Bar"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_VAR", "value");
        EnvConfigSource source = createSource(env);

        assertTrue("hasPropertyName must return true for existing variable", source.hasPropertyName("SOME_VAR"));
        assertTrue("hasPropertyName must be case‑insensitive", source.hasPropertyName("some_var"));
        assertFalse("hasPropertyName must return false for missing variable", source.hasPropertyName("MISSING"));
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName name1 = new EnvName("FOO_BAR");
        EnvName name2 = new EnvName("FOO.BAR");
        EnvName name3 = new EnvName("FOO-BAR");
        EnvName name4 = new EnvName("foo_bar"); // lower case

        // all three forms are considered equal by the custom logic
        assertEquals(name1, name2);
        assertEquals(name1, name3);
        assertEquals(name2, name3);
        assertEquals(name1, name4);

        // hash codes must be consistent with equals
        assertEquals(name1.hashCode(), name2.hashCode());
        assertEquals(name1.hashCode(), name3.hashCode());
        assertEquals(name1.hashCode(), name4.hashCode());

        // double‑underscore handling – the trailing '_' is ignored for hash calculation when doubled
        EnvName doubleUnderscore = new EnvName("ABC__");
        EnvName singleUnderscore = new EnvName("ABC_");
        assertEquals(doubleUnderscore.hashCode(), singleUnderscore.hashCode());
    }

    @Test
    public void testSerializationViaWriteReplace() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SERIALIZED_VAR", "yes");
        EnvConfigSource original = createSource(env);

        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }

        // Deserialize – the Ser#readResolve creates a fresh EnvConfigSource with the default ordinal
        EnvConfigSource deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (EnvConfigSource) ois.readObject();
        }

        assertNotNull("Deserialized instance must not be null", deserialized);
        // The deserialized instance uses the default constructor → ordinal = 300 and empty env
        assertEquals("Ordinal after deserialization should be the default", EnvConfigSource.ORDINAL, deserialized.getOrdinal());
        assertTrue("Properties after deserialization should be empty", deserialized.getProperties().isEmpty());
        assertTrue("Property names after deserialization should be empty", deserialized.getPropertyNames().isEmpty());
    }

    @Test
    public void testEnvVarsDuplicateLogicalNames() {
        // Two different keys that map to the same logical EnvName (underscore vs dot)
        Map<String, String> env = new HashMap<>();
        env.put("DUPLICATE_VAR", "first");
        env.put("DUPLICATE.VAR", "second");
        EnvConfigSource source = createSource(env);

        // getProperties should contain both entries because EnvEntry stores them in its map
        Map<String, String> props = source.getProperties();
        assertEquals("first", props.get("DUPLICATE_VAR"));
        assertEquals("second", props.get("DUPLICATE.VAR"));

        // getValue must be able to retrieve each specific value when the exact key is used
        assertEquals("first", source.getValue("DUPLICATE_VAR"));
        assertEquals("second", source.getValue("DUPLICATE.VAR"));
        // When the request uses a different representation it should return the first match (underscore in this case)
        assertEquals("first", source.getValue("duplicate_var"));
    }

    @Test
    public void testEnvEntryAddCreatesEntriesMap() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");
        // initially there is no entries map – get() should return the base value
        assertEquals("baseValue", entry.get());

        // add a second value – this forces the creation of the internal map
        entry.add("BASE_ALT", "altValue");
        assertNull("After adding a second value get() must return null", entry.get());

        Map<String, String> entries = entry.getEntries();
        assertNotNull(entries);
        assertEquals(2, entries.size());
        assertEquals("baseValue", entries.get("BASE"));
        assertEquals("altValue", entries.get("BASE_ALT"));
    }
}

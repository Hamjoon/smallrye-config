package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

public class EnvConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private EnvConfigSource createSource(Map<String, String> map) {
        // use the public constructor that allows us to inject our own map
        return new EnvConfigSource(map, EnvConfigSource.ORDINAL);
    }

    /* ----------------------------------------------------------------------
     * Tests for EnvConfigSource public API
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_directMatch() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_KEY", "directValue");
        EnvConfigSource source = createSource(env);

        assertEquals("directValue", source.getValue("SOME_KEY"));
    }

    @Test
    public void testGetValue_nonAlphanumericReplacement() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_PROP", "replaced");
        EnvConfigSource source = createSource(env);

        // the property name contains a dot, which must be replaced by '_' before lookup
        assertEquals("replaced", source.getValue("my.prop"));
    }

    @Test
    public void testGetValue_duplicateEnvNames() {
        // Two different env vars that map to the same normalized name
        Map<String, String> env = new HashMap<>();
        env.put("FOO", "first");
        env.put("foo", "second");   // same logical name, different case
        EnvConfigSource source = createSource(env);

        // Both values must be reachable via their original keys
        assertEquals("first", source.getValue("FOO"));
        assertEquals("second", source.getValue("foo"));
    }

    @Test
    public void testGetProperties_collectsAllEntries() {
        Map<String, String> env = new HashMap<>();
        env.put("ONE", "1");
        env.put("one", "2");    // same logical name, different case -> creates a multi‑entry EnvEntry
        env.put("SINGLE", "only");
        EnvConfigSource source = createSource(env);

        Map<String, String> props = source.getProperties();

        // we expect three entries – the two from the duplicated name and the single one
        assertEquals(3, props.size());
        assertEquals("1", props.get("ONE"));
        assertEquals("2", props.get("one"));
        assertEquals("only", props.get("SINGLE"));
    }

    @Test
    public void testGetPropertyNames_containsOriginalAndDottedForms() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "value");
        env.put("ANOTHER_VAR", "other");
        EnvConfigSource source = createSource(env);

        Set<String> names = source.getPropertyNames();

        // original names must be present
        assertTrue(names.contains("MY_VAR"));
        assertTrue(names.contains("ANOTHER_VAR"));
        // dotted (lower‑cased) forms must also be present
        assertTrue(names.contains("my.var"));
        assertTrue(names.contains("another.var"));
    }

    /* ----------------------------------------------------------------------
     * Tests for EnvName – equals() and hashCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvName_equals_caseInsensitive() {
        EnvName n1 = new EnvName("TEST");
        EnvName n2 = new EnvName("test");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEnvName_equals_withProfileCharacter() {
        // profile character '_' at the beginning is significant only when followed by an alphanumeric character
        EnvName n1 = new EnvName("_profile");
        EnvName n2 = new EnvName("_PROFILE");
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEnvName_hashCode_doubleUnderscoreAtEnd() {
        // According to the implementation, a trailing double underscore is treated as a single one
        EnvName n1 = new EnvName("ABC__");
        EnvName n2 = new EnvName("ABC_");
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEnvName_equals_complexRules() {
        // Property name with dot should match env name with '_' or '-'
        EnvName envName = new EnvName("my.prop");
        EnvName candidate1 = new EnvName("my_prop");
        EnvName candidate2 = new EnvName("my-prop");
        assertTrue(envName.equals(candidate1));
        assertTrue(envName.equals(candidate2));
    }

    /* ----------------------------------------------------------------------
     * Tests for EnvEntry – handling of multiple entries
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvEntry_addCreatesEntriesMap() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");
        assertNull(entry.getEntries()); // initially null

        entry.add("BASE_EXTRA", "extraValue");
        assertNotNull(entry.getEntries());
        assertEquals("baseValue", entry.getEntries().get("BASE"));
        assertEquals("extraValue", entry.getEntries().get("BASE_EXTRA"));
    }

    @Test
    public void testEnvEntry_getReturnsValueWhenNoAdditionalEntries() {
        EnvEntry entry = new EnvEntry("SINGLE", "only");
        assertEquals("only", entry.get());
    }

    @Test
    public void testEnvEntry_getReturnsNullWhenAdditionalEntriesExist() {
        EnvEntry entry = new EnvEntry("FIRST", "first");
        entry.add("SECOND", "second");
        // Once there are additional entries, get() must return null (value is stored in the map)
        assertNull(entry.get());
    }

    /* ----------------------------------------------------------------------
     * Tests for serialization behaviour (writeReplace / readResolve)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSerialization_writeReplaceAndReadResolve() throws Exception {
        // Serialize an EnvConfigSource instance, then deserialize it.
        Map<String, String> env = Collections.singletonMap("KEY", "val");
        EnvConfigSource original = createSource(env);

        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(original);
        }

        // Deserialize
        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (EnvConfigSource) in.readObject();
        }

        // The deserialized instance should behave exactly like a fresh one
        assertEquals("val", deserialized.getValue("KEY"));
        assertEquals(original.getPropertyNames(), deserialized.getPropertyNames());
    }

    /* ----------------------------------------------------------------------
     * Tests for EnvVars – basic lookup logic
     * ---------------------------------------------------------------------- */

    @Test
    public void testEnvVars_getDirectAndTransformedLookup() {
        Map<String, String> map = new HashMap<>();
        map.put("SOME_VAR", "direct");
        map.put("OTHER_VAR", "other");
        EnvVars vars = new EnvVars(map);

        // direct match
        assertEquals("direct", vars.get("SOME_VAR"));

        // lookup using dotted form – should be transformed to underscore
        assertEquals("direct", vars.get("some.var"));

        // lookup using upper‑case transformed name
        assertEquals("other", vars.get("other.var"));
    }

    @Test
    public void testEnvVars_getNamesContainsBothForms() {
        Map<String, String> map = new HashMap<>();
        map.put("COMPLEX_NAME", "value");
        EnvVars vars = new EnvVars(map);

        Set<String> names = vars.getNames();
        assertTrue(names.contains("COMPLEX_NAME"));
        assertTrue(names.contains("complex.name"));
    }
}

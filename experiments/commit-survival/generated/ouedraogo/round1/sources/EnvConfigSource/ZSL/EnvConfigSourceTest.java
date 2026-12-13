package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvConfigSourceTest {

    /**
     * Helper to build a simple EnvConfigSource with a given map of environment variables.
     */
    private EnvConfigSource createSource(Map<String, String> env) {
        // use the public constructor that accepts the map and an explicit ordinal
        return new EnvConfigSource(env, EnvConfigSource.ORDINAL);
    }

    @Test
    public void testGetPropertiesAndMultipleEntriesMerging() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "value1");
        env.put("my_var", "value2"); // same logical name, different case
        env.put("OTHER", "otherValue");

        EnvConfigSource source = createSource(env);

        Map<String, String> props = source.getProperties();

        // Both original keys should be present because the second entry creates a merged EnvEntry
        assertEquals("value1", props.get("MY_VAR"));
        assertEquals("value2", props.get("my_var"));
        assertEquals("otherValue", props.get("OTHER"));
        // The size should be exactly three entries
        assertEquals(3, props.size());
    }

    @Test
    public void testGetPropertyNamesContainsRawAndDottedForms() {
        Map<String, String> env = new HashMap<>();
        env.put("SOME_ENV_VAR", "v1");
        env.put("ANOTHER-ONE", "v2");

        EnvConfigSource source = createSource(env);

        Set<String> names = source.getPropertyNames();

        // raw names are present
        assertTrue(names.contains("SOME_ENV_VAR"));
        assertTrue(names.contains("ANOTHER-ONE"));

        // dotted (lower case) forms are added by the constructor (toLowerCaseAndDotted)
        // we don't have the exact implementation, but we know it adds a lower‑cased dotted version
        assertTrue(names.contains("some.env.var"));
        assertTrue(names.contains("another.one"));
    }

    @Test
    public void testGetValueDirectAndTransformedLookup() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_VAR", "direct");
        env.put("ANOTHER_VAR", "second");
        // same logical name, different case – will be merged
        env.put("my_var", "merged");

        EnvConfigSource source = createSource(env);

        // Direct match (case‑insensitive)
        assertEquals("merged", source.getValue("my_var"));
        // Using dotted form – should be transformed to underscore and found
        assertEquals("direct", source.getValue("my.var"));
        // Upper‑case lookup – should work as well
        assertEquals("second", source.getValue("another_var"));
        // Non‑existent property returns null
        assertNull(source.getValue("does.not.exist"));
    }

    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("CONFIG_PATH", "/etc/config");
        EnvConfigSource source = createSource(env);

        // Direct match
        assertTrue(source.hasPropertyName("CONFIG_PATH"));
        // Case‑insensitive match
        assertTrue(source.hasPropertyName("config_path"));
        // Different representation (dots) should also match via EnvName logic
        assertTrue(source.hasPropertyName("config.path"));
        // Not present
        assertFalse(source.hasPropertyName("missing"));
    }

    @Test
    public void testGetEnvOrdinalUsesConfigOrdinalKey() throws Exception {
        // Use the package‑private static method directly (same package)
        Method getEnvOrdinal = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        getEnvOrdinal.setAccessible(true);

        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "400");
        env.put("CONFIG_ORDINAL", "500"); // upper‑case should win if present

        int result = (int) getEnvOrdinal.invoke(null, env, 300);
        // Upper‑case value should be taken
        assertEquals(500, result);

        // Remove upper‑case, lower‑case should be used
        env.remove("CONFIG_ORDINAL");
        result = (int) getEnvOrdinal.invoke(null, env, 300);
        assertEquals(400, result);

        // No ordinal key – fallback to supplied ordinal
        env.clear();
        result = (int) getEnvOrdinal.invoke(null, env, 300);
        assertEquals(300, result);
    }

    @Test
    public void testWriteReplaceReturnsSerInstance() throws Exception {
        EnvConfigSource source = createSource(Collections.emptyMap());

        // writeReplace is package‑private, invoke via reflection
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object ser = writeReplace.invoke(source);

        assertNotNull(ser);
        assertTrue(ser instanceof Ser);
    }

    @Test
    public void testEnvVarsConstructionAndAccessors() {
        Map<String, String> env = new HashMap<>();
        env.put("FIRST", "1");
        env.put("SECOND", "2");
        env.put("FIRST", "duplicate"); // duplicate key will be overwritten in the map, but we add a distinct key to test merging
        env.put("first_extra", "extra");

        EnvVars vars = new EnvVars(env);

        // getNames should contain all raw keys and dotted lower‑case versions
        assertThat(vars.getNames(), hasItem("FIRST"));
        assertThat(vars.getNames(), hasItem("SECOND"));
        assertThat(vars.getNames(), hasItem("first_extra"));
        assertThat(vars.getNames(), hasItem("first.extra")); // dotted form

        // getEnv should contain an entry for each distinct logical name
        assertEquals(3, vars.getEnv().size());

        // Retrieval via get should respect transformations
        assertEquals("1", vars.get("FIRST"));
        assertEquals("2", vars.get("SECOND"));
        // dotted lookup
        assertEquals("1", vars.get("first"));
        // non‑alphanumeric transformed lookup
        assertEquals("extra", vars.get("first.extra"));
    }

    @Test
    public void testEnvEntryAddAndRetrieval() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");

        // Initially, get() returns the base value and envEntries is null
        assertEquals("baseValue", entry.get());
        assertNull(entry.getEntries());

        // Add a second entry – this will create the map and keep the original entry
        entry.add("BASE_EXTRA", "extraValue");

        // After adding, get() should return null because we now have multiple entries
        assertNull(entry.get());

        Map<String, String> map = entry.getEntries();
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals("baseValue", map.get("BASE"));
        assertEquals("extraValue", map.get("BASE_EXTRA"));
    }

    @Test
    public void testEnvNameEqualityAndHashCode() {
        // Simple case‑insensitive equality
        EnvName n1 = new EnvName("TEST_VAR");
        EnvName n2 = new EnvName("test_var");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // Dotted vs underscore should be equal
        EnvName n3 = new EnvName("my.var");
        EnvName n4 = new EnvName("my_var");
        assertEquals(n3, n4);
        assertEquals(n3.hashCode(), n4.hashCode());

        // Trailing double underscore handling in hashCode
        EnvName n5 = new EnvName("ABC_");
        EnvName n6 = new EnvName("ABC__");
        assertEquals(n5, n6);
        assertEquals(n5.hashCode(), n6.hashCode());

        // Profile character handling – leading '_' or '%' with following alphanumeric are treated specially
        EnvName n7 = new EnvName("_profile");
        EnvName n8 = new EnvName("%profile");
        // According to the equals implementation, these should be considered equal
        assertEquals(n7, n8);
        assertEquals(n7.hashCode(), n8.hashCode());

        // Different names are not equal
        EnvName n9 = new EnvName("DIFFERENT");
        assertNotEquals(n1, n9);
    }

    @Test
    public void testEnvNameEqualsComplexScenarios() {
        // Bracketed indexed property
        EnvName n1 = new EnvName("myarray[0]");
        EnvName n2 = new EnvName("myarray_0");
        assertEquals(n1, n2);

        // Quoted property with trailing quote
        EnvName n3 = new EnvName("quoted\"");
        EnvName n4 = new EnvName("quoted_");
        assertEquals(n3, n4);
    }
}

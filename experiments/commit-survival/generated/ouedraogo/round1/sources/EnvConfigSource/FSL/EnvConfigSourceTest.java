package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class EnvConfigSourceTest {

    /**
     * Verify that {@link EnvConfigSource#getProperties()} returns a flat map
     * containing either the single entry or all duplicate entries that were
     * grouped under the same {@link EnvName}.
     */
    @Test
    public void testGetProperties_WithAndWithoutDuplicates() {
        Map<String, String> env = new HashMap<>();
        env.put("SINGLE", "one");
        // two different environment variables that map to the same logical name
        env.put("DUPLICATE", "first");
        env.put("duplicate", "second"); // same logical name, different case

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();

        // The single entry must be present unchanged
        assertEquals("one", props.get("SINGLE"));

        // Both duplicate entries must be present because they are stored in the
        // internal map of the EnvEntry.
        assertEquals("first", props.get("DUPLICATE"));
        assertEquals("second", props.get("duplicate"));
    }

    /**
     * {@link EnvConfigSource#getPropertyNames()} must contain the original
     * environment variable name and its lower‑cased dotted representation.
     */
    @Test
    public void testGetPropertyNames_IncludesOriginalAndDotted() {
        Map<String, String> env = new HashMap<>();
        env.put("MY_APP_CONFIG", "value");

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Set<String> names = source.getPropertyNames();

        // original name
        assertTrue(names.contains("MY_APP_CONFIG"));
        // dotted lower‑case version – the utility method toLowerCaseAndDotted
        // converts '_' to '.' and lower‑cases the string.
        assertTrue(names.contains("my.app.config"));
    }

    /**
     * Test the lookup logic in {@link EnvVars#get(String)} for direct match,
     * transformed match (non‑alphanumeric → underscore) and upper‑case fallback.
     */
    @Test
    public void testEnvVarsGetValue_MatchingRules() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_URL", "jdbc:h2:mem:test");
        env.put("DB-USER", "sa");
        env.put("PATH", "/usr/bin");
        env.put("SPECIAL__", "doubleUnderscore");

        EnvVars vars = new EnvVars(env);

        // Direct match (case‑sensitive name)
        assertEquals("jdbc:h2:mem:test", vars.get("DB_URL"));

        // Dotted name should match the underscore version
        assertEquals("jdbc:h2:mem:test", vars.get("db.url"));

        // Hyphen in property name should also match underscore in env var
        assertEquals("sa", vars.get("db-user"));
        assertEquals("sa", vars.get("db_user")); // underscore also works

        // Upper‑case fallback when the transformed name is not present
        assertEquals("/usr/bin", vars.get("path")); // direct match, case‑insensitive
        assertEquals("doubleUnderscore", vars.get("special\"")); // quoted rule uses double underscore

        // Non‑existing property
        assertNull(vars.get("non.existent"));
    }

    /**
     * Verify that {@link EnvConfigSource#hasPropertyName(String)} correctly
     * reports the presence of a logical property name.
     */
    @Test
    public void testHasPropertyName() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_MODE", "dev");

        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        assertTrue(source.hasPropertyName("APP_MODE"));
        // dotted version should be recognised as the same logical name
        assertTrue(source.hasPropertyName("app.mode"));
        // unknown name
        assertFalse(source.hasPropertyName("unknown"));
    }

    /**
     * {@link EnvName#equals(Object)} must treat '.' , '-', '_' and '/' as
     * equivalent non‑alphanumeric characters and be case‑insensitive.
     */
    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName name1 = new EnvName("MY_VAR");
        EnvName name2 = new EnvName("my.var");
        EnvName name3 = new EnvName("my-var");
        EnvName name4 = new EnvName("my/var");
        EnvName name5 = new EnvName("myVar"); // direct alphanumeric match

        // All of the above should be considered equal
        assertTrue(name1.equals(name2));
        assertTrue(name1.equals(name3));
        assertTrue(name1.equals(name4));
        assertTrue(name1.equals(name5));

        // Hash codes of equal objects must be identical
        int hash = name1.hashCode();
        assertEquals(hash, name2.hashCode());
        assertEquals(hash, name3.hashCode());
        assertEquals(hash, name4.hashCode());
        assertEquals(hash, name5.hashCode());

        // Different logical name
        EnvName different = new EnvName("OTHER_VAR");
        assertFalse(name1.equals(different));
    }

    /**
     * Test the behaviour of {@link EnvEntry#add(String, String)} and its
     * accessors.
     */
    @Test
    public void testEnvEntryAddAndAccessors() {
        EnvEntry entry = new EnvEntry("BASE", "baseValue");

        // Before adding a duplicate, get() returns the original value
        assertEquals("baseValue", entry.get());

        // Add a second entry with a different name
        entry.add("BASE_ALT", "altValue");

        // After the first addition, get() must return null because a map now exists
        assertNull(entry.get());

        Map<String, String> entries = entry.getEntries();
        assertNotNull(entries);
        assertThat(entries.keySet(), containsInAnyOrder("BASE", "BASE_ALT"));
        assertEquals("baseValue", entries.get("BASE"));
        assertEquals("altValue", entries.get("BASE_ALT"));
    }

    /**
     * Verify the serialization proxy ({@link EnvConfigSource#writeReplace()})
     * and that deserialization yields a fresh {@link EnvConfigSource} instance.
     */
    @Test
    public void testSerializationProxy() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("SERIAL_TEST", "ok");

        EnvConfigSource original = new EnvConfigSource(env, EnvConfigSource.ORDINAL);

        // Trigger the writeReplace proxy
        Object proxy = original.writeReplace();
        assertTrue(proxy instanceof Ser);

        // Serialize and deserialize through the proxy
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(original);
        }

        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            Object obj = in.readObject();
            assertTrue(obj instanceof EnvConfigSource);
            deserialized = (EnvConfigSource) obj;
        }

        // The deserialized instance must contain the original property (it reads the
        // current process environment, which also contains the test entry we passed
        // via the constructor only for the original instance). Because the proxy
        // creates a new EnvConfigSource with the real system environment, we can only
        // assert that the deserialized instance is not the same object and that it
        // does not throw when queried.
        assertNotSame(original, deserialized);
        assertNull(deserialized.getValue("SERIAL_TEST")); // not present in real env
    }

    /**
     * Directly test the private static {@code getEnvOrdinal} logic via the public
     * constructor that delegates to it. When the map contains a {@code config_ordinal}
     * entry, the source should use that value as its ordinal.
     */
    @Test
    public void testEnvOrdinalOverride() throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("config_ordinal", "450"); // lower‑case key
        env.put("OTHER", "value");

        EnvConfigSource source = new EnvConfigSource(env, 300);

        // The ordinal is stored in the super class; we can obtain it via reflection.
        java.lang.reflect.Field ordinalField = source.getClass().getSuperclass()
                .getDeclaredField("ordinal");
        ordinalField.setAccessible(true);
        int ordinal = (int) ordinalField.get(source);
        assertEquals(450, ordinal);
    }
}

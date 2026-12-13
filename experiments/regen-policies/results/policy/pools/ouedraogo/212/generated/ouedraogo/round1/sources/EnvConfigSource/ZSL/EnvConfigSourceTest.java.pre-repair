package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.EnvConfigSource.EnvVars;
import io.smallrye.config.EnvConfigSource.EnvName;
import io.smallrye.config.EnvConfigSource.EnvEntry;
import io.smallrye.config.EnvConfigSource.Ser;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class EnvConfigSourceTest {

    /**
     * Verify that the ordinal is taken from the provided properties (case‑insensitive) and that the
     * default ordinal is used when the property is absent.
     */
    @Test
    public void testGetEnvOrdinal() throws Exception {
        Map<String, String> props = new HashMap<>();
        props.put("config_ordinal", "450");
        // also test case‑insensitivity
        props.put("CONFIG_ORDINAL", "999");

        Method getEnvOrdinal = EnvConfigSource.class.getDeclaredMethod("getEnvOrdinal", Map.class, int.class);
        getEnvOrdinal.setAccessible(true);

        // The method prefers the lower‑case key, so we expect 450, not 999.
        int ordinal = (int) getEnvOrdinal.invoke(null, props, 300);
        assertEquals(450, ordinal);

        // When the key is missing the supplied ordinal should be returned.
        Map<String, String> empty = Collections.emptyMap();
        int defaultOrdinal = (int) getEnvOrdinal.invoke(null, empty, 300);
        assertEquals(300, defaultOrdinal);
    }

    /**
     * Test the {@link EnvConfigSource.EnvVars} constructor – it should collect both the raw
     * environment variable names and their dotted equivalents.
     */
    @Test
    public void testEnvVarsCollectsNames() {
        Map<String, String> map = new HashMap<>();
        map.put("FOO_BAR", "v1");
        map.put("MY.PROPERTY", "v2");

        EnvVars envVars = new EnvVars(map);
        Set<String> names = envVars.getNames();

        // raw names
        assertTrue(names.contains("FOO_BAR"));
        assertTrue(names.contains("MY.PROPERTY"));

        // dotted equivalents (lower‑case and '.' instead of '_' )
        assertTrue(names.contains("foo.bar"));
        assertTrue(names.contains("my.property"));
    }

    /**
     * When two entries map to the same {@link EnvName} (e.g. case‑insensitive duplicates) the
     * {@link EnvConfigSource.EnvEntry} must aggregate both values.
     */
    @Test
    public void testEnvVarsAggregatesDuplicateEnvNames() {
        Map<String, String> map = new HashMap<>();
        map.put("FOO", "first");
        map.put("foo", "second"); // same logical name, different case

        EnvVars envVars = new EnvVars(map);
        // There should be exactly one EnvEntry for the logical name "FOO"
        assertEquals(1, envVars.getEnv().size());

        EnvEntry entry = envVars.getEnv().values().iterator().next();
        // Because a second value was added, get() must return null and the map must contain both.
        assertNull(entry.get());

        Map<String, String> entries = entry.getEntries();
        assertNotNull(entries);
        assertEquals(2, entries.size());
        assertEquals("first", entries.get("FOO"));
        assertEquals("second", entries.get("foo"));
    }

    /**
     * Verify the lookup logic of {@link EnvVars#get(String)} – it must handle direct matches,
     * transformed matches (dots → underscores) and upper‑case fall‑backs.
     */
    @Test
    public void testEnvVarsGetLookupVariations() {
        Map<String, String> map = new HashMap<>();
        map.put("MY_PROP", "value1");
        map.put("another", "value2");
        EnvVars envVars = new EnvVars(map);

        // Direct match
        assertEquals("value2", envVars.get("another"));

        // Property name with dot should be resolved via underscore conversion and upper‑case fallback
        assertEquals("value1", envVars.get("my.prop"));
    }

    /**
     * Verify {@link EnvConfigSource#getValue(String)} respects profile handling.
     * When the source contains no profiled names, a leading '%' must cause a null result.
     */
    @Test
    public void testGetValueRespectsProfiledNames() {
        // Source without any profiled names
        Map<String, String> map = new HashMap<>();
        map.put("NORMAL", "ok");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        assertEquals("ok", source.getValue("NORMAL"));
        assertNull("A leading % should be ignored when no profiled names exist", source.getValue("%NORMAL"));

        // Source with a profiled name – the flag becomes true and the '%' lookup works.
        Map<String, String> profiled = new HashMap<>();
        profiled.put("%PROFILED", "profiledValue");
        EnvConfigSource profiledSource = new EnvConfigSource(profiled, 300);
        assertEquals("profiledValue", profiledSource.getValue("%PROFILED"));
    }

    /**
     * Test the {@link EnvName#equals(Object)} implementation for several edge cases,
     * including profile markers, dot/hyphen/underscore equivalence, and case‑insensitivity.
     */
    @Test
    public void testEnvNameEqualsAndHashCode() {
        // Simple case‑insensitive equality
        EnvName a = new EnvName("FOO");
        EnvName b = new EnvName("foo");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Profile marker equivalence: '%' and '_' are interchangeable at the start
        EnvName percent = new EnvName("%my");
        EnvName underscore = new EnvName("_my");
        assertTrue(percent.equals(underscore));
        assertEquals(percent.hashCode(), underscore.hashCode());

        // Dot vs underscore vs hyphen vs slash
        EnvName dotted = new EnvName("my.prop");
        EnvName underscored = new EnvName("my_prop");
        EnvName hyphenated = new EnvName("my-prop");
        EnvName slashed = new EnvName("my/prop");
        assertTrue(dotted.equals(underscored));
        assertTrue(dotted.equals(hyphenated));
        assertTrue(dotted.equals(slashed));
        assertEquals(dotted.hashCode(), underscored.hashCode());

        // Quoted property name handling
        EnvName quoted = new EnvName("my\"prop");
        EnvName underscoreEnd = new EnvName("my_prop_");
        assertTrue(quoted.equals(underscoreEnd));
        assertEquals(quoted.hashCode(), underscoreEnd.hashCode());

        // Indexed array handling (e.g., my[0] vs MY_0)
        EnvName indexed = new EnvName("my[0]");
        EnvName underscoreIndexed = new EnvName("MY_0");
        assertTrue(indexed.equals(underscoreIndexed));
        assertEquals(indexed.hashCode(), underscoreIndexed.hashCode());

        // Negative cases
        assertFalse(a.equals(new EnvName("bar")));
        assertFalse(dotted.equals(new EnvName("different")));
    }

    /**
     * Verify that {@link EnvConfigSource#getProperties()} returns a flattened map that contains
     * both the primary entry and any aggregated entries.
     */
    @Test
    public void testGetPropertiesFlattensEntries() {
        Map<String, String> map = new HashMap<>();
        map.put("FOO", "first");
        map.put("foo", "second"); // duplicate logical name
        map.put("SINGLE", "solo");

        EnvConfigSource source = new EnvConfigSource(map, 300);
        Map<String, String> props = source.getProperties();

        // All original keys must be present
        assertEquals("first", props.get("FOO"));
        assertEquals("second", props.get("foo"));
        assertEquals("solo", props.get("SINGLE"));
        // The size must be exactly the number of distinct keys supplied
        assertEquals(3, props.size());
    }

    /**
     * The {@code writeReplace} method should return a {@link Ser} instance.
     * We use reflection to invoke the package‑private method.
     */
    @Test
    public void testWriteReplaceReturnsSer() throws Exception {
        EnvConfigSource source = new EnvConfigSource(Collections.emptyMap(), 300);
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(source);
        assertTrue(replacement instanceof Ser);
    }

    /**
     * Serialize and deserialize a {@link EnvConfigSource.Ser} instance to ensure that the
     * {@code readResolve} method returns a new {@link EnvConfigSource}.
     */
    @Test
    public void testSerSerializationRoundTrip() throws Exception {
        Ser ser = new Ser();
        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(ser);
        }

        // Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        Object deserialized;
        try (ObjectInputStream in = new ObjectInputStream(bais)) {
            deserialized = in.readObject();
        }

        // The deserialized object should be an EnvConfigSource (the readResolve result)
        assertTrue(deserialized instanceof EnvConfigSource);
    }

    /**
     * Direct test of {@link EnvConfigSource#hasPropertyName(String)} – it should delegate to the
     * underlying {@link EnvVars} map.
     */
    @Test
    public void testHasPropertyName() {
        Map<String, String> map = new HashMap<>();
        map.put("EXISTS", "yes");
        EnvConfigSource source = new EnvConfigSource(map, 300);
        assertTrue(source.hasPropertyName("EXISTS"));
        assertFalse(source.hasPropertyName("MISSING"));
    }
}

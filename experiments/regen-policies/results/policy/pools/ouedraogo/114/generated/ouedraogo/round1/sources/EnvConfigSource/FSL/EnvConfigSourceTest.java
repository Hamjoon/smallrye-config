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

    /**
     * Simple verification that the {@link EnvConfigSource#getProperties()} method returns
     * a map containing exactly the values that were supplied via the constructor.
     */
    @Test
    public void testGetPropertiesSimple() {
        Map<String, String> map = new HashMap<>();
        map.put("FOO_BAR", "value1");
        map.put("baz", "value2");

        EnvConfigSource source = new EnvConfigSource(map, EnvConfigSource.ORDINAL);

        Map<String, String> props = source.getProperties();

        assertEquals(2, props.size());
        assertEquals("value1", props.get("FOO_BAR"));
        assertEquals("value2", props.get("baz"));
    }

    /**
     * Verify that {@link EnvConfigSource#getPropertyNames()} returns both the raw
     * environment variable names and their dotted lower‑case equivalents.
     */
    @Test
    public void testGetPropertyNames() {
        Map<String, String> map = new HashMap<>();
        map.put("FOO_BAR", "v");
        map.put("BAZ_QUX_QUUX", "v2");

        EnvConfigSource source = new EnvConfigSource(map, EnvConfigSource.ORDINAL);
        Set<String> names = source.getPropertyNames();

        // original names
        assertTrue(names.contains("FOO_BAR"));
        assertTrue(names.contains("BAZ_QUX_QUUX"));

        // dotted lower‑case equivalents (produced by toLowerCaseAndDotted)
        assertTrue(names.contains("foo.bar"));
        assertTrue(names.contains("baz.qux.quux"));
    }

    /**
     * Test the lookup logic inside {@link EnvVars#get(String)} for the three
     * possible resolution paths:
     * <ul>
     *   <li>direct match</li>
     *   <li>match via an entry added because several env vars map to the same {@link EnvName}</li>
     *   <li>fallback to the name with non‑alphanumerics replaced by underscores (and upper‑casing)</li>
     * </ul>
     */
    @Test
    public void testEnvVarsLookupVariants() {
        Map<String, String> map = new HashMap<>();
        // Two different keys that are considered equal by EnvName (dot vs underscore)
        map.put("APP_CONFIG", "first");
        map.put("APP.CONFIG", "second");
        // A key that will be looked‑up via replaceNonAlphanumericByUnderscores
        map.put("MY-ENV", "dash");

        EnvVars envVars = new EnvVars(map);

        // direct match – returns the value stored for the exact key
        assertEquals("first", envVars.get("APP_CONFIG"));

        // match via the second key (same EnvName, stored in the entries map)
        assertEquals("second", envVars.get("APP.CONFIG"));

        // fallback: property name uses dot, but the environment variable uses dash.
        // replaceNonAlphanumericByUnderscores turns "MY.ENV" into "MY_ENV"
        assertEquals("dash", envVars.get("MY.ENV"));
    }

    /**
     * Verify that {@link EnvConfigSource#hasPropertyName(String)} correctly reports
     * presence or absence of a property name.
     */
    @Test
    public void testHasPropertyName() {
        Map<String, String> map = new HashMap<>();
        map.put("SOME_VAR", "x");

        EnvConfigSource source = new EnvConfigSource(map, EnvConfigSource.ORDINAL);

        assertTrue(source.hasPropertyName("SOME_VAR"));
        assertFalse(source.hasPropertyName("MISSING"));
    }

    /**
     * Direct tests for {@link EnvName#equals(Object)} and {@link EnvName#hashCode()}.
     */
    @Test
    public void testEnvNameEqualityAndHashCode() {
        EnvName nameUnderscore = new EnvName("FOO_BAR");
        EnvName nameDot = new EnvName("foo.bar");
        EnvName nameMixedCase = new EnvName("FoO.BaR");

        // Equality should be case‑insensitive and treat '.' as '_' (or vice‑versa)
        assertTrue(nameUnderscore.equals(nameDot));
        assertTrue(nameUnderscore.equals(nameMixedCase));
        assertTrue(nameDot.equals(nameMixedCase));

        // Hash codes must be equal for equal names
        assertEquals(nameUnderscore.hashCode(), nameDot.hashCode());
        assertEquals(nameUnderscore.hashCode(), nameMixedCase.hashCode());

        // Double‑underscore handling (trailing "__" is treated like a single "_")
        EnvName doubleUnderscore = new EnvName("FOO__");
        EnvName singleUnderscore = new EnvName("FOO_");
        assertEquals(doubleUnderscore.hashCode(), singleUnderscore.hashCode());
        assertTrue(doubleUnderscore.equals(singleUnderscore));

        // Profile character handling – names that start with '_' or '%' followed by
        // an alphanumeric have a special hash contribution.
        EnvName profileUnderscore = new EnvName("_P");
        EnvName normal = new EnvName("P");
        assertNotEquals(profileUnderscore.hashCode(), normal.hashCode());
    }

    /**
     * Tests the behaviour of {@link EnvEntry}: initially {@code get()} returns the
     * stored value; after a call to {@code add(...)} the entry becomes a map and
     * {@code get()} returns {@code null}.
     */
    @Test
    public void testEnvEntryAddAndGet() {
        EnvEntry entry = new EnvEntry("NAME", "value1");
        // No additional entries yet – get() returns the original value
        assertEquals("value1", entry.get());

        // Add a second mapping
        entry.add("NAME2", "value2");
        // Now the entry is considered a multi‑value entry – get() must return null
        assertNull(entry.get());

        // Both values must be present in the entries map
        Map<String, String> entries = entry.getEntries();
        assertNotNull(entries);
        assertEquals(2, entries.size());
        assertEquals("value1", entries.get("NAME"));
        assertEquals("value2", entries.get("NAME2"));
    }

    /**
     * Verify that the {@link EnvConfigSource#writeReplace()} method produces a
     * serializable proxy ({@link Ser}) that resolves back to a fresh {@link EnvConfigSource}
     * instance after deserialization.
     */
    @Test
    public void testSerializationViaSer() throws IOException, ClassNotFoundException {
        Map<String, String> map = new HashMap<>();
        map.put("ONE", "1");
        map.put("TWO", "2");

        EnvConfigSource original = new EnvConfigSource(map, EnvConfigSource.ORDINAL);

        // Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(baos)) {
            out.writeObject(original);
        }

        // Deserialize
        EnvConfigSource deserialized;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object obj = in.readObject();
            assertTrue(obj instanceof EnvConfigSource);
            deserialized = (EnvConfigSource) obj;
        }

        // The deserialized instance must contain the same properties
        assertEquals(original.getProperties(), deserialized.getProperties());
        // Ordinal should be preserved (the default is 300 when not overridden)
        assertEquals(original.getOrdinal(), deserialized.getOrdinal());
    }

    /**
     * Verify that {@link EnvConfigSource#getValue(String)} delegates correctly to
     * the underlying {@link EnvVars} implementation.
     */
    @Test
    public void testGetValueDelegation() {
        Map<String, String> map = new HashMap<>();
        map.put("SOME_VAR", "abc");
        map.put("OTHER.VAR", "def");
        map.put("OTHER_VAR", "ghi"); // same EnvName as OTHER.VAR

        EnvConfigSource source = new EnvConfigSource(map, EnvConfigSource.ORDINAL);

        // Direct lookup
        assertEquals("abc", source.getValue("SOME_VAR"));
        // Lookup via dotted name – should find the entry added as a second key
        assertEquals("def", source.getValue("OTHER.VAR"));
        // Lookup using the underscore form – should also resolve to the same value
        assertEquals("ghi", source.getValue("OTHER_VAR"));
    }
}
